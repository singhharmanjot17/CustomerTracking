package com.example.customertracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.customertracker.ui.AddCustomerScreen
import com.example.customertracker.ui.CustomerListScreen
import com.example.customertracker.ui.CustomerScreens
import com.example.customertracker.ui.CustomerViewModel
import com.example.customertracker.ui.EditCustomerScreen
import com.example.customertracker.ui.ViewCustomerScreen
import com.example.customertracker.ui.theme.CustomerTrackerTheme

class MainActivity : ComponentActivity() {
    private val customerViewModel: CustomerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CustomerTrackerTheme {
                CustomerApp(customerViewModel)
            }
        }
    }
}

@Composable
fun CustomerApp(customerViewModel: CustomerViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = CustomerScreens.AddCustomer) {
        composable(CustomerScreens.CustomerList) {
            CustomerListScreen(customerViewModel, navController)
        }
        composable(CustomerScreens.AddCustomer) {
            AddCustomerScreen(customerViewModel, navController)
        }
        composable(
            route = CustomerScreens.ViewCustomer,
            arguments = listOf(navArgument("customerId") { type = NavType.IntType })
        ) { backStackEntry ->
            val customerId = backStackEntry.arguments?.getInt("customerId")
            customerId?.let {
                ViewCustomerScreen(
                    customerViewModel = customerViewModel,
                    navController = navController,
                    customerId = it
                )
            }
        }
        composable(
            route = CustomerScreens.EditCustomer,
            arguments = listOf(navArgument("customerId") { type = NavType.IntType })
        ) { backStackEntry ->
            val customerId = backStackEntry.arguments?.getInt("customerId")
            customerId?.let {
                EditCustomerScreen(
                    customerViewModel = customerViewModel,
                    navController = navController,
                    customerId = it
                )
            }
        }
    }
}