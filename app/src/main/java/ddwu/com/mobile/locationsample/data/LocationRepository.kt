package ddwu.com.mobile.locationsample.data

import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.Flow

class LocationRepository(val locationDataSource: LocationDataSource) {

    // 현재 위치 수신 후 전달
    fun getCurrentLocation() : Flow<LatLng> = locationDataSource.observeLocation()

    // 새로운 (마커)위치 기록 후 결과 List 전달
    suspend fun saveNewLocation(location: LatLng) : List<LatLng> {
        return locationDataSource.saveLocation(location)
    }

    // 위도/경도에 해당하는 실주소 반환 - Address 객체에서 String 반환으로 수정
    suspend fun getRealAddress(location: LatLng) : String {
        val address = locationDataSource.getReverseGeocode(location)
        return address?.getAddressLine(0) ?: "Unknown"
    }

}