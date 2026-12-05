# Solfecraft: Music Theory — R8 Minification & Integrity Keep Rules
-keep class au.curatedtech.musictheorymaster.notifications.DailyPracticeReminderWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keepclassmembers class au.curatedtech.musictheorymaster.data.UserProgress { *; }
-keepclassmembers class au.curatedtech.musictheorymaster.audio.SynthVoice { *; }
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
