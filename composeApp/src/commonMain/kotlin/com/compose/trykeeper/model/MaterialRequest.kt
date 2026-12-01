package com.compose.trykeeper.model

data class MaterialRequest(
    val material: Materials,
    val quantityRequested: Int = 0
)
