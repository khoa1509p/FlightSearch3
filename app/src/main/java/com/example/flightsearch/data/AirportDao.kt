package com.example.flightsearch.data

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AirportDao {
    // Tìm kiếm theo Mã sân bay hoặc Tên sân bay, sắp xếp theo độ phổ biến giảm dần
    @Query("""
        SELECT * FROM airport 
        WHERE iata_code LIKE '%' || :searchQuery || '%' 
        OR name LIKE '%' || :searchQuery || '%' 
        ORDER BY passengers DESC
    """)
    fun getAirportsBySearch(searchQuery: String): Flow<List<Airport>>

    // Lấy toàn bộ danh sách sân bay khi chưa nhập từ khóa
    @Query("SELECT * FROM airport ORDER BY passengers DESC")
    fun getAllAirports(): Flow<List<Airport>>
}