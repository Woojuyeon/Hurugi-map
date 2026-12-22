package ddwu.com.mobile.locationsample.ui.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.android.gms.maps.model.LatLng

object MainDestinations {
    const val MAP_ROUTE = "map"
    const val RECORD_LOCATION_ROUTE = "recordLocation"
}

@Composable
fun MainRoute(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: LocationViewModel = viewModel(),
) {

    val targetLocation by viewModel.targetLocation.collectAsStateWithLifecycle()
    val isDrawLine by viewModel.isDrawLine.collectAsState()
    val markers by viewModel.markers.collectAsState()
    val pathPoints by viewModel.pathPoints.collectAsState()
//    val selectedLocation by viewModel.selectedLocation.collectAsState()
    val address = viewModel.address

    NavHost(
        navController = navController,
        startDestination = MainDestinations.MAP_ROUTE,
        modifier = modifier,
    ) {
        composable(MainDestinations.MAP_ROUTE) {
            MapScreen(
                targetLocation = targetLocation,
                isDrawLine = isDrawLine,
                markers = markers,
                pathPoints = pathPoints,
                onIsDrawLineChanged = viewModel::setIsDrawLine,
                onMapLongClick = { location ->
//                    viewModel.setSelectedLocation(location)     // 현재 중심위치로 위치 갱신 - 롱클릭 위치로 이동하고 싶을 떼 선택사항
                    viewModel.getLocationAddress(location)      // Reverse Geocoding 수행
                    navController.navigate("${MainDestinations.RECORD_LOCATION_ROUTE}?lat=${location.latitude}&lng=${location.longitude}")
                },
                onAddPathPoint = viewModel::addPathPoint,
                onClearPathPoints = viewModel::clearPathPoints,
                onSaveLocation = { location ->
                    viewModel.setTargetLocation(location)   // 현재 중심위치로 위
                    viewModel.getLocationAddress(location)  // Reverse Geocoding 수행
                    navController.navigate("${MainDestinations.RECORD_LOCATION_ROUTE}?lat=${location.latitude}&lng=${location.longitude}")
                },
                onStartLocationUpdates = viewModel::startLocationUpdates,
                onStopLocationUpdates = viewModel::stopLocationUpdates,
            )
        }
        composable(
            route = "${MainDestinations.RECORD_LOCATION_ROUTE}?lat={lat}&lng={lng}",
            arguments = listOf(
                navArgument("lat") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("lng") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) { backStackEntry ->
            val latStr = backStackEntry.arguments?.getString("lat") // 매개변수로 전달하는 lat의 값 String
            val lngStr = backStackEntry.arguments?.getString("lng") // 매개변수로 전달하는 lng의 값 String
            val lat = latStr?.toDoubleOrNull()  // double형 변환
            val lng = lngStr?.toDoubleOrNull()  // double형 변환
            val navLocation = if ((lat != null) && (lng != null)) LatLng(lat, lng) else null    // LatLng 객체 생성
            val location = navLocation // ?: selectedLocation

            /*Reverse Geocoding 수행은 저장화면을 띄우는 이벤트 처리 부분이 보다 적합하므로 해당 부분으로 이동
            * onMapLongClick 과 onSaveLocation 부분 */

            RecordLocationScreen(
                location = location,
                address = address,
                onSave = { loc, title, memo ->
                    viewModel.saveRecord(loc, title, memo)  // viewModel의 saveRecord() 함수 호출
                    navController.popBackStack()    // 이전 화면 복귀
                },
            ) {
                navController.popBackStack()    // 이전 화면 복귀
            }
        }
    }
}
