package com.example.universityapp.ui.attendance

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.example.universityapp.R
import com.example.universityapp.model.AttendanceRiskLevel
import com.example.universityapp.model.AttendanceStatus

@StringRes
fun AttendanceRiskLevel.toRiskLabelRes(): Int {
    return when (this) {
        AttendanceRiskLevel.HIGH -> R.string.attendance_risk_high
        AttendanceRiskLevel.MEDIUM -> R.string.attendance_risk_medium
        AttendanceRiskLevel.LOW -> R.string.attendance_risk_low
    }
}

@ColorRes
fun AttendanceRiskLevel.toRiskColorRes(): Int {
    return when (this) {
        AttendanceRiskLevel.HIGH -> R.color.danger
        AttendanceRiskLevel.MEDIUM -> R.color.brand_primary
        AttendanceRiskLevel.LOW -> R.color.success
    }
}

@StringRes
fun AttendanceStatus?.toAttendanceStatusLabelRes(): Int {
    return when (this) {
        AttendanceStatus.PRESENT -> R.string.attendance_status_present
        AttendanceStatus.LATE -> R.string.attendance_status_late
        AttendanceStatus.ABSENT -> R.string.attendance_status_absent
        AttendanceStatus.EXCUSED -> R.string.attendance_status_excused
        null -> R.string.attendance_status_not_marked
    }
}

@ColorRes
fun AttendanceStatus?.toAttendanceStatusColorRes(): Int {
    return when (this) {
        AttendanceStatus.PRESENT -> R.color.success
        AttendanceStatus.LATE -> R.color.brand_primary
        AttendanceStatus.ABSENT -> R.color.danger
        AttendanceStatus.EXCUSED -> R.color.text_secondary
        null -> R.color.text_secondary
    }
}
