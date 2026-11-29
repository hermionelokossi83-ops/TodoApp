package com.example.todoapp

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.databinding.ItemTaskBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Affiche la liste des taches (une ligne = item_task.xml). */
class TaskAdapter(
    private val onToggle: (Task, Boolean) -> Unit,   // case cochee ou decochee
    private val onOpen: (Task) -> Unit,              // clic sur la ligne
    private val onDelete: (Task) -> Unit             // clic sur la corbeille
) : RecyclerView.Adapter<TaskAdapter.VH>() {

    private var items: List<Task> = emptyList()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.FRANCE)

    class VH(val ui: ItemTaskBinding) : RecyclerView.ViewHolder(ui.root)

    fun submit(list: List<Task>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val ui = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(ui)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val task = items[position]
        val done = task.status == Status.DONE

        // on retire l'ecouteur avant de cocher par programme,
        // sinon setChecked() declencherait onToggle
        holder.ui.check.setOnCheckedChangeListener(null)
        holder.ui.check.isChecked = done
        holder.ui.check.setOnCheckedChangeListener { _, isChecked ->
            onToggle(task, isChecked)
        }

        holder.ui.title.text = task.title
        // titre barre quand la tache est terminee
        holder.ui.title.paintFlags = if (done) {
            holder.ui.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.ui.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        holder.ui.date.text = dateFormat.format(Date(task.endDate)) + " - " + task.status.label

        holder.ui.root.setOnClickListener { onOpen(task) }
        holder.ui.delete.setOnClickListener { onDelete(task) }
    }
}
