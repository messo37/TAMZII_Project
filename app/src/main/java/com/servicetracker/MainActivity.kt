package com.servicetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.servicetracker.ui.DeviceViewModel
import com.servicetracker.ui.screens.DeviceEditScreen
import com.servicetracker.ui.screens.DeviceListScreen
import com.servicetracker.ui.theme.ServiceTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ServiceTrackerTheme {
                ServiceTrackerNavHost()
            }
        }
    }
}

object Routes {
    const val LIST = "list"
    const val EDIT = "edit/{id}"
    fun edit(id: Long = 0L) = "edit/$id"
}

@Composable
fun ServiceTrackerNavHost() {
    val navController = rememberNavController()
    val viewModel: DeviceViewModel = viewModel(factory = DeviceViewModel.Factory)

    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            DeviceListScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate(Routes.edit()) },
                onDeviceClick = { id -> navController.navigate(Routes.edit(id)) }
            )
        }
        composable(
            Routes.EDIT,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            DeviceEditScreen(
                deviceId = entry.arguments?.getLong("id") ?: 0L,
                viewModel = viewModel,
                onDone = { navController.popBackStack() }
            )
        }
    }
}