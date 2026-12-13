package au.curatedtech.musictheorymaster

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import au.curatedtech.musictheorymaster.data.ProgressRepository
import au.curatedtech.musictheorymaster.notifications.PracticeNotificationHelper
import au.curatedtech.musictheorymaster.ui.MusicTheoryMasterApp
import au.curatedtech.musictheorymaster.widget.WidgetDeepLinkTarget
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var widgetTargetState by mutableStateOf<WidgetDeepLinkTarget?>(null)
    private var widgetPinKeyState by mutableStateOf<String?>(null)
    private var widgetNonceState by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PracticeNotificationHelper.ensureChannel(applicationContext)
        consumeWidgetTarget(intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            MusicTheoryMasterApp(
                initialWidgetTarget = widgetTargetState,
                initialWidgetPinKey = widgetPinKeyState,
                widgetTargetNonce = widgetNonceState,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeWidgetTarget(intent)
    }

    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            ProgressRepository(applicationContext).syncDailyRollover()
        }
    }

    private fun consumeWidgetTarget(incoming: Intent?) {
        val parsed = WidgetDeepLinkTarget.parseOrNull(
            incoming?.getStringExtra(WidgetDeepLinkTarget.EXTRA_WIDGET_TARGET),
        ) ?: return
        val parsedPinKey = WidgetDeepLinkTarget.parsePinKeyOrNull(
            incoming?.getStringExtra(WidgetDeepLinkTarget.EXTRA_WIDGET_PIN_KEY),
        )
        widgetTargetState = parsed
        widgetPinKeyState = parsedPinKey
        widgetNonceState += 1
        incoming?.removeExtra(WidgetDeepLinkTarget.EXTRA_WIDGET_TARGET)
        incoming?.removeExtra(WidgetDeepLinkTarget.EXTRA_WIDGET_PIN_KEY)
    }
}
