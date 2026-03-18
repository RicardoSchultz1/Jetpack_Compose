package viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDateTime

enum class Priority {
    Low, Medium, High
}

enum class Status {
    Done, NotDone
}

data class TaskUiState(
    val title: String = "",
    val status: Status = Status.NotDone,
    val priority: Priority = Priority.Low,
    val dateTime: LocalDateTime = LocalDateTime.now()
)

class TaskViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    fun updateTitle(newTitle: String) {
        _uiState.update { it.copy(title = newTitle) }
    }

    fun updateStatus(newStatus: Status) {
        _uiState.update { it.copy(status = newStatus) }
    }

    fun updatePriority(newPriority: Priority) {
        _uiState.update { it.copy(priority = newPriority) }
    }

    fun updateDateTime(newDateTime: LocalDateTime) {
        _uiState.update { it.copy(dateTime = newDateTime) }
    }
}