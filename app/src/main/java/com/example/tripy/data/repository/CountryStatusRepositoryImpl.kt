package com.example.tripy.data.repository

import com.example.tripy.data.local.session.SessionStore
import com.example.tripy.data.local.status.CountryStatusDao
import com.example.tripy.data.local.status.CountryStatusEntity
import com.example.tripy.data.local.status.toMarkOrNull
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.Priority
import com.example.tripy.domain.repository.CountryStatusRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.Clock
import javax.inject.Inject

class CountryStatusRepositoryImpl @Inject constructor(
    private val statusDao: CountryStatusDao,
    private val sessionStore: SessionStore,
    private val clock: Clock,
) : CountryStatusRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeMarks(): Flow<Map<String, CountryMark>> = sessionStore.userId.flatMapLatest { userId ->
        if (userId == null) {
            flowOf(emptyMap())
        } else {
            statusDao.observeForUser(userId).map { rows ->
                rows.mapNotNull { row -> row.toMarkOrNull()?.let { row.countryCode to it } }.toMap()
            }
        }
    }

    override suspend fun setStatus(code: String, status: CountryStatus?) {
        val userId = sessionStore.userId.first() ?: return
        if (status == null) {
            statusDao.delete(userId, code)
            return
        }
        val existing = statusDao.find(userId, code)
        statusDao.upsert(
            CountryStatusEntity(
                userId = userId,
                countryCode = code,
                status = status.name,
                // On garde la priorité choisie si le pays repasse en « à visiter ».
                priority = existing?.priority ?: Priority.MEDIUM.name,
                updatedAt = clock.millis(),
            ),
        )
    }

    override suspend fun setPriority(code: String, priority: Priority) {
        val userId = sessionStore.userId.first() ?: return
        val existing = statusDao.find(userId, code) ?: return
        statusDao.upsert(existing.copy(priority = priority.name, updatedAt = clock.millis()))
    }
}
