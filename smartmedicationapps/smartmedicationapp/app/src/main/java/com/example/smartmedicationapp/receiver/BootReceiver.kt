package com.example.smartmedicationapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.smartmedicationapp.data.MedicationDatabase
import com.example.smartmedicationapp.worker.MedicationWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val db = MedicationDatabase.getDatabase(context)
            val dao = db.medicationDao()

            CoroutineScope(Dispatchers.IO).launch {
                val medications = dao.getAllMedications().first()
                for (med in medications) {
                    if (!med.isTaken && med.targetTime > System.currentTimeMillis()) {
                        scheduleMedication(context, med.id, med.name, med.dosage, med.targetTime)
                    }
                }
            }
        }
    }

    private fun scheduleMedication(context: Context, id: Int, name: String, dosage: String, time: Long) {
        val delay = time - System.currentTimeMillis()
        if (delay <= 0) return

        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val inputData = Data.Builder()
            .putInt("MED_ID", id)
            .putString("MED_NAME", name)
            .putString("MED_DOSAGE", dosage)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<MedicationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setConstraints(constraints)
            .setInputData(inputData)
            .addTag("med_$id")
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }
}
