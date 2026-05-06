package com.tienda.todolist

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val onDelete: (Task) -> Unit,
    private val onToggle: (Task) -> Unit,
    private val onEdit:   (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle       : TextView    = itemView.findViewById(R.id.tvTaskTitle)
        val tvDescription : TextView    = itemView.findViewById(R.id.tvTaskDescription)
        val tvDeadline    : TextView    = itemView.findViewById(R.id.tvDeadline)
        val tvAssigned    : TextView    = itemView.findViewById(R.id.tvAssigned)
        val tvPriority    : TextView    = itemView.findViewById(R.id.tvPriority)
        val checkBox      : CheckBox    = itemView.findViewById(R.id.checkBoxDone)
        val btnDelete     : ImageButton = itemView.findViewById(R.id.btnDelete)
        val btnEdit       : ImageButton = itemView.findViewById(R.id.btnEdit)
        val priorityBar   : View        = itemView.findViewById(R.id.viewPriorityBar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        val ctx  = holder.itemView.context

        holder.tvTitle.text = task.title
        holder.tvDescription.text = task.description.ifEmpty { "Sin descripción" }
        holder.tvDeadline.text = if (task.deadline != null) "⏰ ${task.deadline}" else "⏰ Sin fecha límite"
        holder.tvAssigned.text = if (task.assignedTo != null) "👤 ${task.assignedTo}" else "👤 Sin asignar"

        // Prioridad — color y texto
        when (task.priority) {
            Priority.HIGH -> {
                holder.tvPriority.text = "ALTA"
                holder.tvPriority.setTextColor(ContextCompat.getColor(ctx, R.color.priority_high))
                holder.priorityBar.setBackgroundColor(ContextCompat.getColor(ctx, R.color.priority_high))
            }
            Priority.MEDIUM -> {
                holder.tvPriority.text = "MEDIA"
                holder.tvPriority.setTextColor(ContextCompat.getColor(ctx, R.color.priority_medium))
                holder.priorityBar.setBackgroundColor(ContextCompat.getColor(ctx, R.color.priority_medium))
            }
            Priority.LOW -> {
                holder.tvPriority.text = "BAJA"
                holder.tvPriority.setTextColor(ContextCompat.getColor(ctx, R.color.priority_low))
                holder.priorityBar.setBackgroundColor(ContextCompat.getColor(ctx, R.color.priority_low))
            }
        }

        // Estado completado
        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.isChecked = task.isCompleted
        if (task.isCompleted) {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvTitle.alpha = 0.5f
            holder.itemView.alpha = 0.7f
        } else {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.tvTitle.alpha = 1f
            holder.itemView.alpha = 1f
        }

        holder.checkBox.setOnCheckedChangeListener { _, _ -> onToggle(task) }
        holder.btnDelete.setOnClickListener { onDelete(task) }
        holder.btnEdit.setOnClickListener   { onEdit(task)   }
        holder.itemView.setOnLongClickListener { onEdit(task); true }
    }

    override fun getItemCount() = tasks.size
}
