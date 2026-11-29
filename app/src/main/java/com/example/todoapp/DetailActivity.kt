package com.example.todoapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.todoapp.databinding.ActivityDetailBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Ecran 2 : detail d'une tache. */
class DetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "task_id"
    }

    private lateinit var ui: ActivityDetailBinding
    private lateinit var repo: TaskRepository
    private var taskId: Long = -1L
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.FRANCE)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ui = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(ui.root)
        repo = TaskRepository(this)
        taskId = intent.getLongExtra(EXTRA_ID, -1L)

        ui.btnStatus.setOnClickListener(this::onNextStatus)
        ui.btnEdit.setOnClickListener(this::onEdit)
        ui.btnDelete.setOnClickListener(this::onDelete)
    }

    // se rafraichit au retour du formulaire de modification
    override fun onResume() {
        super.onResume()
        show()
    }

    private fun show() {
        val task = repo.getById(taskId)
        if (task == null) {
            finish()
            return
        }
        ui.tvTitle.text = task.title
        ui.tvDate.text = dateFormat.format(Date(task.endDate))
        ui.tvStatus.text = task.status.label
        ui.tvDescription.text = task.description
    }

    /** FLUX DE STATUT (detail) : To do, In progress, Done, puis retour a To do. */
    private fun onNextStatus(view: View?) {
        val task = repo.getById(taskId) ?: return
        val all = Status.values()
        val next = all[(task.status.ordinal + 1) % all.size]
        repo.updateStatus(task.id, next)
        show()
    }

    private fun onEdit(view: View?) {
        val intentForm = Intent(this, FormActivity::class.java)
        intentForm.putExtra(FormActivity.EXTRA_ID, taskId)
        startActivity(intentForm)
    }

    private fun onDelete(view: View?) {
        repo.delete(taskId)
        finish()
    }
}
