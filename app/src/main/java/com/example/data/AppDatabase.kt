package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.BillingDao
import com.example.data.dao.CashCounterDao
import com.example.data.dao.KhataDao
import com.example.data.entities.BillingEntryEntity
import com.example.data.entities.CashCounterEntryEntity
import com.example.data.entities.KhataCustomerEntity
import com.example.data.entities.KhataTransactionEntity

@Database(
    entities = [
        CashCounterEntryEntity::class,
        BillingEntryEntity::class,
        KhataCustomerEntity::class,
        KhataTransactionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cashCounterDao(): CashCounterDao
    abstract fun billingDao(): BillingDao
    abstract fun khataDao(): KhataDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cash_calculator_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
