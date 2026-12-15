package com.demoedu.campuscompass

import android.app.Application
import com.demoedu.campuscompass.data.buildCampusDatabase
import com.demoedu.campuscompass.data.createLoginSessionStore
import com.demoedu.campuscompass.data.getCampusDatabaseBuilder

/** Keeps the local database and login store alive across activity recreation. */
class CampusCompassApplication : Application() {

    val database by lazy { buildCampusDatabase(getCampusDatabaseBuilder(this)) }

    /*
     * DataStore allows only one active instance for a file in this process. Keeping it on the
     * application prevents a second activity from opening the same login file and crashing.
     * https://developer.android.com/topic/libraries/architecture/datastore
     */
    val loginSessionStore by lazy {
        createLoginSessionStore(filesDir.resolve("campus_compass.preferences_pb").absolutePath)
    }
}
