package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserAccount::class,
        CryptoAlert::class,
        Web3Airdrop::class,
        RealEstateProperty::class,
        SystemEventLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CryptalsDatabase : RoomDatabase() {
    abstract fun dao(): CryptalsDao

    companion object {
        @Volatile
        private var INSTANCE: CryptalsDatabase? = null

        fun getDatabase(context: Context): CryptalsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CryptalsDatabase::class.java,
                    "cryptals_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
