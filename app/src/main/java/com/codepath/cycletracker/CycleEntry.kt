package com.codepath.cycletracker

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey


enum class FlowLevel(val label: String) {
    NONE("None"),
    SPOTTING("Spotting"),
    LIGHT("Light"),
    MEDIUM("Medium"),
    HEAVY("Heavy");

    companion object {
        fun fromName(name: String): FlowLevel =
            values().firstOrNull { it.name == name } ?: NONE
    }
}


@Entity(
    tableName = "cycle_entries",
    indices = [Index(value = ["dateMillis"], unique = true)]
)
data class CycleEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateMillis: Long,
    val flow: String = FlowLevel.NONE.name,
    val painLevel: Int = 0,
    val isPeriodStart: Boolean = false,
    val notes: String = ""
) {
    val flowLevel: FlowLevel get() = FlowLevel.fromName(flow)
}
