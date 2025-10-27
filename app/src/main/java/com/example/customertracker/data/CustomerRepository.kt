package com.example.customertracker.data

import kotlinx.coroutines.flow.Flow

class CustomerRepository(private val customerDao: CustomerDao) {

    val allCustomers: Flow<List<Customer>> = customerDao.getAllCustomers()

    suspend fun insert(customer: Customer) {
        customerDao.insert(customer)
    }

    suspend fun update(customer: Customer) {
        customerDao.update(customer)
    }

    suspend fun delete(customer: Customer) {
        customerDao.delete(customer)
    }

    fun getCustomerById(id: Int): Flow<Customer> {
        return customerDao.getCustomerById(id)
    }

    suspend fun getCustomerByPhone(phone: String): Customer? {
        return customerDao.getCustomerByPhone(phone)
    }

    fun searchCustomers(searchQuery: String): Flow<List<Customer>> {
        return customerDao.searchCustomers(searchQuery)
    }
}