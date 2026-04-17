package com.example.smartmedicationapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartmedicationapp.data.Medication
import com.example.smartmedicationapp.ui.MedicationViewModel
import com.example.smartmedicationapp.ui.theme.SmartmedicationappTheme
import java.text.SimpleDateFormat
import java.util.*

// --- Premium Executive Palette ---
val AppBg = Color(0xFFF8FAFC)
val AppPrimary = Color(0xFF2563EB) // Deep Modern Blue
val AppSecondary = Color(0xFFDBEAFE) // Soft Blue Tint
val AppSurface = Color(0xFFFFFFFF)
val AppTextDark = Color(0xFF1E293B)
val AppTextGrey = Color(0xFF64748B)
val AppSuccess = Color(0xFF10B981)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartmedicationappTheme {
                val viewModel: MedicationViewModel = viewModel()
                MedicationApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationApp(viewModel: MedicationViewModel) {
    val medications by viewModel.allMedications.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = AppBg,
        topBar = {
            LargeTopAppBar(
                title = { 
                    Column {
                        Text(
                            "Smart Meds", 
                            fontWeight = FontWeight.Black,
                            fontSize = 28.sp,
                            color = AppTextDark
                        )
                        val sdf = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
                        Text(
                            sdf.format(Date()), 
                            style = MaterialTheme.typography.labelLarge,
                            color = AppTextGrey
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Settings or Profile */ }) {
                        Icon(Icons.Outlined.Notifications, null, tint = AppTextDark)
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = AppBg,
                    scrolledContainerColor = AppSurface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = AppPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Add New", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            Text(
                "Daily Progress",
                modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 12.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AppTextDark
            )
            
            if (medications.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 100.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(medications, key = { it.id }) { medication ->
                        MedicationItem(
                            medication = medication,
                            onDelete = { viewModel.deleteMedication(medication) },
                            onMarkAsTaken = { viewModel.markAsTaken(medication) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddMedicationDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, dosage, frequency, targetTime ->
                viewModel.addMedication(name, dosage, frequency, targetTime)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun MedicationItem(
    medication: Medication,
    onDelete: () -> Unit,
    onMarkAsTaken: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = AppSurface,
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Modern Pill Icon
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (medication.isTaken) AppBg 
                            else AppSecondary
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (medication.isTaken) Icons.Default.CheckCircle else Icons.Default.Info, 
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = if (medication.isTaken) AppSuccess else AppPrimary
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = medication.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (medication.isTaken) AppTextGrey else AppTextDark
                    )
                    Text(
                        text = "${medication.dosage} • ${medication.frequency}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppTextGrey
                    )
                }
                
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.background(Color(0xFFFFEBEB), CircleShape).size(32.dp)
                ) {
                    Icon(Icons.Default.Delete, null, tint = Color.Red, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppBg)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, null, modifier = Modifier.size(18.dp), tint = AppPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    val date = Date(medication.targetTime)
                    val format = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    Text(
                        text = format.format(date),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = AppTextDark
                    )
                }

                if (!medication.isTaken) {
                    Button(
                        onClick = onMarkAsTaken,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppPrimary),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                    ) {
                        Text("Mark Taken", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp), tint = AppSuccess)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "COMPLETED",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = AppSuccess
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Outlined.Notifications, 
            contentDescription = null, 
            modifier = Modifier.size(100.dp), 
            tint = AppSecondary
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            "All caught up!", 
            style = MaterialTheme.typography.headlineSmall, 
            color = AppTextDark,
            fontWeight = FontWeight.Bold
        )
        Text(
            "No medications scheduled for now.", 
            style = MaterialTheme.typography.bodyMedium, 
            color = AppTextGrey
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMedicationDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("Daily") }
    
    val calendar = Calendar.getInstance()
    val timePickerState = rememberTimePickerState(
        initialHour = calendar.get(Calendar.HOUR_OF_DAY),
        initialMinute = calendar.get(Calendar.MINUTE)
    )
    var showTimePicker by remember { mutableStateOf(false) }

    if (showTimePicker) {
        Dialog(onDismissRequest = { showTimePicker = false }) {
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = AppSurface,
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Select Time", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
                    TimePicker(state = timePickerState)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
                        TextButton(onClick = { showTimePicker = false }) { Text("OK", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && dosage.isNotBlank()) {
                        val targetCalendar = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                            set(Calendar.MINUTE, timePickerState.minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        if (targetCalendar.timeInMillis <= System.currentTimeMillis()) {
                            targetCalendar.add(Calendar.DAY_OF_YEAR, 1)
                        }
                        onConfirm(name, dosage, frequency, targetCalendar.timeInMillis)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AppPrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Add Medication", fontWeight = FontWeight.Bold)
            }
        },
        title = { Text("New Prescription", fontWeight = FontWeight.Black, color = AppTextDark) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Medicine Name") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Edit, null, tint = AppPrimary) }
                )
                OutlinedTextField(
                    value = dosage, onValueChange = { dosage = it },
                    label = { Text("Dosage (e.g. 500mg)") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Info, null, tint = AppPrimary) }
                )
                OutlinedTextField(
                    value = frequency, onValueChange = { frequency = it },
                    label = { Text("Frequency") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Refresh, null, tint = AppPrimary) }
                )
                
                val formatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
                val displayCalendar = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                    set(Calendar.MINUTE, timePickerState.minute)
                }
                
                Surface(
                    onClick = { showTimePicker = true },
                    shape = RoundedCornerShape(16.dp),
                    color = AppBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.DateRange, null, tint = AppPrimary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Reminder Time", style = MaterialTheme.typography.labelSmall, color = AppTextGrey)
                            Text(formatter.format(displayCalendar.time), fontWeight = FontWeight.Bold, color = AppTextDark)
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(32.dp),
        containerColor = AppSurface
    )
}
