package ru.romchilolchi.inouttraffkotlin.datamodels

import java.sql.Timestamp

data class InOutTime(
    val timestamp: Timestamp,
    val outb: Long,
    val inb: Long
)