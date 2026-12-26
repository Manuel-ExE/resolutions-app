package com.joel.resolutions.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

/** A simple to-do task with a checkmark, shown on Home and on the home-screen widget. */
@Entity(tableName = "todo_items")
data class TodoItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val done: Boolean = false,
    val createdAt: String,
    val doneAt: String? = null
)

@Dao
interface TodoDao {
    @Query("SELECT * FROM todo_items ORDER BY done ASC, id DESC")
    suspend fun getAllTodos(): List<TodoItem>

    @Insert
    suspend fun addTodo(todo: TodoItem): Long

    @Update
    suspend fun updateTodo(todo: TodoItem)

    @Query("UPDATE todo_items SET done = :done, doneAt = :doneAt WHERE id = :id")
    suspend fun setDone(id: Long, done: Boolean, doneAt: String?)

    @Query("DELETE FROM todo_items WHERE id = :id")
    suspend fun deleteTodo(id: Long)

    @Query("DELETE FROM todo_items WHERE done = 1")
    suspend fun clearCompleted()

    @Query("SELECT * FROM todo_items WHERE id = :id")
    suspend fun getTodo(id: Long): TodoItem?

    @Query("DELETE FROM todo_items")
    suspend fun clearTodos()

    @Insert
    suspend fun addTodos(todos: List<TodoItem>)

    @Transaction
    suspend fun restoreTodos(todos: List<TodoItem>) {
        clearTodos()
        if (todos.isNotEmpty()) addTodos(todos)
    }
}
