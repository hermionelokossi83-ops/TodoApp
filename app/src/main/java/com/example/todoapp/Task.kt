package com.example.todoapp

import org.json.JSONObject

/** Les trois statuts possibles d'une tache. */
enum class Status(val label: String) {
    TODO("To do"),
    IN_PROGRESS("In progress"),
    DONE("Done")
}

/** Une tache de la todo list. */
data class Task(
    val id: Long,
    var title: String,
    var description: String,
    var endDate: Long,          // date de fin, en millisecondes
    var status: Status
) {
    fun toJson(): JSONObject {
        val o = JSONObject()
        o.put("id", id)
        o.put("title", title)
        o.put("description", description)
        o.put("endDate", endDate)
        o.put("status", status.name)
        return o
    }

    companion object {
        fun fromJson(o: JSONObject): Task {
            return Task(
                o.getLong("id"),
                o.getString("title"),
                o.optString("description", ""),
                o.getLong("endDate"),
                Status.valueOf(o.getString("status"))
            )
        }
    }
}
