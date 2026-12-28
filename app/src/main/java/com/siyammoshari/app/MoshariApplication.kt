package com.siyammoshari.app

import android.app.Application
import com.siyammoshari.app.data.db.AppDatabase
import com.siyammoshari.app.data.repository.MoshariRepository

class MoshariApplication : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    val repository: MoshariRepository by lazy {
        MoshariRepository(
            productDao = database.productDao(),
            customerDao = database.customerDao(),
            orderDao = database.orderDao()
        )
    }
}
