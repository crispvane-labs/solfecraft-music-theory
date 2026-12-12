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
import au.curatedtech.musictheorymaster.model.HomeWidgetMicroDrillEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class StreakMicroDrillWidgetProvider : AppWidgetProvider() {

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
                val provider = ComponentName(appCtx, StreakMicroDrillWidgetProvider::class.java)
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
            val views = RemoteViews(context.packageName, R.layout.widget_streak_micro_drill)
            views.setTextViewText(R.id.widget_brand_text, context.getString(R.string.widget_brand_name))
            views.setTextViewText(R.id.widget_streak_text, "${progress.streakDays}d Streak")
            views.setTextViewText(
                R.id.widget_xp_text,
                "${progress.dailyXpEarned}/${progress.dailyTargetXp} XP today",
            )
            val dueCount = progress.dueWeakSpots.size
            val dailyDrill = HomeWidgetMicroDrillEngine.selectDailyMicroDrill(
                epochDay = System.currentTimeMillis() / 86_400_000L,
                dueWeakSpotCount = dueCount,
            )
            val statusLine = if (dueCount > 0) {
                "${dailyDrill.promptShort} • $dueCount due • ${progress.xpTotal} XP"
            } else {
                "${dailyDrill.promptShort} • ${progress.xpTotal} XP"
            }
            views.setTextViewText(R.id.widget_review_text, statusLine)

            val speedIntent = buildLaunchPendingIntent(
                context = context,
                requestCode = 601,
                target = WidgetDeepLinkTarget.SpeedReader,
            )
            val rhythmIntent = buildLaunchPendingIntent(
                context = context,
                requestCode = 602,
                target = WidgetDeepLinkTarget.RhythmDrill,
            )
            val pathIntent = buildLaunchPendingIntent(
                context = context,
                requestCode = 603,
                target = WidgetDeepLinkTarget.Path,
            )

            views.setOnClickPendingIntent(R.id.widget_btn_speed, speedIntent)
            views.setOnClickPendingIntent(R.id.widget_btn_rhythm, rhythmIntent)
            views.setOnClickPendingIntent(R.id.widget_root, pathIntent)
            return views
        }

        private fun buildLaunchPendingIntent(
            context: Context,
            requestCode: Int,
            target: WidgetDeepLinkTarget,
        ): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                setPackage(context.packageName)
                putExtra(WidgetDeepLinkTarget.EXTRA_WIDGET_TARGET, target.actionKey)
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
