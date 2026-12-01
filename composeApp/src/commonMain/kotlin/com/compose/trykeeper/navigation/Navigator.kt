package com.compose.trykeeper.navigation

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.compose.trykeeper.getColorsTheme
import com.compose.trykeeper.model.Products
import com.compose.trykeeper.presentacion.details.DetailsViewModel
import com.compose.trykeeper.presentacion.home.HomeViewModel
import com.compose.trykeeper.presentacion.login.LoginViewModel
import com.compose.trykeeper.presentacion.purchases.PurchaseViewModel
import com.compose.trykeeper.presentacion.register.RegisterViewModel
import com.compose.trykeeper.ui.details.DetailsScreen
import com.compose.trykeeper.ui.home.HomeScreen

import com.compose.trykeeper.ui.login.LoginScreen
import com.compose.trykeeper.ui.purchase.PurchaseScreen
import com.compose.trykeeper.ui.register.RegisterScreen
import moe.tlaster.precompose.koin.koinViewModel
import moe.tlaster.precompose.navigation.NavHost
import moe.tlaster.precompose.navigation.NavOptions
import moe.tlaster.precompose.navigation.Navigator
import moe.tlaster.precompose.navigation.PopUpTo
import moe.tlaster.precompose.navigation.path
import org.koin.core.parameter.parametersOf

@Composable
fun Navigation(navigator: Navigator) {
    val colors = getColorsTheme()

    val viewModel = koinViewModel(LoginViewModel::class) { parametersOf() }
    val viewModelRegister = koinViewModel(RegisterViewModel::class) { parametersOf() }
    val viewModelHome = koinViewModel(HomeViewModel::class) { parametersOf() }
    val viewModelPurchase = koinViewModel(PurchaseViewModel::class) { parametersOf() }
    val viewModelDetails = koinViewModel(DetailsViewModel::class) { parametersOf() }


    NavHost(
        modifier = Modifier.background(colors.backgroundColor),
        navigator = navigator,
        initialRoute = "/login"
    ) {
        scene(route = "/login") {
            LoginScreen(viewModel) {
                navigator.navigate("/register")
            }

            if (viewModel.isLogin) {
                navigator.navigate("/home")
            }
        }

        scene("/register") {
            RegisterScreen {
                viewModelRegister.register(it)
                if (viewModelRegister.isRegister) {
                    navigator.navigate("/login")
                }
            }
        }

        scene("/home") {
            HomeScreen(viewModelHome.products, onClickProduct = {
                navigator.navigate("/purchases/${it.idProduct}")
            }, onViewPedidoDetails = {
                navigator.navigate(
                    "/details",
                    options = NavOptions(
                        popUpTo = PopUpTo(
                            "/details",
                            inclusive = true
                        )
                    )
                )
            })
        }

        scene("/purchases/{idProduct}") { backStackEntry ->
            val productId = backStackEntry.path<String>("idProduct")
            val product = viewModelHome.products.find { it.idProduct == productId?.toInt() }
            if (product != null) {
                PurchaseScreen(
                    viewModelPurchase, product, onDissmissRequest = {
                        navigator.navigate(
                            "/home",
                            options = NavOptions(
                                popUpTo = PopUpTo(
                                    "/purchases/{idProduct}",
                                    inclusive = true
                                )
                            )
                        )
                    },
                    onSubmit = { client, materials, deliveryAddress, total, product ->
                        viewModelPurchase.createClientAndDelivery(
                            client,
                            materials,
                            deliveryAddress,
                            total,
                            product
                        )
                        if (viewModelPurchase.isSaves) {
                            navigator.navigate(
                                "/home",
                                options = NavOptions(
                                    popUpTo = PopUpTo(
                                        "/purchases/{idProduct}",
                                        inclusive = true
                                    )
                                )
                            )
                            viewModelDetails.getDetails()
                            viewModelDetails.getPedidos()
                            viewModelDetails.getInvoices()
                        }
                    })
            }
        }

        scene("/details") {
            DetailsScreen(
                viewModelDetails.pedidos,
                viewModelDetails.details,
                viewModelDetails.invoices,
                onDeletePedido = { viewModelDetails.deletePedido(it)})
        }
    }
}