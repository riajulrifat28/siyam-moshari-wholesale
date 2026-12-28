package com.siyammoshari.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.siyammoshari.app.data.dao.CustomerDao
import com.siyammoshari.app.data.dao.OrderDao
import com.siyammoshari.app.data.dao.ProductDao
import com.siyammoshari.app.data.entity.CustomerEntity
import com.siyammoshari.app.data.entity.OrderEntity
import com.siyammoshari.app.data.entity.OrderItemEntity
import com.siyammoshari.app.data.entity.ProductEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProductEntity::class,
        CustomerEntity::class,
        OrderEntity::class,
        OrderItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun customerDao(): CustomerDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "siyam_moshari_wholesale.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        scope.launch {
                            INSTANCE?.let { database ->
                                database.productDao().insertProducts(SeedData.initialProducts)
                                database.customerDao().insertCustomers(SeedData.initialCustomers)
                                val (sampleOrder, sampleItems) = SeedData.sampleInitialOrder(System.currentTimeMillis())
                                database.orderDao().insertOrderWithItems(sampleOrder, sampleItems)
                            }
                        }
                    }
                })
                .build()
        }
    }
}
