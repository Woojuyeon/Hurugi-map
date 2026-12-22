package ddwu.com.mobile.locationsample

import android.app.Application
import ddwu.com.mobile.locationsample.data.LocationDataSource
import ddwu.com.mobile.locationsample.data.LocationRepository

class LocationApplication : Application() {
    val locationDataSource by lazy {
        LocationDataSource(this)
    }

    val locationRepository by lazy {
        LocationRepository(locationDataSource)
    }
}