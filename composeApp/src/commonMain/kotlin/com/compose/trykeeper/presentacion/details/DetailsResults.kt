package com.compose.trykeeper.presentacion.details

import com.compose.trykeeper.model.DetailPedido
import com.compose.trykeeper.model.Invoices
import com.compose.trykeeper.model.Pedidos

sealed class DetailsResults {
    data class Details(val details: List<DetailPedido>) : DetailsResults()
    data class ListPedidos(val pedidos: List<Pedidos>) : DetailsResults()
    data class ListInvoices(val invoices: List<Invoices>) : DetailsResults()
    data class Error(val error: String) : DetailsResults()
    data class Deleted(val isDeleted: Boolean) : DetailsResults()
}