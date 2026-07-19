package core.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Todo(
    val id: Int = 0,
    @SerialName("userId")
    val userId: Int = 0,
    val title: String = "",
    val completed: Boolean = false,
    @SerialName("dueDate")
    val dueDate: String? = null,
    val priority: Int = 0
)
