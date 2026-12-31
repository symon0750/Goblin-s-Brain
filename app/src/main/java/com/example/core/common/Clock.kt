package com.example.core.common

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

interface Clock {
    fun nowEpochMs(): Long
    fun nowInstant(): Instant = Instant.ofEpochMilli(nowEpochMs())
    fun systemZoneId(): ZoneId
    fun today(zoneId: ZoneId = systemZoneId()): LocalDate =
        nowInstant().atZone(zoneId).toLocalDate()
}
