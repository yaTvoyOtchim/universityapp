package com.example.universityapp.data.source

import com.example.universityapp.BuildConfig
import com.example.universityapp.network.RetrofitClient

object DataSourceProvider {

    val usersDataSource: UsersDataSource by lazy {
        if (BuildConfig.USE_REMOTE_DATA) {
            RemoteUsersDataSource(RetrofitClient.apiService)
        } else {
            InMemoryUsersDataSource
        }
    }

    val newsDataSource: NewsDataSource by lazy {
        if (BuildConfig.USE_REMOTE_DATA) {
            RemoteNewsDataSource(RetrofitClient.apiService)
        } else {
            InMemoryNewsDataSource
        }
    }

    val scheduleDataSource: ScheduleDataSource by lazy {
        if (BuildConfig.USE_REMOTE_DATA) {
            RemoteScheduleDataSource(RetrofitClient.apiService)
        } else {
            InMemoryScheduleDataSource
        }
    }

    val gradesDataSource: GradesDataSource by lazy {
        if (BuildConfig.USE_REMOTE_DATA) {
            RemoteGradesDataSource(RetrofitClient.apiService)
        } else {
            InMemoryGradesDataSource
        }
    }

    val attendanceDataSource: AttendanceDataSource by lazy {
        if (BuildConfig.USE_REMOTE_DATA) {
            RemoteAttendanceDataSource(RetrofitClient.apiService)
        } else {
            InMemoryAttendanceDataSource()
        }
    }
}
