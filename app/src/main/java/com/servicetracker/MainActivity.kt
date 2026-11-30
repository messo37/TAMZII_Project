package com.servicetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.servicetracker.ui.DeviceViewModel
import com.servicetracker.ui.device.DeviceDetailScreen
import com.servicetracker.ui.device.DeviceEditScreen
import com.servicetracker.ui.device.DeviceListScreen
import com.servicetracker.ui.record.RecordEditScreen
import com.servicetracker.ui.theme.ServiceTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ServiceTrackerTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: DeviceViewModel = viewModel()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            DeviceListScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate("edit/0") },
                onDeviceClick = { id -> navController.navigate("detail/$id") }
            )
        }
        composable("detail/{id}") { entry ->
            val id = entry.arguments?.getString("id")?.toLong() ?: 0L
            DeviceDetailScreen(
                deviceId = id,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate("edit/$id") },
                onAddRecord = { navController.navigate("record/$id/0") },
                onRecordClick = { recordId -> navController.navigate("record/$id/$recordId") }
            )
        }
        composable("edit/{id}") { entry ->
            val id = entry.arguments?.getString("id")?.toLong() ?: 0L
            DeviceEditScreen(
                deviceId = id,
                viewModel = viewModel,
                onDone = { navController.popBackStack() }
            )
        }
        composable("record/{deviceId}/{recordId}") { entry ->
            val deviceId = entry.arguments?.getString("deviceId")?.toLong() ?: 0L
            val recordId = entry.arguments?.getString("recordId")?.toLong() ?: 0L
            RecordEditScreen(
                deviceId = deviceId,
                recordId = recordId,
                viewModel = viewModel,
                onDone = { navController.popBackStack() }
            )
        }
    }
}