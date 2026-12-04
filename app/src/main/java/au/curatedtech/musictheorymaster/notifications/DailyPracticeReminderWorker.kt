package au.curatedtech.musictheorymaster.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import au.curatedtech.musictheorymaster.data.ProgressRepository
import kotlinx.coroutines.flow.first

class DailyPracticeReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val repository = ProgressRepository(applicationContext)
        repository.syncDailyRollover()
        val progress = repository.progressFlow.first()
        if (progress.reminderEnabled) {
            PracticeNotificationHelper.showPracticeReminderNotification(
                context = applicationContext,
                progress = progress,
                isPreview = false,
            )
        }
        return Result.success()
    }
}
