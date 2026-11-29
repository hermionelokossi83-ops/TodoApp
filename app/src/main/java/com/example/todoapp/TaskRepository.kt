package com.example.todoapp

import android.content.Context
import org.json.JSONArray

/**
 * Acces aux donnees : les taches sont enregistrees en JSON
 * dans les SharedPreferences (aucune dependance externe).
 */
class TaskRepository(context: Context) {

    private val prefs = context.getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)

    /** Lit toutes les taches enregistrees. */
    fun getAll(): MutableList<Task> {
        val raw = prefs.getString(KEY, null) ?: return mutableListOf()
        val array = JSONArray(raw)
        val list = mutableListOf<Task>()
        for (i in 0 until array.length()) {
            list.add(Task.fromJson(array.getJSONObject(i)))
        }
        return list
    }

    /** Ecrit la liste complete des taches. */
    private fun saveAll(list: List<Task>) {
        val array = JSONArray()
        for (task in list) {
            array.put(task.toJson())
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }

    fun getById(id: Long): Task? {
        return getAll().firstOrNull { it.id == id }
    }

    fun add(title: String, description: String, endDate: Long, status: Status): Task {
        val list = getAll()
        val task = Task(System.currentTimeMillis(), title, description, endDate, status)
        list.add(task)
        saveAll(list)
        return task
    }

    fun update(task: Task) {
        val list = getAll()
        val index = list.indexOfFirst { it.id == task.id }
        if (index >= 0) {
            list[index] = task
            saveAll(list)
        }
    }

    /** Changement de statut : coeur du flux de mise a jour. */
    fun updateStatus(id: Long, status: Status) {
        val task = getById(id) ?: return
        task.status = status
        update(task)
    }

    fun delete(id: Long) {
        val list = getAll()
        list.removeAll { it.id == id }
        saveAll(list)
    }

    companion object {
        private const val KEY = "tasks"
    }
}
