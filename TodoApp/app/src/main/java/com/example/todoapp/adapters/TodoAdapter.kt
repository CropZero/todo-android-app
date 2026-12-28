package com.example.todoapp.adapters

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.constants.Constants
import com.example.todoapp.R
import com.example.todoapp.database.Task
import com.example.todoapp.activities.AddActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Adapter del RecyclerView
class TodoAdapter(
    val context: Context,
    private var tasks: List<Task>,
    private val checkbox: (Task) -> Unit
) : RecyclerView.Adapter<TodoAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {
        val itemLayout = LayoutInflater.from(context)
            .inflate(
                R.layout.list_item,
                parent,
                false
            )
        return MyViewHolder(itemLayout)
    }

    // Funzione: Effettua il binding tra dati e view
    override fun onBindViewHolder(
        holder: MyViewHolder,
        position: Int
    ) {
        val task = tasks[position]
        holder.setData(task)

        // Click su task per modificare
        holder.itemView.setOnClickListener {
            val intent = Intent(context, AddActivity::class.java)
            intent.putExtra(Constants.TASK_ID_KEY, task.id)
            context.startActivity(intent)
        }

        // Cambia valore checkbox
        holder.chkComplete.setOnClickListener {
            val upTask = task.copy(
                completed = holder.chkComplete.isChecked
            )
            checkbox(upTask)
        }
    }

    // Funzione: Ritorna numero di elementi presenti nel DB
    override fun getItemCount(): Int {
        return tasks.size
    }

    // Funzione: Aggiorna e notifica aggiornamento
    fun updateList(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }

    // Funzione: Ritorna Task data posizione
    fun getTask(position: Int): Task {
        return tasks[position]
    }

    inner class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val txvTitle = itemView.findViewById<TextView>(R.id.txvTitle)
        val txvDescription = itemView.findViewById<TextView>(R.id.txvDescription)
        val txvDate = itemView.findViewById<TextView>(R.id.txvDate)
        val chkComplete = itemView.findViewById<CheckBox>(R.id.chkCompleted)
        val cardView = itemView.findViewById<CardView>(R.id.cardView)
        private val defaultCardColor = cardView.backgroundTintList

        // Funzione: Imposta dati della task nella View
        fun setData(task: Task) {
            // Formatta data per visualizzazione
            val dateFormat = SimpleDateFormat(
                "EEE dd MMM",
                Locale.ITALIAN
            )

            txvTitle.text = task.title
            txvDescription.text = task.description
            txvDate.text = dateFormat.format(task.endDate)
            chkComplete.isChecked = task.completed

            // Se task completata sbarra titolo
            if (task.completed) {
                txvTitle.paintFlags =
                    txvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                txvTitle.paintFlags =
                    txvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }


            // Se task scaduta colora
            if (!task.completed && task.endDate.before(Date())) {
                cardView.setCardBackgroundColor(
                    context.getColor(R.color.dark_red)
                )
            } else {
                cardView.setCardBackgroundColor(defaultCardColor)
            }
        }
    }
}