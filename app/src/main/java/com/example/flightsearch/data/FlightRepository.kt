package com.example.flightsearch.data

import kotlinx.coroutines.flow.Flow

// 1. Định nghĩa Interface quy chuẩn các chức năng app cần
interface FlightRepository {
    fun getAirportsBySearchStream(query: String): Flow<List<Airport>>
    fun getAllAirportsStream(): Flow<List<Airport>>
    fun getAllFavoritesStream(): Flow<List<Favorite>>
    suspend fun insertFavorite(favorite: Favorite)
    suspend fun deleteFavorite(favorite: Favorite)
}

// 2. Class thực thi lấy dữ liệu thực tế từ các DAO trong Room
class OfflineFlightRepository(
    private val airportDao: AirportDao,
    private val favoriteDao: FavoriteDao
) : FlightRepository {
    override fun getAirportsBySearchStream(query: String): Flow<List<Airport>> = airportDao.getAirportsBySearch(query)
    override fun getAllAirportsStream(): Flow<List<Airport>> = airportDao.getAllAirports()
    override fun getAllFavoritesStream(): Flow<List<Favorite>> = favoriteDao.getAllFavorites()
    override suspend fun insertFavorite(favorite: Favorite) = favoriteDao.insertFavorite(favorite)
    override suspend fun deleteFavorite(favorite: Favorite) = favoriteDao.deleteFavorite(favorite)
}