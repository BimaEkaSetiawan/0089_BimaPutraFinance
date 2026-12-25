package com.example.bimaputrafinance.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bimaputrafinance.AppContainer
import com.example.bimaputrafinance.model.NotaFileManager
import com.example.bimaputrafinance.ui.auth.AuthViewModel
import com.example.bimaputrafinance.ui.auth.AuthViewModelFactory
import com.example.bimaputrafinance.ui.auth.LoginScreen
import com.example.bimaputrafinance.ui.auth.RegisterScreen
import com.example.bimaputrafinance.ui.beranda.BerandaScreen
import com.example.bimaputrafinance.ui.beranda.BerandaViewModelFactory
import com.example.bimaputrafinance.ui.common.LoadingBox
import com.example.bimaputrafinance.ui.laporan.LaporanScreen
import com.example.bimaputrafinance.ui.laporan.LaporanViewModelFactory
import com.example.bimaputrafinance.ui.pelanggan.PelangganFormScreen
import com.example.bimaputrafinance.ui.pelanggan.PelangganListScreen
import com.example.bimaputrafinance.ui.pelanggan.PelangganViewModelFactory
import com.example.bimaputrafinance.ui.petani.PetaniFormScreen
import com.example.bimaputrafinance.ui.petani.PetaniListScreen
import com.example.bimaputrafinance.ui.petani.PetaniViewModelFactory
import com.example.bimaputrafinance.ui.produk.ProdukFormScreen
import com.example.bimaputrafinance.ui.produk.ProdukListScreen
import com.example.bimaputrafinance.ui.produk.ProdukViewModelFactory
import com.example.bimaputrafinance.ui.pembelian.PembelianFormScreen
import com.example.bimaputrafinance.ui.pembelian.PembelianListScreen
import com.example.bimaputrafinance.ui.pembelian.PembelianViewModelFactory
import com.example.bimaputrafinance.ui.penjualan.PenjualanFormScreen
import com.example.bimaputrafinance.ui.penjualan.PenjualanListScreen
import com.example.bimaputrafinance.ui.penjualan.PenjualanViewModelFactory
import com.example.bimaputrafinance.ui.pengeluaran.PengeluaranFormScreen
import com.example.bimaputrafinance.ui.pengeluaran.PengeluaranListScreen
import com.example.bimaputrafinance.ui.pengeluaran.PengeluaranViewModelFactory
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    var startDestination by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val notaFileManager = remember { NotaFileManager(context) }

    LaunchedEffect(Unit) {
        // Cek token saat mulai
        val hasToken = !container.tokenStore.accessToken.firstOrNull().isNullOrEmpty()
        startDestination = if (hasToken) Routes.Beranda.route else Routes.Login.route

        // Dengarkan sinyal sesi berakhir (401 yang gagal direfresh)
        coroutineScope.launch {
            container.sessionExpiredFlow.collect {
                navController.navigate(Routes.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    if (startDestination == null) {
        LoadingBox(modifier = modifier)
        return
    }

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(container.authRepository)
    )

    NavHost(
        navController = navController,
        startDestination = startDestination!!,
        modifier = modifier
    ) {
        composable(Routes.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToBeranda = {
                    navController.navigate(Routes.Beranda.route) {
                        popUpTo(Routes.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.Register.route)
                }
            )
        }
        composable(Routes.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable(Routes.Beranda.route) {
            BerandaScreen(
                viewModel = viewModel(factory = BerandaViewModelFactory(container.stokRepository)),
                onNavigateToPetani = {
                    navController.navigate(Routes.PetaniList.route)
                },
                onNavigateToPelanggan = {
                    navController.navigate(Routes.PelangganList.route)
                },
                onNavigateToProduk = {
                    navController.navigate(Routes.ProdukList.route)
                },
                onNavigateToPembelian = {
                    navController.navigate(Routes.PembelianList.route)
                },
                onNavigateToPenjualan = {
                    navController.navigate(Routes.PenjualanList.route)
                },
                onNavigateToPengeluaran = {
                    navController.navigate(Routes.PengeluaranList.route)
                },
                onNavigateToLaporan = {
                    navController.navigate(Routes.Laporan.route)
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // --- Master Petani ---
        composable(Routes.PetaniList.route) {
            PetaniListScreen(
                viewModel = viewModel(factory = PetaniViewModelFactory(container.petaniRepository)),
                onNavigateToForm = { id ->
                    navController.navigate(Routes.PetaniForm.createRoute(id))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.PetaniForm.route,
            arguments = listOf(navArgument("id") {
                type = NavType.StringType
                nullable = true
            })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            PetaniFormScreen(
                viewModel = viewModel(factory = PetaniViewModelFactory(container.petaniRepository)),
                petaniId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- Master Pelanggan ---
        composable(Routes.PelangganList.route) {
            PelangganListScreen(
                viewModel = viewModel(factory = PelangganViewModelFactory(container.pelangganRepository)),
                onNavigateToForm = { id ->
                    navController.navigate(Routes.PelangganForm.createRoute(id))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.PelangganForm.route,
            arguments = listOf(navArgument("id") {
                type = NavType.StringType
                nullable = true
            })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            PelangganFormScreen(
                viewModel = viewModel(factory = PelangganViewModelFactory(container.pelangganRepository)),
                pelangganId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- Master Produk ---
        composable(Routes.ProdukList.route) {
            ProdukListScreen(
                viewModel = viewModel(factory = ProdukViewModelFactory(container.produkRepository)),
                onNavigateToForm = { id ->
                    navController.navigate(Routes.ProdukForm.createRoute(id))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.ProdukForm.route,
            arguments = listOf(navArgument("id") {
                type = NavType.StringType
                nullable = true
            })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            ProdukFormScreen(
                viewModel = viewModel(factory = ProdukViewModelFactory(container.produkRepository)),
                produkId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- Pembelian ---
        composable(Routes.PembelianList.route) {
            PembelianListScreen(
                viewModel = viewModel(factory = PembelianViewModelFactory(container.pembelianRepository)),
                onNavigateToForm = { id ->
                    navController.navigate(Routes.PembelianForm.createRoute(id))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.PembelianForm.route,
            arguments = listOf(navArgument("id") {
                type = NavType.StringType
                nullable = true
            })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            PembelianFormScreen(
                viewModel = viewModel(factory = PembelianViewModelFactory(
                    pembelianRepo = container.pembelianRepository,
                    petaniRepo = container.petaniRepository,
                    produkRepo = container.produkRepository
                )),
                pembelianId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- Penjualan ---
        composable(Routes.PenjualanList.route) {
            PenjualanListScreen(
                viewModel = viewModel(factory = PenjualanViewModelFactory(container.penjualanRepository)),
                onNavigateToForm = { id ->
                    navController.navigate(Routes.PenjualanForm.createRoute(id))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.PenjualanForm.route,
            arguments = listOf(navArgument("id") {
                type = NavType.StringType
                nullable = true
            })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            PenjualanFormScreen(
                viewModel = viewModel(factory = PenjualanViewModelFactory(
                    penjualanRepo = container.penjualanRepository,
                    pelangganRepo = container.pelangganRepository,
                    produkRepo = container.produkRepository
                )),
                notaFileManager = notaFileManager,
                penjualanId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- Pengeluaran ---
        composable(Routes.PengeluaranList.route) {
            PengeluaranListScreen(
                viewModel = viewModel(factory = PengeluaranViewModelFactory(container.pengeluaranRepository)),
                onNavigateToForm = { id ->
                    navController.navigate(Routes.PengeluaranForm.createRoute(id))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.PengeluaranForm.route,
            arguments = listOf(navArgument("id") {
                type = NavType.StringType
                nullable = true
            })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            PengeluaranFormScreen(
                viewModel = viewModel(factory = PengeluaranViewModelFactory(container.pengeluaranRepository)),
                pengeluaranId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // --- Laporan ---
        composable(Routes.Laporan.route) {
            LaporanScreen(
                viewModel = viewModel(factory = LaporanViewModelFactory(container.laporanRepository)),
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
