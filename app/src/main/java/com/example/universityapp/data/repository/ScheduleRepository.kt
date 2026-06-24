package com.example.universityapp.data.repository

import com.example.universityapp.data.source.DataSourceProvider
import com.example.universityapp.data.source.ScheduleDataSource
import com.example.universityapp.model.Schedule

class ScheduleRepository(
    private val scheduleDataSource: ScheduleDataSource = DataSourceProvider.scheduleDataSource
) {

    suspend fun getForGroup(group: String): List<Schedule> = scheduleDataSource.getForGroup(group)

    suspend fun getForGroups(groups: List<String>): List<Schedule> = scheduleDataSource.getForGroups(groups)

    suspend fun getAll(): List<Schedule> = scheduleDataSource.getAll()

    suspend fun add(item: Schedule) {
        scheduleDataSource.addSchedule(item)
    }

    suspend fun delete(id: Int) {
        scheduleDataSource.deleteSchedule(id)
    }

    suspend fun update(item: Schedule) {
        scheduleDataSource.updateSchedule(item)
    }
}
