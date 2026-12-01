package com.compose.trykeeper.ui.purchase

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.compose.trykeeper.model.Clients
import com.compose.trykeeper.model.MaterialRequest
import com.compose.trykeeper.model.Products
import com.compose.trykeeper.presentacion.purchases.PurchaseViewModel
import kotlin.math.round


@Composable
fun PurchaseScreen(purchaseViewModel: PurchaseViewModel, product: Products, onDissmissRequest: () -> Unit,
                   onSubmit: (Clients, List<MaterialRequest>, String, Double, Products) -> Unit) {

    var clientName by remember { mutableStateOf("") }
    var clientLastName by remember { mutableStateOf("") }
    var celular by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var deliveryAddress by remember { mutableStateOf("") }
    var validateButton = email.isNotEmpty() && celular.isNotEmpty() && clientName.isNotEmpty() && clientLastName.isNotEmpty() && deliveryAddress.isNotEmpty()

    val materialQuantities = remember { purchaseViewModel.materials?.associate { it.idMaterial to mutableStateOf(0) } }

    val total by derivedStateOf {
        val materialCost = purchaseViewModel.materials.sumOf {
            val qty = materialQuantities?.get(it.idMaterial)?.value ?: 0
            it.price * qty
        }
        product.value + materialCost
    }

    Scaffold(modifier = Modifier.fillMaxSize(), topBar = {
        TopAppBar(
            title = { Text("Carrito") },
            navigationIcon = {
                IconButton(onClick = onDissmissRequest) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                }
            }
        )
    }) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Producto", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Nombre: ${product.name}")
                    Text("Precio: $${product.value}")
                    Text("Categoría: ${product.idCategory}")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Materiales", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            purchaseViewModel.materials?.forEach { material ->
                val quantityState = materialQuantities?.get(material.idMaterial)!!
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Nombre: ${material.name}")
                        Text("Tipo: ${material.type}")
                        Text("Color: ${material.color}")
                        Text("Precio: $${material.price}")
                        Text("Stock: ${material.stock}")

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Cantidad: ", modifier = Modifier.padding(end = 8.dp))
                            IconButton(
                                onClick = {
                                    if (quantityState.value > 0) quantityState.value--
                                }
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Menos")
                            }
                            Text(quantityState.value.toString(), modifier = Modifier.padding(horizontal = 8.dp))
                            IconButton(
                                onClick = {
                                    if (quantityState.value < material.stock) quantityState.value++
                                }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Más")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Datos del Cliente", fontWeight = FontWeight.Bold, fontSize = 20.sp)

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = clientLastName,
                onValueChange = { clientLastName = it },
                label = { Text("Apellido") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = celular,
                onValueChange = { celular = it },
                label = { Text("Celular") },
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = deliveryAddress,
                onValueChange = { deliveryAddress = it },
                label = { Text("Dirección de entrega") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Total: $${total.toPriceString()}", fontWeight = FontWeight.Bold, fontSize = 18.sp)

            Button(
                onClick = {
                    val client = Clients(
                        clientName = clientName,
                        clientLastName = clientLastName,
                        celular = celular,
                        email = email
                    )

                    val requestList = purchaseViewModel.materials?.map {
                        MaterialRequest(
                            material = it,
                            quantityRequested = materialQuantities?.get(it.idMaterial)!!.value
                        )
                    }

                    val product = Products(
                        idProduct = product.idProduct,
                        name = product.name,
                        value = product.value,
                        idCategory = product.idCategory
                    )

                    if (requestList != null) {
                        onSubmit(client, requestList, deliveryAddress, total, product)
                    }
                },
                modifier = Modifier.align(Alignment.End),
                enabled = validateButton
            ) {
                Text("Enviar Pedido")
            }
        }
    }
}

fun Double.toPriceString(): String {
    return (round(this * 100) / 100).toString()
}
