package au.curatedtech.musictheorymaster.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import au.curatedtech.musictheorymaster.MainActivity
import au.curatedtech.musictheorymaster.R
import au.curatedtech.musictheorymaster.data.ProgressRepository
import au.curatedtech.musictheorymaster.data.UserProgress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class PinnedToolsLauncherWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        if (appWidgetIds.isEmpty()) return
        val appCtx = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val progress = withTimeoutOrNull(2_500L) {
                    ProgressRepository(appCtx).progressFlow.first()
                } ?: UserProgress()
                appWidgetIds.forEach { widgetId ->
                    val views = buildRemoteViews(appCtx, progress)
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun requestUpdate(context: Context) {
            runCatching {
                val appCtx = context.applicationContext ?: return
                val manager = AppWidgetManager.getInstance(appCtx) ?: return
                val provider = ComponentName(appCtx, PinnedToolsLauncherWidgetProvider::class.java)
                val ids = manager.getAppWidgetIds(provider)
                if (ids.isEmpty()) return
                val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
                    component = provider
                    setPackage(appCtx.packageName)
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                appCtx.sendBroadcast(intent)
            }
        }

        private fun buildRemoteViews(
            context: Context,
            progress: UserProgress,
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_pinned_tools_launcher)
            val snapshot = PinnedWidgetShortcutsEngine.resolve(progress.pinnedFeatureIds)

            views.setTextViewText(
                R.id.widget_pinned_brand_text,
                context.getString(R.string.widget_brand_name),
            )
            views.setTextViewText(R.id.widget_pinned_status_text, snapshot.statusBadge)

            val searchIntent = buildLaunchPendingIntent(
                context = context,
                requestCode = 700,
                target = WidgetDeepLinkTarget.Search,
                pinKey = null,
            )
            views.setOnClickPendingIntent(R.id.widget_pinned_root, searchIntent)
            views.setOnClickPendingIntent(R.id.widget_pinned_search_btn, searchIntent)

            val slotIds = intArrayOf(
                R.id.widget_pinned_slot_1,
                R.id.widget_pinned_slot_2,
                R.id.widget_pinned_slot_3,
            )
            slotIds.forEachIndexed { index, viewId ->
                val shortcut = snapshot.shortcuts.getOrNull(index)
                if (shortcut != null) {
                    val prefix = if (shortcut.isUserPinned) "★ " else ""
                    views.setTextViewText(viewId, "$prefix${shortcut.label}")
                    views.setOnClickPendingIntent(
                        viewId,
                        buildLaunchPendingIntent(
                            context = context,
                            requestCode = 701 + index,
                            target = WidgetDeepLinkTarget.PinnedFeature,
                            pinKey = shortcut.pinKey,
                        ),
                    )
                } else {
                    views.setTextViewText(viewId, context.getString(R.string.widget_pinned_slot_fallback))
                    views.setOnClickPendingIntent(viewId, searchIntent)
                }
            }

            return views
        }

        private fun buildLaunchPendingIntent(
            context: Context,
            requestCode: Int,
            target: WidgetDeepLinkTarget,
            pinKey: String?,
        ): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                setPackage(context.packageName)
                putExtra(WidgetDeepLinkTarget.EXTRA_WIDGET_TARGET, target.actionKey)
                if (!pinKey.isNullOrBlank()) {
                    putExtra(WidgetDeepLinkTarget.EXTRA_WIDGET_PIN_KEY, pinKey)
                }
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }
    }
}
