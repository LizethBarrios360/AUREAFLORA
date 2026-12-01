package com.compose.trykeeper.domain

import com.compose.trykeeper.model.Clients
import com.compose.trykeeper.model.MaterialRequest
import com.compose.trykeeper.model.Products
import com.compose.trykeeper.presentacion.purchases.PurchaseResults

interface PurchaseRepository {
    fun getMaterials(): PurchaseResults
    fun createClientAndDelivery(client: Clients, materials: List<MaterialRequest>, deliveryAddress: String, total: Double, product: Products): PurchaseResults
}