package com.androiddevelopment.app.domain.repository

import com.androiddevelopment.app.domain.model.DecisionResult

interface DecisionResultRepository {
    suspend fun getByVisitorId(visitorId: Int): List<DecisionResult>

    suspend fun insert(decisionResult: DecisionResult)
}
