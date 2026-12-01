package com.compose.trykeeper.model

data class Invoices(
    val idInvoice: Int = 0,
    val idPedido: Int = 0,
    val idClient: Int = 0,
    val dateSale: String = "",
    val totalInvoice: Double = 0.0,
    val nameClient: String = ""
)
