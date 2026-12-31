package com.example.data.repository

import androidx.room.withTransaction
import com.example.core.common.Clock
import com.example.core.common.DispatchersProvider
import com.example.core.common.IdGenerator
import com.example.data.local.db.AppDatabase
import com.example.domain.port.TransactionRunner
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class RoomTransactionRunner(
    private val database: AppDatabase
) : TransactionRunner {
    override suspend fun <T> inTransaction(block: suspend () -> T): T =
        database.withTransaction { block() }
}

class SystemClock : Clock {
    override fun nowEpochMs(): Long = System.currentTimeMillis()
    override fun systemZoneId(): ZoneId = ZoneId.systemDefault()
}

class UuidIdGenerator : IdGenerator {
    override fun newId(): String = UUID.randomUUID().toString()
}

class DefaultDispatchersProvider : DispatchersProvider {
    override val main: CoroutineDispatcher = Dispatchers.Main
    override val io: CoroutineDispatcher = Dispatchers.IO
    override val default: CoroutineDispatcher = Dispatchers.Default
}
