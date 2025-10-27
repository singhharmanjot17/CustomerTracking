package com.example.customertracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.customertracker.data.AppDatabase
import com.example.customertracker.data.Customer
import com.example.customertracker.data.CustomerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class InsertResult {
    object Success : InsertResult()
    data class Duplicate(val customerId: Int) : InsertResult()
    object Failure : InsertResult()
}

class CustomerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CustomerRepository
    private val _searchQuery = MutableStateFlow("")

    private val _insertResult = MutableSharedFlow<InsertResult>()
    val insertResult: SharedFlow<InsertResult> = _insertResult.asSharedFlow()

    val allCustomers: StateFlow<List<Customer>>

    init {
        val customerDao = AppDatabase.getDatabase(application).customerDao()
        repository = CustomerRepository(customerDao)
        allCustomers = _searchQuery
            .flatMapLatest { query ->
                if (query.isBlank()) {
                    repository.allCustomers
                } else {
                    repository.searchCustomers("%${query}%")
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun insert(customer: Customer) {
        viewModelScope.launch {
            val existingCustomer = repository.getCustomerByPhone(customer.phone)
            if (existingCustomer != null) {
                _insertResult.emit(InsertResult.Duplicate(existingCustomer.id))
            } else {
                try {
                    repository.insert(customer)
                    _insertResult.emit(InsertResult.Success)
                } catch (e: Exception) {
                    val checkedCustomer = repository.getCustomerByPhone(customer.phone)
                    if(checkedCustomer != null) {
                        _insertResult.emit(InsertResult.Duplicate(checkedCustomer.id))
                    } else {
                        _insertResult.emit(InsertResult.Failure)
                    }
                }
            }
        }
    }

    fun update(customer: Customer) = viewModelScope.launch {
        repository.update(customer)
    }

    fun delete(customer: Customer) = viewModelScope.launch {
        repository.delete(customer)
    }

    fun getCustomerById(id: Int): Flow<Customer> {
        return repository.getCustomerById(id)
    }

    fun searchCustomers(query: String) {
        _searchQuery.value = query
    }
}