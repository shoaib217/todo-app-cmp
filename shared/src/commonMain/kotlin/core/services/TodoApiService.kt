package core.services

import core.models.Todo
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody

class TodoApiService {
    suspend fun fetchTodos(userId: Int): List<Todo> {
        return httpClient.get("/todos") {
            parameter("userId", userId)
        }.body()
    }

    suspend fun createTodo(todo: Todo): Todo {
        return httpClient.post("/todos") {
            setBody(todo)
        }.body()
    }

    suspend fun updateTodo(id: Int, todo: Todo): Todo {
        return httpClient.put("/todos/$id") {
            setBody(todo)
        }.body()
    }

    suspend fun deleteTodo(id: Int) {
        httpClient.delete("/todos/$id")
    }
}
