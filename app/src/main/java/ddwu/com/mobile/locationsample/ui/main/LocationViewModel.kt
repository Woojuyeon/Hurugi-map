package ddwu.com.mobile.locationsample.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import ddwu.com.mobile.locationsample.data.LocationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LocationRecord(      // 추후 구현할 수 있는 DB 데이터 전달용
    val location: LatLng,
    val title: String,
    val memo: String,
)

class LocationViewModel(val repository: LocationRepository) : ViewModel() {

    private val _targetLocation = MutableStateFlow(LatLng(37.606358, 127.041822))
    val targetLocation: StateFlow<LatLng> = _targetLocation.asStateFlow()

    private val _isDrawLine = MutableStateFlow(false)
    val isDrawLine: StateFlow<Boolean> = _isDrawLine.asStateFlow()

    private val _markers = MutableStateFlow<List<LatLng>>(emptyList())
    val markers: StateFlow<List<LatLng>> = _markers.asStateFlow()

    private val _pathPoints = MutableStateFlow<List<LatLng>>(emptyList())
    val pathPoints: StateFlow<List<LatLng>> = _pathPoints.asStateFlow()

//    private val _selectedLocation = MutableStateFlow<LatLng?>(null)
//    val selectedLocation: StateFlow<LatLng?> = _selectedLocation.asStateFlow()

    private var _address by mutableStateOf<String>("")
    val address : String
        get() = _address

    fun setTargetLocation(location: LatLng) {
        _targetLocation.value = location
    }

    fun setIsDrawLine(isDraw: Boolean) {
        _isDrawLine.value = isDraw
    }

    fun addPathPoint(location: LatLng) {
        _pathPoints.update { current -> current + location }
    }

    fun clearPathPoints() {
        _pathPoints.value = emptyList()
    }

//    fun setSelectedLocation(location: LatLng?) {
//        _selectedLocation.value = location
//    }

    // 전달 받은 매개변수 값 등을 사용하여 marker 만 추가하는 것이 아닌 위치를 DB 저장하도록 확장
    fun saveRecord(location: LatLng?, title: String, memo: String) {
        // _markers.update { current -> current + location!! }    // ViewModel 에서 직접 수행할 경우 가정
        viewModelScope.launch {
            _markers.value = repository.saveNewLocation(location!!)
        }
    }

    // 위도/경도로부터 실주소 확인 요청
    fun getLocationAddress (location: LatLng) {
        viewModelScope.launch {
            _address = repository.getRealAddress(location)
        }
    }

    private var locationJob : Job? = null

    // 위치정보 수신 요청
    fun startLocationUpdates() {
        val job = viewModelScope.launch {
            repository.getCurrentLocation().collect { location ->
                _targetLocation.value = location
            }
        }
        locationJob = job
        locationJob?.start()
    }

    // 위치정보 수신 작업 중단
    fun stopLocationUpdates() {
        val job = locationJob
        locationJob = null
        job?.cancel()
    }

}
