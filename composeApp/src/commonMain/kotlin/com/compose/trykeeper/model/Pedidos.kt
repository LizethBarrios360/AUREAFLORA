package com.compose.trykeeper.model

data class Pedidos(
    val idPedido: Int = 0,
    val idClient: Int = 0,
    val idUser: Int = 0,
    val dateCreation: String = "",
    val dateDelivery: String = "",
    val addressDelivery: String = "",
    val total: Double = 0.0,
    val status: String = ""
)
