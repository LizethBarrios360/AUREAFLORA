package com.compose.trykeeper.data

import com.compose.trykeeper.db.AureaFloraDatabase
import com.compose.trykeeper.domain.PurchaseRepository
import com.compose.trykeeper.model.Clients
import com.compose.trykeeper.model.MaterialRequest
import com.compose.trykeeper.model.Materials
import com.compose.trykeeper.model.Products
import com.compose.trykeeper.presentacion.purchases.PurchaseResults
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

class PurchaseRepoImpl(private val aureaFloraDatabase: AureaFloraDatabase): PurchaseRepository {

    private val queries = aureaFloraDatabase.aureaDBQueries

    override fun getMaterials(): PurchaseResults {
        return if (queries.materials().executeAsList().isEmpty()) {
            PurchaseResults.Error("No materials found")
        } else {
            val result = queries.materials().executeAsList().map {
                Materials(
                    idMaterial = it.id_material.toInt(),
                    name = it.nombre,
                    type = it.tipo,
                    color = it.color,
                    price = it.precio,
                    stock = it.stock.toInt()
                )
            }
            PurchaseResults.Material(result)
        }
    }

    override fun createClientAndDelivery(
        client: Clients,
        materials: List<MaterialRequest>,
        deliveryAddress: String,
        total: Double,
        product: Products
    ): PurchaseResults {
        return try {
            queries.createClient(
                nombre = client.clientName,
                apellido = client.clientLastName,
                celular = client.celular,
                correo = client.email
            )

            val zonaHoraria = TimeZone.currentSystemDefault()
            val fechaEntrega = Clock.System.now().toLocalDateTime(zonaHoraria).date
            val fechaEntregaMas5 = fechaEntrega.plus(DatePeriod(days = 5))

            queries.selectLastIdClient().executeAsOne().MAX?.let { idClient ->
                queries.createPedido(
                    id_cliente = idClient,
                    id_usuario = queries.selectIdUser("aurea").executeAsOne(),
                    fecha_creacion = fechaEntrega.toString(),
                    fecha_entrega = fechaEntregaMas5.toString(),
                    direccion_entrega = deliveryAddress,
                    total = total
                )
            }

            queries.selectLastIdClient().executeAsOne().MAX?.let { idClient ->
                queries.selectLastIdPedido().executeAsOne().MAX?.let { idPedido ->
                    queries.createFactura(
                        id_pedido = idPedido,
                        id_cliente = idClient,
                        fecha_venta = fechaEntrega.toString(),
                        total_factura = total,
                        nombre_cliente = queries.selectLastIdClient().executeAsOne().nombre,
                    )
                }
            }

            materials.forEach { material ->
                queries.updateStockMaterial(
                    stock = material.quantityRequested.toLong(),
                    id_material = material.material.idMaterial.toLong()
                )
            }

            materials.forEach { materials ->
                queries.selectLastIdPedido().executeAsOne().MAX?.let { idPedido ->
                    queries.createDetailPedido(
                        id_pedido = idPedido,
                        id_material = materials.material.idMaterial.toLong(),
                        cantidad = materials.quantityRequested.toLong(),
                        id_producto = product.idProduct.toLong(),
                        subtotal = total
                    )
                }
            }

            PurchaseResults.SaveClientAndDelivery(true)
        } catch (e: Exception) {
            PurchaseResults.Error("Failed to save client and delivery: ${e.message}")
        }
    }
}