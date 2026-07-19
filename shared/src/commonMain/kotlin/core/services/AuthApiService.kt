package core.services

import core.models.User
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class AuthApiService {
    suspend fun login(loginId: String, password: String): User {
        val requestBody = mapOf(
            "login_id" to loginId,
            "password" to password
        )
        return httpClient.post("/auth/login") {
            setBody(requestBody)
        }.body()
    }

    suspend fun signup(user: User): User {
        return httpClient.post("/auth/signup") {
            setBody(user)
        }.body()
    }
}
