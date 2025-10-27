package com.example.customertracker.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.customertracker.data.Customer
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

object CustomerScreens {
    const val CustomerList = "customer_list"
    const val AddCustomer = "add_customer"
    const val ViewCustomer = "view_customer/{customerId}"
    const val EditCustomer = "edit_customer/{customerId}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerListScreen(
    customerViewModel: CustomerViewModel,
    navController: NavController
) {
    val customers by customerViewModel.allCustomers.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customers") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(CustomerScreens.AddCustomer) }) {
                Icon(Icons.Default.Add, contentDescription = "Add Customer")
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            TextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    customerViewModel.searchCustomers(it)
                },
                label = { Text("Search") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
            LazyColumn {
                items(customers) { customer ->
                    CustomerListItem(customer, customerViewModel, navController)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerListItem(
    customer: Customer,
    customerViewModel: CustomerViewModel,
    navController: NavController
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { navController.navigate("view_customer/${customer.id}") },
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = customer.name, style = MaterialTheme.typography.titleMedium)
                Text(text = customer.phone, style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = { customerViewModel.delete(customer) }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Customer")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCustomerScreen(
    customerViewModel: CustomerViewModel,
    navController: NavController
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDuplicateDialog by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        customerViewModel.insertResult.collectLatest {
            when (it) {
                is InsertResult.Success -> {
                    navController.navigate(CustomerScreens.CustomerList) {
                        popUpTo(CustomerScreens.AddCustomer) { inclusive = true }
                    }
                }
                is InsertResult.Duplicate -> {
                    showDuplicateDialog = it.customerId
                }
                is InsertResult.Failure -> {
                    scope.launch {
                        snackbarHostState.showSnackbar("An error occurred while adding the customer.")
                    }
                }
            }
        }
    }

    if (showDuplicateDialog != null) {
        AlertDialog(
            onDismissRequest = { showDuplicateDialog = null },
            title = { Text("Duplicate Phone Number") },
            text = { Text("A customer with this phone number already exists.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        navController.navigate("view_customer/$showDuplicateDialog")
                        showDuplicateDialog = null
                    }
                ) {
                    Text("View Existing Customer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDuplicateDialog = null }) {
                    Text("Change Phone Number")
                }
            }
        )
    }

    fun validatePhone(phone: String): Boolean {
        return phone.length == 10 && phone.all { it.isDigit() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Customer") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone") },
                isError = !validatePhone(phone),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            if (!validatePhone(phone) && phone.isNotEmpty()) {
                Text("Phone number must be 10 digits.", color = Color.Red)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (name.isNotBlank() && validatePhone(phone)) {
                        customerViewModel.insert(Customer(name = name, phone = phone))
                    }
                },
                enabled = name.isNotBlank() && validatePhone(phone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Customer")
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = { navController.navigate(CustomerScreens.CustomerList) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("View Customers")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewCustomerScreen(
    customerViewModel: CustomerViewModel,
    navController: NavController,
    customerId: Int
) {
    val customer by customerViewModel.getCustomerById(customerId).collectAsState(initial = null)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(customer?.name ?: "Customer Details") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("edit_customer/$customerId") }) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Customer")
            }
        }
    ) { paddingValues ->
        customer?.let {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text(text = "Name: ${it.name}", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Phone: ${it.phone}", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCustomerScreen(
    customerViewModel: CustomerViewModel,
    navController: NavController,
    customerId: Int
) {
    val customer by customerViewModel.getCustomerById(customerId).collectAsState(initial = null)

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    LaunchedEffect(customer) {
        customer?.let {
            name = it.name
            phone = it.phone
        }
    }

    fun validatePhone(phone: String): Boolean {
        return phone.length == 10 && phone.all { it.isDigit() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Customer") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone") },
                isError = !validatePhone(phone),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            if (!validatePhone(phone) && phone.isNotEmpty()) {
                Text("Phone number must be 10 digits.", color = Color.Red)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (name.isNotBlank() && validatePhone(phone)) {
                        customer?.let {
                            customerViewModel.update(it.copy(name = name, phone = phone))
                            navController.popBackStack()
                        }
                    }
                },
                enabled = name.isNotBlank() && validatePhone(phone),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Changes")
            }
        }
    }
}