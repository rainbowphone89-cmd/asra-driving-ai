package com.rainbowphone89.asra.live

import android.app.Activity
import com.rainbowphone89.asra.BuildConfig
import com.rainbowphone89.asra.location.CanonicalLocation
import com.rainbowphone89.asra.location.DeviceLocationController
import com.rainbowphone89.asra.search.KakaoLocalSearchClient
import com.rainbowphone89.asra.search.KakaoDrivingEtaClient
import com.rainbowphone89.asra.search.PlaceCandidate
import org.json.JSONArray
import org.json.JSONObject
import java.util.function.Consumer

/** Reuses existing provider/location adapters; no KNSDK API or navigation authority. */
object ConversationTools {
    @JvmStatic fun locate(host: Activity, success: Consumer<CanonicalLocation>, failure: Consumer<String>): DeviceLocationController {
        val controller = DeviceLocationController(host, { success.accept(it) }, { failure.accept(it) })
        controller.requestCurrentLocation()
        return controller
    }
    @JvmStatic fun location(fix: CanonicalLocation): JSONObject = JSONObject()
        .put("longitude",fix.x).put("latitude",fix.y)
        .put("accuracy_m",fix.horizontalAccuracyMeters ?: 3000.0).put("captured_at_ms",fix.resolvedAtEpochMillis)
    @JvmStatic fun administrativeContext(location: JSONObject): JSONObject {
        val result = JSONObject(location.toString())
        runCatching { KakaoLocalSearchClient.resolveAdministrativeArea(location.getDouble("longitude"),location.getDouble("latitude"),BuildConfig.KAKAO_REST_API_KEY) }
            .getOrNull()?.let { result.put("administrative_area",it.label).put("area_provider","KAKAO_LOCAL") }
        return result
    }
    @JvmStatic fun search(query: String, location: JSONObject): List<PlaceCandidate> {
        require(query.isNotBlank() && query.length <= 100)
        return KakaoLocalSearchClient.search(query,location.getDouble("longitude"),location.getDouble("latitude"),BuildConfig.KAKAO_REST_API_KEY).take(5)
    }
    @JvmStatic fun candidate(place: PlaceCandidate): JSONObject = JSONObject()
        .put("provider","KAKAO_LOCAL").put("id",place.id).put("name",place.name)
        .put("longitude",place.longitude).put("latitude",place.latitude).put("address",place.address)
        .put("road_address",place.roadAddress).put("category",place.categoryName)
    @JvmStatic fun eta(location: JSONObject, candidates: List<PlaceCandidate>): JSONArray {
        require(candidates.isNotEmpty() && candidates.size <= 15)
        val result = JSONArray()
        KakaoDrivingEtaClient.rankByDrivingEta(location.getDouble("longitude"),location.getDouble("latitude"),candidates,BuildConfig.KAKAO_REST_API_KEY)
            .forEach { result.put(JSONObject().put("candidate_id",it.candidate.id).put("duration_seconds",it.durationSeconds).put("distance_m",it.routeDistanceMeters)) }
        return result
    }
    @JvmStatic fun searchDrive(query: String, location: JSONObject): List<PlaceCandidate> =
        KakaoLocalSearchClient.searchNearbyKeyword(query,location.getDouble("longitude"),location.getDouble("latitude"),20_000,BuildConfig.KAKAO_REST_API_KEY).take(5)
}
