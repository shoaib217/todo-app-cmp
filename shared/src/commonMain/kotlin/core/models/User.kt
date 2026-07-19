package core.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int = 0,
    @SerialName("firstName")
    val firstName: String = "",
    @SerialName("lastName")
    val lastName: String = "",
    @SerialName("mobileNumber")
    val mobileNumber: String = "",
    val email: String = "",
    @SerialName("loginId")
    val loginId: String = "",
    val password: String? = null
)
