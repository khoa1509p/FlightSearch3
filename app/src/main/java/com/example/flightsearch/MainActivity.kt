package com.example.flightsearch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearch.data.Airport
import com.example.flightsearch.data.Favorite
import com.example.flightsearch.ui.FlightRoute
import com.example.flightsearch.ui.FlightSearchViewModel
import com.example.flightsearch.ui.theme.FlightSearchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FlightSearchTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    FlightSearchApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightSearchApp(
    viewModel: FlightSearchViewModel = viewModel(factory = FlightSearchViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Flight Search", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // 1. Thanh tìm kiếm thông minh
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                placeholder = { Text("Nhập mã sân bay hoặc tên thành phố...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Điều phối hiển thị nội dung dựa trên trạng thái của người dùng
            when {
                // Trường hợp 1: Người dùng chưa gõ gì -> Hiển thị danh sách chuyến bay Yêu thích
                uiState.searchQuery.isBlank() -> {
                    Text(
                        text = "Chuyến bay yêu thích",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    if (uiState.favoriteList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Chưa có chuyến bay yêu thích nào.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.favoriteList) { favorite ->
                                FavoriteRouteCard(favorite = favorite)
                            }
                        }
                    }
                }

                // Trường hợp 2: Người dùng đang chọn một sân bay cụ thể -> Hiển thị các tuyến bay đi từ sân bay đó
                uiState.selectedAirport != null -> {
                    Text(
                        text = "Đường bay từ từ ${uiState.selectedAirport!!.iataCode}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.flightRoutesList) { route ->
                            FlightRouteCard(
                                route = route,
                                onFavoriteClick = { viewModel.toggleFavorite(route) }
                            )
                        }
                    }
                }

                // Trường hợp 3: Người dùng đang gõ chữ -> Hiển thị danh sách gợi ý Sân bay tìm được
                else -> {
                    Text(
                        text = "Kết quả gợi ý",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    if (uiState.airportList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Không tìm thấy sân bay nào phù hợp.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn {
                            items(uiState.airportList) { airport ->
                                AirportRow(
                                    airport = airport,
                                    onAirportClick = { viewModel.onAirportSelected(airport) }
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Hàng hiển thị từng sân bay trong danh sách gợi ý
@Composable
fun AirportRow(
    airport: Airport,
    onAirportClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAirportClick() }
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = airport.iataCode,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.width(60.dp)
        )
        Text(
            text = airport.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

// Thẻ hiển thị Tuyến bay cụ thể (kèm nút Ngôi sao để thích/bỏ thích)
@Composable
fun FlightRouteCard(
    route: FlightRoute,
    onFavoriteClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("KHỞI HÀNH", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(route.departureAirport.iataCode, fontWeight = FontWeight.Bold, modifier = Modifier.width(50.dp))
                    Text(route.departureAirport.name, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("ĐIỂM ĐẾN", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(route.destinationAirport.iataCode, fontWeight = FontWeight.Bold, modifier = Modifier.width(50.dp))
                    Text(route.destinationAirport.name, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (route.isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                    contentDescription = "Favorite",
                    tint = if (route.isFavorite) Color(0xFFFFB300) else Color.Gray
                )
            }
        }
    }
}

// Thẻ hiển thị các Tuyến bay đã lưu trong danh sách Yêu thích ở màn hình chính
@Composable
fun FavoriteRouteCard(favorite: Favorite) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Tuyến bay: ", fontWeight = FontWeight.SemiBold)
                    Text(favorite.departureCode, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(" ➔ ", fontWeight = FontWeight.Bold)
                    Text(favorite.destinationCode, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Starred",
                tint = Color(0xFFFFB300)
            )
        }
    }
}