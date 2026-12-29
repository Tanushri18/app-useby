package io.github.tanushri18.useby.data

import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class PantryRepository @Inject constructor(private val dao: PantryDao) {
    val active: Flow<List<PantryItem>> = dao.observeActive()
    val finished: Flow<List<PantryItem>> = dao.observeFinished()

    fun observe(id: Long): Flow<PantryItem?> = dao.observe(id)

    suspend fun save(item: PantryItem) = if (item.id == 0L) dao.insert(item) else dao.update(item)

    suspend fun finish(id: Long, status: ItemStatus) = dao.setStatus(id, status, LocalDate.now())

    suspend fun putBack(id: Long) = dao.setStatus(id, ItemStatus.ACTIVE, null)

    suspend fun delete(id: Long) = dao.delete(id)
}
