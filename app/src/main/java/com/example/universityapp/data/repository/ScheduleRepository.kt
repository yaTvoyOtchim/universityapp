package com.example.universityapp.data.repository

import com.example.universityapp.model.Schedule

class ScheduleRepository {

    fun getForGroup(group: String): List<Schedule> = UniversityStore.schedules.filter { it.group == group }

    fun getForGroups(groups: List<String>): List<Schedule> = UniversityStore.schedules.filter { it.group in groups }

    fun getAll(): List<Schedule> = UniversityStore.schedules.toList()

    fun add(item: Schedule) {
        UniversityStore.schedules.add(0, item)
    }

    fun delete(id: Int) {
        UniversityStore.schedules.removeAll { it.id == id }
    }

    fun update(item: Schedule) {
        val index = UniversityStore.schedules.indexOfFirst { it.id == item.id }
        if (index != -1) {
            UniversityStore.schedules[index] = item
        }
    }
}
