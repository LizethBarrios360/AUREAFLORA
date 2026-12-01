package com.compose.trykeeper.presentacion.purchases

import com.compose.trykeeper.model.Materials

sealed class PurchaseResults {
    data class Material(val materials: List<Materials>) : PurchaseResults()
    data class Error(val message: String) : PurchaseResults()
    data class SaveClientAndDelivery(val success: Boolean) : PurchaseResults()
}