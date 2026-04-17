package com.example.smartmedicationapp.receiver

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.smartmedicationapp.data.MedicationDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MarkAsTakenReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medId = intent.getIntExtra("MED_ID", -1)
        if (medId != -1) {
            val db = MedicationDatabase.getDatabase(context)
            val dao = db.medicationDao()
            
            CoroutineScope(Dispatchers.IO).launch {
                val medication = dao.getMedicationById(medId)
                if (medication != null) {
                    dao.updateMedication(medication.copy(isTaken = true))
                }
            }

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(medId)
        }
    }
}
