package au.curatedtech.musictheorymaster.midi

import android.content.Context
import android.content.pm.PackageManager
import android.media.midi.MidiDevice
import android.media.midi.MidiDeviceInfo
import android.media.midi.MidiManager
import android.media.midi.MidiOutputPort
import android.media.midi.MidiReceiver
import android.os.Build
import android.os.Handler
import android.os.Looper
import au.curatedtech.musictheorymaster.model.UsbMidi2UmpDiagnosticsEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ParsedMidiNote(
    val midiNote: Int,
    val velocity: Int,
    val isNoteOn: Boolean,
    val channel: Int,
)

/**
 * Bounds-safe pure-Kotlin MIDI 1.0 byte stream parser for physical USB MIDI keyboards.
 * Handles 3-byte Note-On/Off, running status, SysEx skipping, and out-of-range pitch filtering.
 */
object MidiMessageParser {

    private const val MAX_PACKET_BYTES = 4096

    fun parse(
        bytes: ByteArray,
        offset: Int = 0,
        count: Int = bytes.size,
    ): List<ParsedMidiNote> {
        if (bytes.isEmpty() || offset < 0 || count <= 0 || offset > bytes.size - count) {
            return emptyList()
        }
        val end = offset + count.coerceAtMost(MAX_PACKET_BYTES)
        val out = mutableListOf<ParsedMidiNote>()
        var idx = offset
        var runningStatus = 0
        var insideSysEx = false

        while (idx < end) {
            val unsigned = bytes[idx].toInt() and 0xFF
            if (unsigned >= 0xF8) {
                // Single-byte system realtime message; does not break running status
                idx += 1
                continue
            }
            if (unsigned == 0xF0) {
                insideSysEx = true
                runningStatus = 0
                idx += 1
                continue
            }
            if (unsigned == 0xF7) {
                insideSysEx = false
                runningStatus = 0
                idx += 1
                continue
            }
            if (insideSysEx) {
                if ((unsigned and 0x80) != 0) {
                    insideSysEx = false
                    // Re-process non-realtime status byte cleanly
                    continue
                }
                idx += 1
                continue
            }

            if ((unsigned and 0x80) != 0) {
                runningStatus = unsigned
                idx += 1
                if (runningStatus in 0xF1..0xF6) {
                    runningStatus = 0
                }
                continue
            }

            val statusType = runningStatus and 0xF0
            val channel = runningStatus and 0x0F
            when (statusType) {
                0x80, 0x90 -> {
                    if (idx + 1 >= end) break
                    val data1 = bytes[idx].toInt() and 0xFF
                    val data2 = bytes[idx + 1].toInt() and 0xFF
                    idx += 2
                    if ((data1 and 0x80) == 0 && (data2 and 0x80) == 0 && data1 in 21..108) {
                        val isNoteOn = statusType == 0x90 && data2 > 0
                        out.add(
                            ParsedMidiNote(
                                midiNote = data1,
                                velocity = data2,
                                isNoteOn = isNoteOn,
                                channel = channel,
                            ),
                        )
                    }
                }
                0xA0, 0xB0, 0xE0 -> {
                    if (idx + 1 >= end) break
                    idx += 2
                }
                0xC0, 0xD0 -> {
                    idx += 1
                }
                else -> {
                    idx += 1
                }
            }
        }
        return out
    }
}

data class MidiConnectionState(
    val isSupported: Boolean = false,
    val connectedDeviceName: String? = null,
    val lastMidiNote: Int? = null,
    val isListening: Boolean = false,
)

/**
 * Offline USB / Virtual MIDI keyboard listener using Android's standard MidiManager API.
 * Explicitly excludes Bluetooth MIDI so zero Bluetooth runtime permissions are required.
 */
