package com.compose.trykeeper.presentacion.details

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.compose.trykeeper.domain.DetailsRepository
import com.compose.trykeeper.model.DetailPedido
import com.compose.trykeeper.model.Invoices
import com.compose.trykeeper.model.Pedidos
import kotlinx.coroutines.launch
import moe.tlaster.precompose.viewmodel.ViewModel
import moe.tlaster.precompose.viewmodel.viewModelScope

class DetailsViewModel(private val detailsRepository: DetailsRepository) : ViewModel() {

    private var _details by mutableStateOf<List<DetailPedido>>(listOf())
    private var _pedidos by mutableStateOf<List<Pedidos>>(listOf())
    private var _invoices by mutableStateOf<List<Invoices>>(listOf())

    val details: List<DetailPedido>
        get() = _details

    val pedidos: List<Pedidos>
        get() = _pedidos

    val invoices: List<Invoices>
        get() = _invoices

    init {
        getDetails()
        getPedidos()
        getInvoices()
    }

    fun getDetails() {
        viewModelScope.launch {
            when(val result = detailsRepository.getDetails()) {
                is DetailsResults.Details -> {
                    _details = result.details
                }
                else -> {}
            }

        }
    }

    fun getPedidos() {
        viewModelScope.launch {
            when(val result = detailsRepository.getPedidos()) {
                is DetailsResults.ListPedidos -> {
                    _pedidos = result.pedidos
                }
                else -> {}
            }
        }
    }

    fun getInvoices() {
        viewModelScope.launch {
            when(val result = detailsRepository.getInvoices()) {
                is DetailsResults.ListInvoices -> {
                    _invoices = result.invoices
                }
                else -> {}
            }
        }
    }

    fun deletePedido(pedido: Pedidos) {
        viewModelScope.launch {
            when(detailsRepository.deletePedido(pedido)) {
                is DetailsResults.Deleted -> {
                    _pedidos = _pedidos.filter { it.idPedido != pedido.idPedido }
                }
                else -> {}
            }
        }
    }
}