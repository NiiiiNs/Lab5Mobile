package com.example.lab5.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.lab5.data.local.dao.AirportDao
import com.example.lab5.data.local.dao.FavoriteDao
import com.example.lab5.data.local.dao.FlightDao
import com.example.lab5.data.local.entity.Airport
import com.example.lab5.data.local.entity.FavoriteFlight
import com.example.lab5.data.local.entity.Flight

@Database(
    entities = [Airport::class, Flight::class, FavoriteFlight::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase(){
    abstract fun airportDao(): AirportDao
    abstract fun flightDao(): FlightDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flight_search.db"
                )
                    .createFromAsset("database/flight_search.db")

                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}