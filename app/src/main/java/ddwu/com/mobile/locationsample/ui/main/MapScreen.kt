package ddwu.com.mobile.locationsample.ui.main

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import ddwu.com.mobile.locationsample.R
import ddwu.com.mobile.locationsample.ui.theme.LocationSampleTheme
import kotlin.collections.forEach

@Composable
fun MapScreen(
    modifier: Modifier = Modifier,

    targetLocation: LatLng = LatLng(37.606358, 127.041822),
    isDrawLine: Boolean = false,
    markers: List<LatLng> = emptyList(),
    pathPoints: List<LatLng> = emptyList(),

    onIsDrawLineChanged: (Boolean) -> Unit = {},
    onMapLongClick: (LatLng) -> Unit = {},
    onAddPathPoint: (LatLng) -> Unit = {},
    onClearPathPoints: () -> Unit = {},
    onSaveLocation: (LatLng) -> Unit = {},
    onStartLocationUpdates: () -> Unit = {},
    onStopLocationUpdates: () -> Unit = {}
) {

    var moveAnimation by remember { mutableStateOf(false) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(targetLocation, 17f)
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
//                    onIsDrawLineChanged(true)       // 선 그리기 시작
                    onStartLocationUpdates()
                    moveAnimation = true
                },
                modifier = Modifier.padding(4.dp).weight(1f)
            ) {
                Text("시작")
            }
            Button(
                onClick = {
//                    onIsDrawLineChanged(false)      // 선 그리기 중지
                    onStopLocationUpdates()
                    moveAnimation = false
                },
                modifier = Modifier.padding(4.dp).weight(1f)) {
                Text("중지")
            }
            Button(
                onClick = {
                    onSaveLocation(cameraPositionState.position.target)
                    moveAnimation = false
                },
                modifier = Modifier.padding(4.dp).weight(1f)) {
                Text("위치 저장")
            }
        }

        var mapProperties by remember {     // MapProperties 상태변수 생성
            mutableStateOf(
                MapProperties (
                    mapType = MapType.NORMAL,
                )
            )
        }

        var uiSettings by remember {        // MapUiSettings 상태변수 생성
            mutableStateOf(
                MapUiSettings(
                    compassEnabled = true,
                    zoomControlsEnabled = true,
                    rotationGesturesEnabled = true,
                    scrollGesturesEnabled = true,
                    tiltGesturesEnabled = true,
                    zoomGesturesEnabled = true
                )
            )
        }


        /*isDrawLine의 상태가 바뀔 때 실행*/
//        LaunchedEffect(isDrawLine) {
//            if (isDrawLine) {
//                onAddPathPoint(cameraPositionState.position.target)     // 그리기 시작 시 시작점 추가
//
//                snapshotFlow {     // 지도의 중앙 위치정보를 지속적으로 확인
//                    cameraPositionState.position.target
//                }.collect { newCenter ->        // 위치정보 변경이 있을 경우 수집하여 pathPoints에 추가
//                    onAddPathPoint(newCenter)
//                }
//            } else {
//                onClearPathPoints()
//            }
//        }

        /*targetLocation의 상태가 바뀔 때 이동 실행*/
        LaunchedEffect(targetLocation) {
            if (moveAnimation) {
                cameraPositionState.animate(
                    update = CameraUpdateFactory.newLatLng(targetLocation),
                    durationMs = 1000 // move가 아닌 animate 사용 시 0.8초 동안 부드럽게 이동
                )
            } else {
                cameraPositionState.move(
                    update = CameraUpdateFactory.newLatLng(targetLocation),
                )
            }
        }

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            uiSettings = uiSettings,
            properties = mapProperties,
            cameraPositionState = cameraPositionState,
            onMapClick = {

            },
            onMapLongClick = {
                onMapLongClick(it)
            }
        ) {
            Marker(
                state = MarkerState(cameraPositionState.position.target),
                title = "Center",
                snippet = "SOMSOM",
                icon = BitmapDescriptorFactory.fromResource(R.mipmap.somsom_icon),
            )

            markers.forEach { position ->
                Marker(
                    state = MarkerState(position = position),
                    title = "NewMarker",
                    snippet = "${position.latitude}, ${position.longitude}"
                )
            }

            if (isDrawLine && pathPoints.isNotEmpty()) {
                Polyline(
                    points = pathPoints.toList(),
                    color = Color.Green,
                    width = 10f
                )
            }
        }
    }
}



@SuppressLint("UnrememberedMutableState")
@Preview(showBackground = true)
@Composable
fun MapScreenPreview() {
    LocationSampleTheme {
        MapScreen()
    }
}