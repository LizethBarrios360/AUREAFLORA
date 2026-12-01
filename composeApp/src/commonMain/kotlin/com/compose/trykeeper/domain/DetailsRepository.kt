package com.compose.trykeeper.domain

import com.compose.trykeeper.model.Pedidos
import com.compose.trykeeper.presentacion.details.DetailsResults

interface DetailsRepository {
    fun getDetails(): DetailsResults
    fun getPedidos(): DetailsResults
    fun getInvoices(): DetailsResults
    fun deletePedido(pedido: Pedidos): DetailsResults
}