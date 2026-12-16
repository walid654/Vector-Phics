package com.example.data.repository

import android.content.Context
import com.example.data.local.DesignDao
import com.example.data.local.DesignEntity
import com.example.data.local.DesignJsonCodec
import com.example.data.local.VectorPhicsDatabase
import com.example.data.local.toDomainModel
import com.example.model.DesignDocument
import com.example.model.newId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DesignRepository(private val designDao: DesignDao) {

  constructor(context: Context) : this(VectorPhicsDatabase.getInstance(context).designDao())

  fun observeDesigns(): Flow<List<DesignDocument>> {
    return designDao.observeAll()
      .map { entities -> entities.map { it.toDomainModel() } }
      .flowOn(Dispatchers.Default)
  }

  suspend fun getDesign(designId: String): Result<DesignDocument?> =
    withContext(Dispatchers.IO) {
      try {
        Result.success(designDao.getById(designId)?.toDomainModel())
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

  suspend fun createDesign(design: DesignDocument): Result<String> =
    withContext(Dispatchers.IO) {
      try {
        val docId = design.id.ifBlank { newId() }
        val now = System.currentTimeMillis()
        val entity =
          DesignEntity(
            id = docId,
            title = design.title.trim().ifEmpty { "Untitled Design" }.take(120),
            presetName = design.presetName.trim().ifEmpty { "Custom" }.take(60),
            widthPx = design.widthPx.coerceIn(50, 8000),
            heightPx = design.heightPx.coerceIn(50, 8000),
            activePageId = design.activePage.id,
            pagesJson = DesignJsonCodec.encodeDocumentPayload(design),
            elementCount = design.pages.sumOf { it.elements.size },
            createdAtMillis = now,
            updatedAtMillis = now,
          )
        designDao.upsert(entity)
        Result.success(docId)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

  suspend fun updateDesign(design: DesignDocument): Result<Unit> =
    withContext(Dispatchers.IO) {
      try {
        require(design.id.isNotBlank()) { "Design ID must not be blank for update" }
        val existing = designDao.getById(design.id)
        val now = System.currentTimeMillis()
        val createdMillis = existing?.createdAtMillis ?: design.createdAtMillis
        val entity =
          DesignEntity(
            id = design.id,
            title = design.title.trim().ifEmpty { "Untitled Design" }.take(120),
            presetName = design.presetName.trim().ifEmpty { "Custom" }.take(60),
            widthPx = design.widthPx.coerceIn(50, 8000),
            heightPx = design.heightPx.coerceIn(50, 8000),
            activePageId = design.activePage.id,
            pagesJson = DesignJsonCodec.encodeDocumentPayload(design),
            elementCount = design.pages.sumOf { it.elements.size },
            createdAtMillis = createdMillis,
            updatedAtMillis = now,
          )
        designDao.upsert(entity)
        Result.success(Unit)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

  suspend fun duplicateDesign(source: DesignDocument): Result<String> {
    val clonedPages =
      source.pages.map { page ->
        page.copy(id = newId(), elements = page.elements.map { it.duplicateWithOffset(0f) })
      }
    val now = System.currentTimeMillis()
    val cloned =
      source.copy(
        id = newId(),
        title = "${source.title} (Copy)".take(120),
        activePageId = clonedPages.first().id,
        pages = clonedPages,
        createdAtMillis = now,
        updatedAtMillis = now,
      )
    return createDesign(cloned)
  }

  suspend fun deleteDesign(designId: String): Result<Unit> =
    withContext(Dispatchers.IO) {
      try {
        designDao.deleteById(designId)
        Result.success(Unit)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Result.failure(e)
      }
    }
}
