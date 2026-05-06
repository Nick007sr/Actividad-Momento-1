package com.tienda.todolist

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TaskAdapter
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var tvEmptyState: TextView
    private lateinit var tvTaskCount: TextView

    private val taskList = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupRecyclerView()
        setupFab()
        loadSampleData()
        updateUI()
    }

    private fun initViews() {
        recyclerView   = findViewById(R.id.recyclerViewTasks)
        fabAdd         = findViewById(R.id.fabAddTask)
        tvEmptyState   = findViewById(R.id.tvEmptyState)
        tvTaskCount    = findViewById(R.id.tvTaskCount)
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter(
            taskList,
            onDelete  = { task -> deleteTask(task) },
            onToggle  = { task -> toggleTask(task) },
            onEdit    = { task -> showTaskDialog(task) }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Swipe para eliminar
        val swipeCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder,
                                target: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val task = taskList[position]
                deleteTask(task)
                Snackbar.make(recyclerView, "Tarea eliminada", Snackbar.LENGTH_LONG)
                    .setAction("Deshacer") {
                        taskList.add(position, task)
                        adapter.notifyItemInserted(position)
                        updateUI()
                    }.show()
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerView)
    }

    private fun setupFab() {
        fabAdd.setOnClickListener { showTaskDialog(null) }
    }

    private fun showTaskDialog(existingTask: Task?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null)
        val etTitle       = dialogView.findViewById<EditText>(R.id.etTaskTitle)
        val etDescription = dialogView.findViewById<EditText>(R.id.etTaskDescription)
        val spinnerPriority = dialogView.findViewById<Spinner>(R.id.spinnerPriority)
        val btnPickDate   = dialogView.findViewById<Button>(R.id.btnPickDate)
        val tvSelectedDate = dialogView.findViewById<TextView>(R.id.tvSelectedDate)
        val spinnerAssigned = dialogView.findViewById<Spinner>(R.id.spinnerAssigned)

        // Configurar spinner prioridad
        val priorities = arrayOf("🔴 Alta", "🟡 Media", "🟢 Baja")
        spinnerPriority.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, priorities)

        // Configurar spinner personal
        val staff = arrayOf("Sin asignar", "Carlos García", "María López", "Pedro Ramírez", "Ana Torres")
        spinnerAssigned.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, staff)

        var selectedDeadline: String? = null

        // Si estamos editando, rellenar datos
        existingTask?.let {
            etTitle.setText(it.title)
            etDescription.setText(it.description)
            spinnerPriority.setSelection(it.priority.ordinal)
            selectedDeadline = it.deadline
            tvSelectedDate.text = it.deadline ?: "Sin fecha"
            val staffIndex = staff.indexOf(it.assignedTo).takeIf { i -> i >= 0 } ?: 0
            spinnerAssigned.setSelection(staffIndex)
        }

        btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                TimePickerDialog(this, { _, h, min ->
                    val dateStr = String.format("%02d/%02d/%04d %02d:%02d", d, m + 1, y, h, min)
                    selectedDeadline = dateStr
                    tvSelectedDate.text = dateStr
                }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        AlertDialog.Builder(this, R.style.DarkDialogStyle)
            .setTitle(if (existingTask == null) "➕ Nueva Tarea" else "✏️ Editar Tarea")
            .setView(dialogView)
            .setPositiveButton("Guardar") { _, _ ->
                val title = etTitle.text.toString().trim()
                if (title.isEmpty()) {
                    Toast.makeText(this, "El título es obligatorio", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val priority = Priority.values()[spinnerPriority.selectedItemPosition]
                val assigned = if (spinnerAssigned.selectedItemPosition == 0) null
                               else staff[spinnerAssigned.selectedItemPosition]

                if (existingTask == null) {
                    val newTask = Task(
                        id          = System.currentTimeMillis(),
                        title       = title,
                        description = etDescription.text.toString().trim(),
                        priority    = priority,
                        deadline    = selectedDeadline,
                        assignedTo  = assigned
                    )
                    taskList.add(0, newTask)
                    adapter.notifyItemInserted(0)
                    recyclerView.scrollToPosition(0)
                } else {
                    val index = taskList.indexOf(existingTask)
                    taskList[index] = existingTask.copy(
                        title       = title,
                        description = etDescription.text.toString().trim(),
                        priority    = priority,
                        deadline    = selectedDeadline,
                        assignedTo  = assigned
                    )
                    adapter.notifyItemChanged(index)
                }
                updateUI()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun deleteTask(task: Task) {
        val index = taskList.indexOf(task)
        if (index >= 0) {
            taskList.removeAt(index)
            adapter.notifyItemRemoved(index)
            updateUI()
        }
    }

    private fun toggleTask(task: Task) {
        val index = taskList.indexOf(task)
        if (index >= 0) {
            taskList[index] = task.copy(isCompleted = !task.isCompleted)
            adapter.notifyItemChanged(index)
            updateUI()
        }
    }

    private fun updateUI() {
        val completed = taskList.count { it.isCompleted }
        tvTaskCount.text = "Tareas: ${taskList.size} total · $completed completadas"
        tvEmptyState.visibility = if (taskList.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun loadSampleData() {
        taskList.addAll(listOf(
            Task(1L, "Revisar inventario de productos", "Contar stock de bodega y actualizar sistema",
                Priority.HIGH, "05/05/2026 18:00", "Carlos García"),
            Task(2L, "Reunión de turno matutino", "Briefing con el equipo de apertura",
                Priority.MEDIUM, "05/05/2026 08:00", "María López"),
            Task(3L, "Limpiar vitrinas y mostradores", "Usar paño con solución especial",
                Priority.LOW, "05/05/2026 09:30", "Pedro Ramírez"),
            Task(4L, "Enviar reporte de ventas", "Informe semanal al gerente",
                Priority.HIGH, "06/05/2026 12:00", "Ana Torres"),
            Task(5L, "Recibir pedido de proveedor", "Verificar cantidades y firmar remisión",
                Priority.HIGH, "06/05/2026 10:00", "Carlos García")
        ))
    }
}
