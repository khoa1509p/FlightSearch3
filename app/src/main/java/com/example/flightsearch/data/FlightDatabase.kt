package com.example.flightsearch.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Airport::class, Favorite::class], version = 1, exportSchema = false)
abstract class FlightDatabase : RoomDatabase() {

    abstract fun airportDao(): AirportDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var Instance: FlightDatabase? = null

        fun getDatabase(context: Context): FlightDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    FlightDatabase::class.java,
                    "flight_search_auto_database" // Tên DB mới hoàn toàn để kích hoạt tự động tạo dữ liệu
                )
                    // Tuyệt chiêu: Tự động chạy lệnh nạp dữ liệu khi DB được tạo lần đầu
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Thực thi chèn dữ liệu mẫu chạy ngầm
                            CoroutineScope(Dispatchers.IO).launch {
                                insertInitialData(db)
                            }
                        }
                    })
                    .build()
                    .also { Instance = it }
            }
        }

        // Hàm chứa các lệnh SQL chạy tự động để nạp dữ liệu sân bay chuẩn Google
        private fun insertInitialData(db: SupportSQLiteDatabase) {
            db.execSQL("INSERT INTO airport (id, name, iata_code, passengers) VALUES (1, 'Josep Tarradellas Barcelona-El Prat Airport', 'BCN', 52680000);")
            db.execSQL("INSERT INTO airport (id, name, iata_code, passengers) VALUES (2, 'Düsseldorf International Airport', 'DUS', 25500000);")
            db.execSQL("INSERT INTO airport (id, name, iata_code, passengers) VALUES (3, 'Athens International Airport', 'ATH', 24100000);")
            db.execSQL("INSERT INTO airport (id, name, iata_code, passengers) VALUES (4, 'Leonardo da Vinci International Airport', 'FCO', 43500000);")
            db.execSQL("INSERT INTO airport (id, name, iata_code, passengers) VALUES (5, 'Brussels Airport', 'BRU', 26300000);")
            db.execSQL("INSERT INTO airport (id, name, iata_code, passengers) VALUES (6, 'Copenhagen Airport', 'CPH', 30200000);")
            db.execSQL("INSERT INTO airport (id, name, iata_code, passengers) VALUES (7, 'Sofia Airport', 'SOF', 7100000);")
            db.execSQL("INSERT INTO airport (id, name, iata_code, passengers) VALUES (8, 'Dublin Airport', 'DUB', 32900000);")
            db.execSQL("INSERT INTO airport (id, name, iata_code, passengers) VALUES (9, 'Sheremetyevo - A.S. Pushkin International Airport', 'SVO', 49900000);")
        }
    }
}