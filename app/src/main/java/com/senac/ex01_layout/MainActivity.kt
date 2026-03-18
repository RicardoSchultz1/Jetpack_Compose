package com.senac.ex01_layout

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.senac.ex01_layout.ui.theme.Ex01LayoutTheme
import viewmodel.Priority
import viewmodel.Status
import viewmodel.TaskViewModel
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ex01LayoutTheme {
                Layout01()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Layout01() {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            UILabBottomBar()
        },
        topBar = {
            UILabTopBar()
        }

    ) { innerPadding ->
        Column(modifier = Modifier
            .padding(innerPadding)
            .padding(16.dp)
        ) {
            Fields()
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Fields() {
    val taskViewModel: TaskViewModel = viewModel<TaskViewModel>()
    val state by taskViewModel.uiState.collectAsState()
    val formatterdate = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val formattertime = DateTimeFormatter.ofPattern("HH:mm:ss")

    Text(
        text = stringResource(R.string.title)
    )
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = state.title, onValueChange = {
            taskViewModel.updateTitle(it)
        })
    Text(
        text = stringResource(R.string.status)
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(
            selected = state.status == Status.Done,
            onClick = {taskViewModel.updateStatus(Status.Done)})
        Text(
            text = stringResource(R.string.done)
        )
        RadioButton(
            selected = state.status == Status.NotDone,
            onClick = {taskViewModel.updateStatus(Status.NotDone)})
        Text(
            text = stringResource(R.string.not_done)
        )
    }
    Text(
        text = "Priority"
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = state.priority == Priority.Low,
            onClick = {taskViewModel.updatePriority(Priority.Low)})
        Text(
            text = stringResource(R.string.low)
        )
        RadioButton(selected = state.priority == Priority.Medium,
            onClick = {taskViewModel.updatePriority(Priority.Medium)})
        Text(
            text = stringResource(R.string.medium)
        )
        RadioButton(selected = state.priority == Priority.High,
            onClick = {taskViewModel.updatePriority(Priority.High)})
        Text(
            text = stringResource(R.string.high)
        )
    }
    Text(text = stringResource(R.string.time_and_date))
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween

    ) {
        Text(text = state.dateTime.format(formatterdate))
        Text(text = state.dateTime.format(formattertime))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween

    ) {
        BotaoData(taskViewModel)
        BotaoHora(taskViewModel)
    }
}

@Composable
private fun UILabBottomBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Button(onClick = {}) {
            Text(text = stringResource(R.string.cancel))
        }
        Button(onClick = {}) {
            Text(text = stringResource(R.string.reset))
        }
        Button(onClick = {}) {
            Text(text = stringResource(R.string.submit))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BotaoData(taskViewModel: TaskViewModel){
    val datePickerState = rememberDatePickerState()
    var showDialog by remember { mutableStateOf(false) }
    val state by taskViewModel.uiState.collectAsState()

    Button(onClick = { showDialog = true }) {
        Text(stringResource(R.string.choose_date))
    }

    if (showDialog) {
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                Button(onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val selectedDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        val newDateTime = selectedDate.atTime(state.dateTime.toLocalTime())
                        taskViewModel.updateDateTime(newDateTime)
                    }
                    showDialog = false
                }) {
                    Text("OK")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BotaoHora(taskViewModel: TaskViewModel) {
    var showTimePicker by remember { mutableStateOf(false) }
    val state by taskViewModel.uiState.collectAsState()

    val timePickerState = rememberTimePickerState(
        initialHour = state.dateTime.hour,
        initialMinute = state.dateTime.minute,
        is24Hour = true
    )

    Button(onClick = { showTimePicker = true }) {
        Text(stringResource(R.string.choose_time))
    }

    if (showTimePicker) {
        TimePickerDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                Button(onClick = {
                    val newDateTime = state.dateTime
                        .withHour(timePickerState.hour)
                        .withMinute(timePickerState.minute)
                    taskViewModel.updateDateTime(newDateTime)
                    showTimePicker = false
                }) {
                    Text("OK")
                }
            }
        ) {
            TimePicker(state = timePickerState)
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun UILabTopBar() {
    TopAppBar(
        title = {
            Text(text = stringResource(R.string.app_title))
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Preview(showBackground = true)
@Composable
fun LayoutPreview() {
    Ex01LayoutTheme {
        Layout01()
    }
}