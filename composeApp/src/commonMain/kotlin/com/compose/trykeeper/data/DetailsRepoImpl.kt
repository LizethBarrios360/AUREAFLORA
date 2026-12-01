package com.compose.trykeeper.data

import com.compose.trykeeper.db.AureaFloraDatabase
import com.compose.trykeeper.domain.DetailsRepository
import com.compose.trykeeper.model.DetailPedido
import com.compose.trykeeper.model.Invoices
import com.compose.trykeeper.model.Pedidos
import com.compose.trykeeper.presentacion.details.DetailsResults

class DetailsRepoImpl(private val aureaFloraDatabase: AureaFloraDatabase) : DetailsRepository {

    private val queries = aureaFloraDatabase.aureaDBQueries

    override fun getDetails(): DetailsResults {
        return if (queries.detallePedido().executeAsList().isEmpty()) {
            DetailsResults.Error("No hay detalles de pedidos")
        } else {
            val result = queries.detallePedido().executeAsList().map {
                DetailPedido(
                    idDetail = it.id_detalle.toInt(),
                    idPedido = it.id_pedido.toInt(),
                    idMaterial = it.id_material.toInt(),
                    quantity = it.cantidad.toInt(),
                    subtotal = it.subtotal,
                    idProducto = it.id_producto.toInt(),
                )
            }
            DetailsResults.Details(result)
        }
    }

    override fun getPedidos(): DetailsResults {
        return if (queries.pedidos().executeAsList().isEmpty()) {
            DetailsResults.Error("No hay pedidos")
        } else {
            val result = queries.pedidos().executeAsList().map {
                Pedidos(
                    idPedido = it.id_pedido.toInt(),
                    idClient = it.id_cliente.toInt(),
                    idUser = it.id_usuario.toInt(),
                    dateCreation = it.fecha_creacion.toString(),
                    dateDelivery = it.fecha_entrega.toString(),
                    addressDelivery = it.direccion_entrega.toString(),
                    total = it.total,
                    status = it.estado.toString()
                )
            }
            DetailsResults.ListPedidos(result)
        }
    }

    override fun getInvoices(): DetailsResults {
        return if (queries.selectFactura().executeAsList().isEmpty()) {
            DetailsResults.Error("No hay pedidos")
        } else {
            val result = queries.selectFactura().executeAsList().map {
                Invoices(
                    idInvoice = it.id_factura.toInt(),
                    idPedido = it.id_pedido.toInt(),
                    idClient = it.id_cliente.toInt(),
                    dateSale = it.fecha_venta.toString(),
                    totalInvoice = it.total_factura,
                    nameClient = it.nombre_cliente
                )
            }
            DetailsResults.ListInvoices(result)
        }
    }

    override fun deletePedido(pedido: Pedidos): DetailsResults {
        return try {
            val idPedido = pedido.idPedido.toLong()
            queries.deletePedido(idPedido)
            queries.deleteDetailPedido(idPedido)
            queries.deleteFactura(idPedido)
            DetailsResults.Deleted(true)
        } catch (e: Exception) {
            DetailsResults.Error("Error al eliminar el pedido: ${e.message}")
        }
    }
}