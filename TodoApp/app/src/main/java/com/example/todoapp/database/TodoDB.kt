package com.example.todoapp.database

import android.content.Context
import androidx.room3.*
import com.example.todoapp.converters.Converters
import java.util.Date

@Entity
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "titolo")
    val title: String,

    @ColumnInfo(name = "descrizione")
    val description: String?,

    @ColumnInfo(name = "scadenza")
    val endDate: Date,

    @ColumnInfo(name = "completato")
    val completed: Boolean = false
)

@Dao
interface ToDoDao {
    @Query("SELECT * FROM Task")
    fun getAll(): List<Task>

    // Trova task dato ID
    @Query("SELECT * FROM task WHERE id = :id")
    fun getById(id: Int): Task?

    @Insert
    fun insert(task: Task)

    @Delete
    fun delete(task: Task)

    @Update
    fun update(task: Task)
}

@Database(entities = [Task::class], version=1, exportSchema = false)
@ColumnTypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun todoDao(): ToDoDao
        companion object {
            @Volatile
            private var db: AppDatabase? = null

            // Creazione istanza db
            fun getDatabase(context: Context): AppDatabase{
                return db ?: synchronized(this) {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "todo-db"
                    ).build()

                    db = instance
                    instance
                }
            }
        }
}

