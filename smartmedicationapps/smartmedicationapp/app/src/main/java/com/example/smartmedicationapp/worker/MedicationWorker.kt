package com.example.smartmedicationapp.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.smartmedicationapp.MainActivity
import com.example.smartmedicationapp.R
import com.example.smartmedicationapp.receiver.MarkAsTakenReceiver

class MedicationWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val medicationId = inputData.getInt("MED_ID", -1)
        val name = inputData.getString("MED_NAME") ?: "Medication"
        val dosage = inputData.getString("MED_DOSAGE") ?: ""

        if (medicationId != -1) {
            showNotification(medicationId, name, dosage)
        }

        return Result.success()
    }

    private fun showNotification(id: Int, name: String, dosage: String) {
        val channelId = "medication_reminders"
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Medication Reminders",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(applicationContext, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val markAsTakenIntent = Intent(applicationContext, MarkAsTakenReceiver::class.java).apply {
            putExtra("MED_ID", id)
        }
        val markAsTakenPendingIntent = PendingIntent.getBroadcast(
            applicationContext, id, markAsTakenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // Using a system icon for simplicity
            .setContentTitle(name)
            .setContentText("$dosage - Time to take your meds!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .addAction(
                android.R.drawable.ic_menu_edit,
                "Mark as Taken",
                markAsTakenPendingIntent
            )
            .build()

        notificationManager.notify(id, notification)
    }
}