class UsbMidiInputManager(
    context: Context,
    private val onNoteOn: (Int) -> Unit,
) {
    private val appContext = context.applicationContext
    private val hasFeature = runCatching {
        appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_MIDI)
    }.getOrDefault(false)

    private val midiManager: MidiManager? = if (hasFeature) {
        runCatching { appContext.getSystemService(MidiManager::class.java) }.getOrNull()
    } else {
        null
    }

    private val _state = MutableStateFlow(
        MidiConnectionState(isSupported = midiManager != null),
    )
    val state: StateFlow<MidiConnectionState> = _state.asStateFlow()

    private val lock = Any()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var openDevice: MidiDevice? = null
    private var openPort: MidiOutputPort? = null
    private var activeDeviceId: Int = -1
    private var callbackRegistered = false

    private val receiver = object : MidiReceiver() {
        override fun onSend(msg: ByteArray, offset: Int, count: Int, timestamp: Long) {
            val events = MidiMessageParser.parse(msg, offset, count)
            for (event in events) {
                if (event.isNoteOn) {
                    _state.value = _state.value.copy(lastMidiNote = event.midiNote)
                    onNoteOn(event.midiNote)
                }
            }
        }
    }

    private val deviceCallback = object : MidiManager.DeviceCallback() {
        override fun onDeviceAdded(device: MidiDeviceInfo) {
            if (isEligibleUsbDevice(device)) {
                connectFirstAvailableUsbDevice()
            }
        }

        override fun onDeviceRemoved(device: MidiDeviceInfo) {
            if (device.id == activeDeviceId) {
                closeActivePortAndDevice()
                connectFirstAvailableUsbDevice()
            }
        }
    }

    fun start() {
        val mgr = midiManager ?: return
        runCatching {
            if (!callbackRegistered) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    mgr.registerDeviceCallback(
                        MidiManager.TRANSPORT_MIDI_BYTE_STREAM,
                        appContext.mainExecutor,
                        deviceCallback,
                    )
                } else {
                    registerLegacyDeviceCallback(mgr)
                }
                callbackRegistered = true
            }
            connectFirstAvailableUsbDevice()
        }
    }

    @Suppress("DEPRECATION")
    private fun registerLegacyDeviceCallback(mgr: MidiManager) {
        mgr.registerDeviceCallback(deviceCallback, mainHandler)
    }

    @Suppress("DEPRECATION")
    private fun queryMidiDevices(mgr: MidiManager): Collection<MidiDeviceInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            mgr.getDevicesForTransport(MidiManager.TRANSPORT_MIDI_BYTE_STREAM)
        } else {
            mgr.devices.toList()
        }

    fun refreshDevices() {
        connectFirstAvailableUsbDevice()
    }

    fun stop() {
        val mgr = midiManager
        if (mgr != null && callbackRegistered) {
            runCatching { mgr.unregisterDeviceCallback(deviceCallback) }
            callbackRegistered = false
        }
        closeActivePortAndDevice()
    }

    private fun isEligibleUsbDevice(info: MidiDeviceInfo): Boolean {
        if (info.type == MidiDeviceInfo.TYPE_BLUETOOTH) return false
        return info.outputPortCount > 0
    }

    private fun connectFirstAvailableUsbDevice() {
        val mgr = midiManager ?: return
        runCatching {
            val devices = queryMidiDevices(mgr)
                .filter { isEligibleUsbDevice(it) }
                .sortedBy { if (it.type == MidiDeviceInfo.TYPE_USB) 0 else 1 }
            val target = devices.firstOrNull()
            if (target == null) {
                closeActivePortAndDevice()
                return
            }
            if (target.id == activeDeviceId && openPort != null) return

            closeActivePortAndDevice()
            val name = target.properties?.getString(MidiDeviceInfo.PROPERTY_NAME)?.take(36)
                ?: target.properties?.getString(MidiDeviceInfo.PROPERTY_PRODUCT)?.take(36)
                ?: "USB MIDI Keyboard"

            mgr.openDevice(
                target,
                { opened ->
                    if (opened == null) return@openDevice
                    val port = runCatching { opened.openOutputPort(0) }.getOrNull()
                    if (port == null) {
                        runCatching { opened.close() }
                        return@openDevice
                    }
                    synchronized(lock) {
                        openDevice = opened
                        openPort = port
                        activeDeviceId = target.id
                    }
                    runCatching { port.connect(receiver) }
                    _state.value = _state.value.copy(
                        isSupported = true,
                        connectedDeviceName = name,
                        isListening = true,
                    )
                },
                mainHandler,
            )
        }
    }

    private fun closeActivePortAndDevice() {
        synchronized(lock) {
            runCatching { openPort?.disconnect(receiver) }
            runCatching { openPort?.close() }
            runCatching { openDevice?.close() }
            openPort = null
            openDevice = null
            activeDeviceId = -1
        }
        _state.value = _state.value.copy(
            connectedDeviceName = null,
            isListening = false,
        )
    }

    companion object {
        @Suppress("DEPRECATION")
        fun inspectMidi2AndOtgSummary(context: Context): String = runCatching {
            val appCtx = context.applicationContext ?: context
            val pm = appCtx.packageManager
            val hasMidi = pm.hasSystemFeature(PackageManager.FEATURE_MIDI)
            val hasUsbHost = pm.hasSystemFeature(PackageManager.FEATURE_USB_HOST)
            val mgr = appCtx.getSystemService(Context.MIDI_SERVICE) as? MidiManager
            val umpCount = if (mgr != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                mgr.getDevicesForTransport(MidiManager.TRANSPORT_UNIVERSAL_MIDI_PACKETS)
                    .count { it.type != MidiDeviceInfo.TYPE_BLUETOOTH }
            } else {
                0
            }
            val byteCount = if (mgr != null) {
                val devs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    mgr.getDevicesForTransport(MidiManager.TRANSPORT_MIDI_BYTE_STREAM)
                } else {
                    mgr.devices.toList()
                }
                devs.count { it.type != MidiDeviceInfo.TYPE_BLUETOOTH }
            } else {
                0
            }
            val status = UsbMidi2UmpDiagnosticsEngine.evaluateOtgStatus(
                hasMidiFeature = hasMidi,
                hasUsbHost = hasUsbHost,
                umpDeviceCount = umpCount,
                byteStreamDeviceCount = byteCount,
            )
            "${status.label} • UMP:$umpCount • Byte:$byteCount (BT excluded)"
        }.getOrDefault("USB-OTG Host Ready • Zero Bluetooth permissions")
    }
}
