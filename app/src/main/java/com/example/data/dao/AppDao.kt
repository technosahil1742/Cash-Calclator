package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entities.BillingEntryEntity
import com.example.data.entities.CashCounterEntryEntity
import com.example.data.entities.KhataCustomerEntity
import com.example.data.entities.KhataTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CashCounterDao {
    @Query("SELECT * FROM counter_entries ORDER BY timestamp DESC")
    fun getAll(): Flow<List<CashCounterEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: CashCounterEntryEntity)

    @Query("DELETE FROM counter_entries WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM counter_entries")
    suspend fun clearAll()
}

@Dao
interface BillingDao {
    @Query("SELECT * FROM billing_entries ORDER BY timestamp DESC")
    fun getAll(): Flow<List<BillingEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: BillingEntryEntity)

    @Query("DELETE FROM billing_entries WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM billing_entries")
    suspend fun clearAll()
}

@Dao
interface KhataDao {
    @Query("SELECT * FROM khata_customers ORDER BY createdAt DESC")
    fun getAllCustomers(): Flow<List<KhataCustomerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: KhataCustomerEntity)

    @Update
    suspend fun updateCustomer(customer: KhataCustomerEntity)

    @Query("DELETE FROM khata_customers WHERE id = :customerId")
    suspend fun deleteCustomer(customerId: String)

    @Query("SELECT * FROM khata_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<KhataTransactionEntity>>

    @Query("SELECT * FROM khata_transactions WHERE customerId = :customerId ORDER BY timestamp DESC")
    fun getTransactionsForCustomer(customerId: String): Flow<List<KhataTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: KhataTransactionEntity)

    @Query("DELETE FROM khata_transactions WHERE id = :txId")
    suspend fun deleteTransaction(txId: String)

    @Query("DELETE FROM khata_transactions WHERE customerId = :customerId")
    suspend fun deleteTransactionsForCustomer(customerId: String)

    @Query("DELETE FROM khata_customers")
    suspend fun clearAllCustomers()

    @Query("DELETE FROM khata_transactions")
    suspend fun clearAllTransactions()
}
