package features.todo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTodoBottomSheet(
    onDismissRequest: () -> Unit,
    onAddTodo: (title: String, priority: Int, dueDate: String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf<String?>(null) }
    var selectedPriority by remember { mutableStateOf(0) } // 0: Low, 1: Medium, 2: High

    // Due date/time state
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var selectedHour by remember { mutableStateOf(12) }
    var selectedMinute by remember { mutableStateOf(0) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    val timePickerState = rememberTimePickerState(
        initialHour = selectedHour,
        initialMinute = selectedMinute
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedDateMillis = datePickerState.selectedDateMillis
                    showDatePicker = false
                    showTimePicker = true
                }) { Text("Next") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Time") },
            text = {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    selectedHour = timePickerState.hour
                    selectedMinute = timePickerState.minute
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = {
                    selectedDateMillis = null
                    showTimePicker = false
                }) { Text("Cancel") }
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 40.dp, top = 0.dp)
        ) {
            // Drag handle visual
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Add New Task",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Title Field
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (titleError != null) titleError = null
                },
                label = { Text("What needs to be done?") },
                isError = titleError != null,
                supportingText = titleError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = false,
                minLines = 1,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Priority Selector
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Priority: ",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Low" to 0, "Med" to 1, "High" to 2).forEach { (label, value) ->
                        val isSelected = selectedPriority == value
                        val chipColor = when (value) {
                            2 -> if (isSelected) Color(0xFFE53935) else Color(0xFFFFEBEE)
                            1 -> if (isSelected) Color(0xFFFFB300) else Color(0xFFFFF8E1)
                            else -> if (isSelected) Color(0xFF1E88E5) else Color(0xFFE3F2FD)
                        }
                        val textColor = if (isSelected) Color.White else when (value) {
                            2 -> Color(0xFFC62828)
                            1 -> Color(0xFFB7791F)
                            else -> Color(0xFF1565C0)
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedPriority = value },
                            label = {
                                Text(
                                    label,
                                    color = textColor,
                                    fontSize = 12.sp,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipColor,
                                containerColor = chipColor
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Date & Time picker row — format without java.util (KMP compatible)
            val formattedDate: String? = selectedDateMillis?.let { millis ->
                // Convert millis to approximate day/month display
                // millis is UTC midnight from DatePicker
                val totalDays = millis / 86400000L
                // Simple display: just show hour:minute selected by user
                val h = if (selectedHour < 10) "0$selectedHour" else "$selectedHour"
                val m = if (selectedMinute < 10) "0$selectedMinute" else "$selectedMinute"
                "Day ${totalDays % 365} at $h:$m"
            }

            Surface(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(12.dp),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formattedDate ?: "Set Date & Time (Optional)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (formattedDate == null) Color.Gray else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Set a time to receive a notification reminder.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF607D8B)
                        )
                    }
                    if (formattedDate != null) {
                        IconButton(onClick = {
                            selectedDateMillis = null
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear date", tint = Color.Gray)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Add Button
            Button(
                onClick = {
                    if (title.trim().isEmpty()) {
                        titleError = "Title cannot be empty"
                    } else {
                        // Build ISO date string using pure Kotlin math (KMP compatible)
                        val dueDateStr: String? = selectedDateMillis?.let { millis ->
                            // millis is UTC midnight date from picker
                            val dateMillis = millis + (selectedHour * 3600L + selectedMinute * 60L) * 1000L
                            // Format as yyyy-MM-dd'T'HH:mm:ss using epoch math
                            val totalSeconds = dateMillis / 1000L
                            val seconds = totalSeconds % 60
                            val totalMinutes = totalSeconds / 60
                            val minutes = totalMinutes % 60
                            val totalHours = totalMinutes / 60
                            val hours = totalHours % 24
                            val totalDays = (totalHours / 24).toInt()
                            // Compute year/month/day from days since epoch
                            var year = 1970
                            var days = totalDays
                            while (true) {
                                val daysInYear = if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 366 else 365
                                if (days < daysInYear) break
                                days -= daysInYear
                                year++
                            }
                            val monthLengths = intArrayOf(31, if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
                            var month = 1
                            for (ml in monthLengths) {
                                if (days < ml) break
                                days -= ml
                                month++
                            }
                            val day = days + 1
                            val y = year.toString().padStart(4, '0')
                            val mo = month.toString().padStart(2, '0')
                            val d = day.toString().padStart(2, '0')
                            val hr = hours.toString().padStart(2, '0')
                            val mn = minutes.toString().padStart(2, '0')
                            val sc = seconds.toString().padStart(2, '0')
                            "$y-$mo-${d}T$hr:$mn:$sc"
                        }
                        onAddTodo(title.trim(), selectedPriority, dueDateStr)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF263238),
                    contentColor = Color(0xFFFFC107)
                )
            ) {
                Text(
                    "Add Task",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
