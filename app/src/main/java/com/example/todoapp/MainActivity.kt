package com.example.todoapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todoapp.databinding.ActivityMainBinding

/** Ecran 1 : la liste des taches. */
class MainActivity : AppCompatActivity() {

    private lateinit var ui: ActivityMainBinding
    private lateinit var repo: TaskRepository
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)

        repo = TaskRepository(this)
        adapter = TaskAdapter(this::onStatusToggled, this::openDetail, this::deleteTask)
        ui.liste.layoutManager = LinearLayoutManager(this)
        ui.liste.adapter = adapter

        ui.btnAdd.setOnClickListener(this::onAddClick)
    }

    // la liste est rechargee a chaque retour sur cet ecran
    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        adapter.submit(repo.getAll().sortedBy { it.endDate })
    }

    /** Bouton Add : ouvre le formulaire avec le titre deja saisi. */
    private fun onAddClick(view: View?) {
        val title = ui.titre.text.toString().trim()
        if (title.isEmpty()) {
            ui.titre.error = getString(R.string.error_title)
            return
        }
        val intentForm = Intent(this, FormActivity::class.java)
        intentForm.putExtra(FormActivity.EXTRA_TITLE, title)
        startActivity(intentForm)
        ui.titre.text.clear()
    }

    /** FLUX DE STATUT (liste) : case cochee => DONE, decochee => TODO. */
    private fun onStatusToggled(task: Task, isChecked: Boolean) {
        val newStatus = if (isChecked) Status.DONE else Status.TODO
        repo.updateStatus(task.id, newStatus)
        // on laisse RecyclerView finir son travail avant de redessiner
        ui.liste.post { refresh() }
    }

    private fun openDetail(task: Task) {
        val intentDetail = Intent(this, DetailActivity::class.java)
        intentDetail.putExtra(DetailActivity.EXTRA_ID, task.id)
        startActivity(intentDetail)
    }

    private fun deleteTask(task: Task) {
        repo.delete(task.id)
        refresh()
    }
}
