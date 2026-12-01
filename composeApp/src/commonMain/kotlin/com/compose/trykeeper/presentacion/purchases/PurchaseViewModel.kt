package com.compose.trykeeper.presentacion.purchases

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.compose.trykeeper.domain.PurchaseRepository
import com.compose.trykeeper.model.Clients
import com.compose.trykeeper.model.MaterialRequest
import com.compose.trykeeper.model.Materials
import com.compose.trykeeper.model.Products
import kotlinx.coroutines.launch
import moe.tlaster.precompose.viewmodel.ViewModel
import moe.tlaster.precompose.viewmodel.viewModelScope

class PurchaseViewModel(private val purchaseRepository: PurchaseRepository): ViewModel() {

    private var _materials by mutableStateOf<List<Materials>>(listOf())
    private var _isSaves by mutableStateOf(false)

    val materials: List<Materials>
        get() = _materials

    val isSaves: Boolean
        get() = _isSaves

    init {
        getMaterials()
    }

    private fun getMaterials() {
        viewModelScope.launch {
            when (val result = purchaseRepository.getMaterials()) {
                is PurchaseResults.Material -> {
                    _materials = result.materials
                }
                else -> {}
            }
        }
    }

    fun createClientAndDelivery(client: Clients, materials: List<MaterialRequest>, addressDelivery: String, total: Double, product: Products) {
        viewModelScope.launch {
            val isSaved = purchaseRepository.createClientAndDelivery(client, materials, addressDelivery, total, product)
            when (isSaved) {
                is PurchaseResults.SaveClientAndDelivery -> {
                    _isSaves = true
                }
                is PurchaseResults.Error -> {
                    _isSaves = false
                }
                else -> {}
            }
        }
    }
}