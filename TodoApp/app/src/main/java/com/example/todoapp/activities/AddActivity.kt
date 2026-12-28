package com.example.todoapp.activities

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.todoapp.database.AppDatabase
import com.example.todoapp.constants.Constants
import com.example.todoapp.R
import com.example.todoapp.database.Task
import com.example.todoapp.extensions.showToast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Date

class AddActivity : AppCompatActivity() {
    private lateinit var edtTitle: EditText
    private lateinit var edtDescription: EditText
    private lateinit var btnDate: Button
    private lateinit var btnCancel: Button
    private lateinit var btnSave: Button
    private lateinit var txtFormTitle: TextView
    private var taskId: Int = -1
    private var selectedDate: Date = Date()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.layout_add)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.add)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(20+systemBars.left, 20+systemBars.top, 20+systemBars.right, 20+systemBars.bottom)
            insets
        }

        edtTitle = findViewById(R.id.edtTitle)
        edtDescription = findViewById(R.id.edtDescription)
        btnDate = findViewById(R.id.btnDate)
        btnCancel = findViewById(R.id.btnCancel)
        btnSave = findViewById(R.id.btnSave)
        txtFormTitle = findViewById(R.id.txtFormTitle)

        taskId = intent.getIntExtra(Constants.TASK_ID_KEY, -1)

        operationType()

        btnDate.setOnClickListener {
            datePicker()
        }

        btnCancel.setOnClickListener {
            finish()
        }

        btnSave.setOnClickListener {
            saveTask()
        }
    }

    // Funzione: Identifica se modifica a task già presente
    private fun operationType() {
        if (taskId != -1){
            txtFormTitle.text = getString(R.string.edit_task)
            loadTask()
        } else {
            txtFormTitle.text = getString(R.string.new_task)
        }
    }

    // Funzione: Carica task già presente in DB tramite coroutine
    private fun loadTask() {
        lifecycleScope.launch(Dispatchers.IO) {
            val taskDao = AppDatabase.getDatabase(applicationContext)
                .todoDao()

            val task = taskDao.getById(taskId)

            withContext(Dispatchers.Main) {
                task?.let {
                    edtTitle.setText(it.title)
                    edtDescription.setText(it.description)
                    selectedDate = it.endDate
                }
            }
        }
    }

    // Funzione: Modifica task già presente in DB tramite coroutine
    private fun updateTask() {
        val title = edtTitle.text.toString()
        val description = edtDescription.text.toString()

        lifecycleScope.launch(Dispatchers.IO) {
            val taskDao = AppDatabase.getDatabase(applicationContext)
                .todoDao()

            val upTask = taskDao.getById(taskId)

            // update solo delle variabili possibili
            upTask?.let {
                val updateTask = it.copy(
                    title = title,
                    description = description,
                    endDate = selectedDate)

                taskDao.update(updateTask)
            }

            withContext(Dispatchers.Main) {
                showToast(getString(R.string.task_updated))
                finish()
            }
        }
    }


    // Funzione: Inserisci nuova task tramite coroutine
    private fun insertTask() {
        val title = edtTitle.text.toString()
        val description = edtDescription.text.toString()

        lifecycleScope.launch(Dispatchers.IO) {
            val taskDao = AppDatabase.getDatabase(applicationContext)
                .todoDao()

            taskDao.insert(
                Task(
                    title = title,
                    description = description,
                    endDate = selectedDate,
                    completed = false
                )
            )

            withContext(Dispatchers.Main) {
                showToast(getString(R.string.task_added))
                finish()
            }
        }
    }


    // Funzione: Salva se nuova task, Aggiorna se già presente
    private fun saveTask() {
        if (taskId == -1) {
            insertTask()
        } else {
            updateTask()
        }
    }

    // Funzione: Configura selezione data
    private fun datePicker(){
        val calendar = Calendar.getInstance()
        calendar.time = selectedDate

        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->

                val selectedCalendar = Calendar.getInstance()

                selectedCalendar.set(
                    selectedYear,
                    selectedMonth,
                    selectedDay
                )

                selectedDate = selectedCalendar.time
            },
            year,
            month,
            day
        )

        datePicker.show()
    }
}