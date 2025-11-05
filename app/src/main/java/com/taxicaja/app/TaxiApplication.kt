package com.taxicaja.app

import android.app.Application
import com.taxicaja.app.data.local.AppDatabase
import com.taxicaja.app.data.repository.TaxiRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class TaxiApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob())

    private val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { TaxiRepository(database, this) }
}
