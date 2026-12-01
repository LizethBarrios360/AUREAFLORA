package com.compose.trykeeper.ui.details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.compose.trykeeper.model.DetailPedido
import com.compose.trykeeper.model.Invoices
import com.compose.trykeeper.model.Pedidos

@Composable
fun DetailsScreen(
    pedidos: List<Pedidos>,
    detalles: List<DetailPedido>,
    facturas: List<Invoices>,
    onDeletePedido: (Pedidos) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        items(pedidos) { pedido ->
            val detallesPedido = detalles.filter { it.idPedido == pedido.idPedido }
            val facturaPedido = facturas.find { it.idPedido == pedido.idPedido }

            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                elevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Pedido #${pedido.idPedido}", style = MaterialTheme.typography.h6)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Cliente ID: ${pedido.idClient}")
                    Text("Usuario ID: ${pedido.idUser}")
                    Text("Fecha creación: ${pedido.dateCreation}")
                    Text("Fecha entrega: ${pedido.dateDelivery}")
                    Text("Dirección entrega: ${pedido.addressDelivery}")
                    Text("Estado: ${pedido.status}")
                    Text("Total: $${pedido.total}")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Detalles:", style = MaterialTheme.typography.subtitle1)
                    Text("- Producto: ${when (detallesPedido.firstOrNull()?.idProducto) {
                        1 -> "Ramo 20 Rosas"
                        2 -> "Broches Caballero"
                        3 -> "Brazalete 1 Rosa"
                        4 -> "Ramo 10 Rosas"
                        5 -> "Rosa Unidad"
                        6 -> "Ramo 10 Rosas con 5 Lirios"
                        else -> "Producto no encontrado"
                    }}")
                    detallesPedido.forEach {
                        Text("- Material: ${ when (it.idMaterial) {
                            1 -> "Rosa"
                            2 -> "Ramo"
                            3 -> "Brazalete"
                            4 -> "Broche"
                            else -> "Material no encontrado"
                        }} | Cantidad: ${it.quantity}")
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Factura:", style = MaterialTheme.typography.subtitle1)
                    facturaPedido?.let {
                        Text("Cliente: ${it.nameClient}")
                        Text("Fecha de venta: ${it.dateSale}")
                        Text("Total factura: $${it.totalInvoice}")
                    } ?: Text("No hay factura registrada", color = Color.Gray)

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onDeletePedido(pedido) },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.Red)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Eliminar Pedido")
                    }
                }
            }
        }
    }
}

