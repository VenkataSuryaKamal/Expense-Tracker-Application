package com.example.expensestracker.view

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.expensestracker.data.repository
import com.example.expensestracker.view.screens.*
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.expensestracker.viewmodel.MainViewModel
import com.example.expensestracker.viewmodel.MonthDetailViewModel
import com.example.expensestracker.viewmodel.ViewModelFactory

object AppRoutes {
    const val HOME = "home"
    const val CREATE_SHEET = "create_sheet"
    const val SHEET_DETAIL = "sheet_detail"
    const val CHARTS = "charts"
    fun sheetDetailRoute(id: Long) = "$SHEET_DETAIL/$id"
}

@Composable
fun AppNavHost(repository: repository, navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = AppRoutes.HOME) {
        composable(AppRoutes.HOME) {
            val vm: MainViewModel = viewModel(factory = ViewModelFactory(repository))
            HomeScreen(
                mainViewModel = vm,
                onOpenSheet = { id -> navController.navigate(AppRoutes.sheetDetailRoute(id)) },
                onCreate = { navController.navigate(AppRoutes.CREATE_SHEET) },
                onCharts = { navController.navigate(AppRoutes.CHARTS) }
            )
        }

        composable(AppRoutes.CREATE_SHEET) {
            val vm: MainViewModel = viewModel(factory = ViewModelFactory(repository))
            CreateSheetScreen(mainViewModel = vm, onCreated = { navController.popBackStack() }, onCancel = { navController.popBackStack() })
        }

        composable(
            route = "${AppRoutes.SHEET_DETAIL}/{sheetId}",
            arguments = listOf(navArgument("sheetId") { type = NavType.LongType })
        ) { back ->
            val sheetId = back.arguments?.getLong("sheetId") ?: 0L
            val factory = ViewModelFactory(repository, sheetId)
            val detailVm: MonthDetailViewModel = viewModel(factory = factory)
            SheetDetailScreen(sheetId = sheetId, detailViewModel = detailVm, onBack = { navController.popBackStack() })
        }

        composable(AppRoutes.CHARTS) {
            ChartsScreen(onBack = { navController.popBackStack() }, repository = repository)
        }
    }
}
