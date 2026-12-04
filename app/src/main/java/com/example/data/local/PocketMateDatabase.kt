package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BudgetSettingsEntity::class,
        TransactionEntity::class,
        ExtraIncomeEntity::class,
        SplitEntity::class,
        SavingsGoalEntity::class,
        PastMonthEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PocketMateDatabase : RoomDatabase() {
    abstract fun pocketMateDao(): PocketMateDao

    companion object {
        @Volatile
        private var INSTANCE: PocketMateDatabase? = null

        fun getInstance(context: Context): PocketMateDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PocketMateDatabase::class.java,
                    "pocketmate_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
