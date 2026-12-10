package com.gas.pam_ucp2.uicontroller


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gas.pam_ucp2.uicontroller.route.DestinasiDetail
import com.gas.pam_ucp2.uicontroller.route.DestinasiEdit
import com.gas.pam_ucp2.uicontroller.route.DestinasiEntry
import com.gas.pam_ucp2.uicontroller.route.DestinasiHome
import com.gas.pam_ucp2.uicontroller.route.DestinasiLogin
import com.gas.pam_ucp2.uicontroller.route.DestinasiRegister
import com.gas.pam_ucp2.view.HalamanDetail
import com.gas.pam_ucp2.view.HalamanEdit
import com.gas.pam_ucp2.view.HalamanEntry
import com.gas.pam_ucp2.view.HalamanHome
import com.gas.pam_ucp2.view.HalamanLogin
import com.gas.pam_ucp2.view.HalamanRegister
import com.gas.pam_ucp2.viewmodel.LoginViewModel
import com.gas.pam_ucp2.viewmodel.PenyediaViewModel

@Composable
fun TernakApp(
    navController: NavHostController = rememberNavController(),
    loginViewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val savedToken by loginViewModel.tokenFlow.collectAsState(initial = "LOADING")

    if (savedToken == "LOADING") {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val startDestination = if (!savedToken.isNullOrBlank()) {
        DestinasiHome.route
    } else {
        DestinasiLogin.route
    }

    DestinasiNavigasiApp(
        navController = navController,
        startDestination = startDestination
    )
}

@Composable
fun DestinasiNavigasiApp(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // 1. Layar Login
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        // 2. Layar Register
        composable(DestinasiRegister.route) {
            HalamanRegister(
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                navigateBack = {
                    navController.navigateUp()
                }
            )
        }

        // 3. Layar Utama (Daftar Katalog & Search)
        composable(DestinasiHome.route) {
            HalamanHome(
                navigateToItemEntry = {
                    navController.navigate(DestinasiEntry.route)
                },
                navigateToItemDetail = { hewanId ->
                    navController.navigate("${DestinasiDetail.route}/$hewanId")
                },
                onLogoutSuccess = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // 4. Layar Tambah Ternak
        composable(DestinasiEntry.route) {
            HalamanEntry(
                navigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 5. Layar Detail Ternak
        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetail.hewanIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            HalamanDetail(
                navigateToEditItem = { hewanId ->
                    navController.navigate("${DestinasiEdit.route}/$hewanId")
                },
                navigateBack = {
                    navController.navigateUp()
                }
            )
        }

        // 6. Layar Edit Ternak
        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEdit.hewanIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            HalamanEdit(
                navigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}