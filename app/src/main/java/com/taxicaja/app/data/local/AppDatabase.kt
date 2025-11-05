package com.taxicaja.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.taxicaja.app.data.local.dao.DailySummaryDao
import com.taxicaja.app.data.local.dao.MaintenanceDao
import com.taxicaja.app.data.local.dao.RentalDao
import com.taxicaja.app.data.local.dao.TransactionDao
import com.taxicaja.app.data.local.entity.DailySummaryEntity
import com.taxicaja.app.data.local.entity.MaintenanceEntity
import com.taxicaja.app.data.local.entity.RentalEntity
import com.taxicaja.app.data.local.entity.TransactionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Database(
    entities = [
        TransactionEntity::class,
        MaintenanceEntity::class,
        RentalEntity::class,
        DailySummaryEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun maintenanceDao(): MaintenanceDao
    abstract fun rentalDao(): RentalDao
    abstract fun dailySummaryDao(): DailySummaryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "taxicaja.db"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        scope.launch {
                            // Database initialized lazily - prepopulate if needed in the future
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
