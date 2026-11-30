package com.androiddevelopment.app.data.repository

import com.androiddevelopment.app.data.local.dao.DecisionResultDao
import com.androiddevelopment.app.data.local.dao.ProductDao
import com.androiddevelopment.app.data.local.dao.VisitorUserDao
import com.androiddevelopment.app.data.local.entity.DecisionResultEntity
import com.androiddevelopment.app.domain.model.DecisionResult
import com.androiddevelopment.app.domain.model.Product
import com.androiddevelopment.app.domain.model.VisitorUser
import com.androiddevelopment.app.domain.repository.DecisionResultRepository
import javax.inject.Inject

class DecisionResultRepositoryImpl
@Inject constructor(
    private val decisionDao: DecisionResultDao,
    private val productDao: ProductDao,
    private val visitorDao: VisitorUserDao
) : DecisionResultRepository {
    override suspend fun getByVisitorId(visitorId: Int): List<DecisionResult> {
        val entities = decisionDao.getByVisitorId(visitorId)
        val visitorEntity = visitorDao.getById(visitorId)
        val visitor = visitorEntity?.let {
            VisitorUser(id = it.id, nickname = it.nickname)
        } ?: VisitorUser(id = visitorId, nickname = "")

        return entities.map { entity ->
            val productEntity = productDao.getById(entity.productId)
            val product = productEntity?.let {
                Product(
                    id = it.id,
                    name = it.name,
                    manufacturer = it.manufacturer,
                    model = it.model
                )
            } ?: Product(id = entity.productId, name = "", manufacturer = "", model = "")

            DecisionResult(
                id = entity.id,
                visitorUser = visitor,
                product = product,
                distanceToIdeal = entity.distanceToIdeal,
                distanceToAntiIdeal = entity.distanceToAntiIdeal,
                closenessCoefficient = entity.closenessCoefficient,
                rankPosition = entity.rankPosition
            )
        }
    }

    override suspend fun insert(decisionResult: DecisionResult) {
        val entity = DecisionResultEntity(
            id = decisionResult.id,
            productId = decisionResult.product.id,
            visitorId = decisionResult.visitorUser.id,
            distanceToIdeal = decisionResult.distanceToIdeal,
            distanceToAntiIdeal = decisionResult.distanceToAntiIdeal,
            closenessCoefficient = decisionResult.closenessCoefficient,
            rankPosition = decisionResult.rankPosition
        )
        decisionDao.insert(entity)
    }
}