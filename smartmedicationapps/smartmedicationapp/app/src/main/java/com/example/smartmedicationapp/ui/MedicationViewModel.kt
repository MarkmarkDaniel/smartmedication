package com.example.smartmedicationapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.example.smartmedicationapp.data.Medication
import com.example.smartmedicationapp.data.MedicationDatabase
import com.example.smartmedicationapp.worker.MedicationWorker
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MedicationViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = MedicationDatabase.getDatabase(application).medicationDao()
    private val workManager = WorkManager.getInstance(application)

    val allMedications: StateFlow<List<Medication>> = dao.getAllMedications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addMedication(name: String, dosage: String, frequency: String, targetTime: Long) {
        viewModelScope.launch {
            val medication = Medication(
                name = name,
                dosage = dosage,
                frequency = frequency,
                targetTime = targetTime
            )
            val id = dao.insertMedication(medication)
            scheduleWork(id.toInt(), name, dosage, targetTime)
        }
    }

    fun deleteMedication(medication: Medication) {
        viewModelScope.launch {
            dao.deleteMedication(medication)
            workManager.cancelUniqueWork("med_${medication.id}")
        }
    }

    fun markAsTaken(medication: Medication) {
        viewModelScope.launch {
            dao.updateMedication(medication.copy(isTaken = true))
            workManager.cancelUniqueWork("med_${medication.id}")
        }
    }

    private fun scheduleWork(id: Int, name: String, dosage: String, targetTime: Long) {
        val delay = targetTime - System.currentTimeMillis()
        if (delay <= 0) return

        // Tinanggal ang setRequiresBatteryNotLow(true) para mas reliable ang alerts
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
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
            .build()

        workManager.enqueueUniqueWork(
            "med_$id",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }
}
