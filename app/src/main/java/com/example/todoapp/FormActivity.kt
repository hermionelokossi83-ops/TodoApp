package com.example.todoapp

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.todoapp.databinding.ActivityFormBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Ecran 3 : formulaire (creation ou modification d'une tache). */
class FormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "task_id"        // present => modification
        const val EXTRA_TITLE = "task_title"  // titre pre-rempli (creation)
    }

    private lateinit var ui: ActivityFormBinding
    private lateinit var repo: TaskRepository
    private var editingId: Long = -1L
    private val calendar: Calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ui = ActivityFormBinding.inflate(layoutInflater)
        setContentView(ui.root)
        repo = TaskRepository(this)

        // liste deroulante des statuts
        val labels = Status.values().map { it.label }
        ui.spinnerStatus.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, labels)

        editingId = intent.getLongExtra(EXTRA_ID, -1L)
        if (editingId != -1L) {
            // mode modification : on remplit les champs
            val task = repo.getById(editingId)
            if (task != null) {
                ui.edtTitle.setText(task.title)
                ui.edtDescription.setText(task.description)
                calendar.timeInMillis = task.endDate
                ui.spinnerStatus.setSelection(task.status.ordinal)
            }
        } else {
            // mode creation : titre venant de l'ecran liste
            ui.edtTitle.setText(intent.getStringExtra(EXTRA_TITLE) ?: "")
        }
        updateDateText()

        ui.btnDate.setOnClickListener(this::onDateClick)
        ui.btnSave.setOnClickListener(this::onSaveClick)
    }

    private fun updateDateText() {
        ui.btnDate.text = dateFormat.format(calendar.time)
    }

    private fun onDateClick(view: View?) {
        val dialog = DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(year, month, day)
                updateDateText()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        dialog.show()
    }

    /** FLUX DE STATUT (formulaire) : lit la liste deroulante puis enregistre. */
    private fun onSaveClick(view: View?) {
        val title = ui.edtTitle.text.toString().trim()
        if (title.isEmpty()) {
            ui.edtTitle.error = getString(R.string.error_title)
            return
        }
        val description = ui.edtDescription.text.toString().trim()
        val status = Status.values()[ui.spinnerStatus.selectedItemPosition]

        if (editingId != -1L) {
            val task = repo.getById(editingId)
            if (task != null) {
                task.title = title
                task.description = description
                task.endDate = calendar.timeInMillis
                task.status = status
                repo.update(task)
            }
        } else {
            repo.add(title, description, calendar.timeInMillis, status)
        }
        finish()   // retour a l'ecran precedent, qui se rafraichit dans onResume
    }
}
