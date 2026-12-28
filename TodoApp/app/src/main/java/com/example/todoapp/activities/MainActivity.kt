package com.example.todoapp.activities

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.database.AppDatabase
import com.example.todoapp.R
import com.example.todoapp.database.Task
import com.example.todoapp.adapters.TodoAdapter
import com.example.todoapp.extensions.showToast
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    private lateinit var tabLayout: TabLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var txtEmpty: TextView
    private lateinit var adapter: TodoAdapter

    private var alltasks: List<Task> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tabLayout = findViewById(R.id.tabLayout)
        recyclerView = findViewById(R.id.recyclerView)
        txtEmpty = findViewById(R.id.txtEmpty)

        setupRecyclerView()
        setupTabs()
        setupFab()
        setupSwipe()
    }

    // Funzione: Tasks da mostare in base a tab selezionata
    private fun setupTabs(){
        tabLayout.addOnTabSelectedListener(
            object: TabLayout.OnTabSelectedListener{
                override fun onTabSelected(tab: TabLayout.Tab) {
                    filterTasks()
                }

                override fun onTabUnselected(tab: TabLayout.Tab) {}

                override fun onTabReselected(tab: TabLayout.Tab) {}
            }
        )
    }

    // Funzione: Inizializza FAB e configura
    private fun setupFab() {
        findViewById<FloatingActionButton>(R.id.fabAdd)
            .setOnClickListener {
                val intent = Intent(this, AddActivity::class.java)
                startActivity(intent)
            }
    }

    // Funzione: Configurazione RecyclerView e Adapter tramite coroutine
    private fun setupRecyclerView() {
        val layoutManager = LinearLayoutManager(this)
        layoutManager.orientation = LinearLayoutManager.VERTICAL
        recyclerView.layoutManager = layoutManager

        adapter = TodoAdapter(this, emptyList()) { upTask ->
            lifecycleScope.launch(Dispatchers.IO) {
                val dao = AppDatabase
                    .getDatabase(applicationContext)
                    .todoDao()

                dao.update(upTask)

                // Aggiorna visualizzazione ad ogni update del DB
                withContext(Dispatchers.Main) {
                    if (upTask.completed)
                        showToast(getString(R.string.task_completed))
                    loadTasks()
                }
            }
        }
        recyclerView.adapter = adapter
    }

    // Funzione: Carica Tasks, in base alla tab, tramite coroutine
    private fun loadTasks() {
        lifecycleScope.launch(Dispatchers.IO) {
            val dao = AppDatabase
                .getDatabase(applicationContext)
                .todoDao()

            val tasks = dao.getAll()

            withContext(Dispatchers.Main) {
                alltasks = tasks
                filterTasks()
            }
        }
    }

    // Funzione: Filtra le tasks in base alla tab
    private fun filterTasks(){
        val filteredTasks = if(tabLayout.selectedTabPosition == 0){
            alltasks.filter {!it.completed}
        } else {
            alltasks.filter {it.completed}
        }
        adapter.updateList(filteredTasks)
        emptyDB(filteredTasks)
    }

    // Funzione: Configura swipe to delete
    private fun setupSwipe() {
        val itemTouchHelper = ItemTouchHelper(
            object : ItemTouchHelper.SimpleCallback(
                0,
                ItemTouchHelper.LEFT
            ) {

                override fun onMove(
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    target: RecyclerView.ViewHolder
                ): Boolean {
                    return false
                }

                override fun onSwiped(
                    viewHolder: RecyclerView.ViewHolder,
                    direction: Int
                ) {

                    val position =
                        viewHolder.bindingAdapterPosition

                    if (position == RecyclerView.NO_POSITION) {
                        return
                    }

                    val task = adapter.getTask(position)

                    lifecycleScope.launch(Dispatchers.IO) {
                        val dao = AppDatabase
                            .getDatabase(applicationContext)
                            .todoDao()

                        dao.delete(task)

                        withContext(Dispatchers.Main) {
                            showToast(getString(R.string.task_deleted))
                            loadTasks()
                        }
                    }
                }

                override fun onChildDraw(
                    c: Canvas,
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    dX: Float,
                    dY: Float,
                    actionState: Int,
                    isCurrentlyActive: Boolean
                ) {

                    val paint = Paint()

                    if (dX < 0) {
                        paint.color = recyclerView.context.getColor(R.color.red)

                        c.drawRect(
                            viewHolder.itemView.right + dX,
                            viewHolder.itemView.top.toFloat(),
                            viewHolder.itemView.right.toFloat(),
                            viewHolder.itemView.bottom.toFloat(),
                            paint
                        )
                    }

                    super.onChildDraw(
                        c,
                        recyclerView,
                        viewHolder,
                        dX,
                        dY,
                        actionState,
                        isCurrentlyActive
                    )
                }
            }
        )

        itemTouchHelper.attachToRecyclerView(recyclerView)
    }

    // Funzione: Non mostra Recycler se DB vuoto
    private fun emptyDB(tasks: List<Task>) {
        if (tasks.isEmpty()) {
            txtEmpty.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            txtEmpty.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }
}