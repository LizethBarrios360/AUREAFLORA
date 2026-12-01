package com.compose.trykeeper.model

data class DetailPedido(
    val idDetail: Int = 0,
    val idPedido: Int = 0,
    val idProducto: Int = 0,
    val idMaterial: Int = 0,
    val quantity: Int = 0,
    val subtotal: Double = 0.0
)
