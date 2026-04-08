package com.example.agrisenceai.data.network

import com.example.agrisenceai.data.model.OverpassResponse
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

/**
 * Retrofit service for the OpenStreetMap Overpass API.
 * Base URL: https://overpass-api.de/api/
 *
 * The Overpass API is 100% free, requires no API key, and returns
 * Points of Interest (POIs) from the OpenStreetMap database.
 *
 * Fair-use policy: max ~1 request per second.
 */
interface OverpassApiService {

    /**
     * Execute an Overpass QL query.
     * The query is sent as a POST form field named "data".
     *
     * Example query to find agricultural shops within 15km of a point:
     * ```
     * [out:json][timeout:25];
     * (
     *   node["shop"="agrarian"](around:15000,28.6139,77.2090);
     *   node["shop"="farm"](around:15000,28.6139,77.2090);
     *   ...
     * );
     * out center;
     * ```
     */
    @FormUrlEncoded
    @POST("interpreter")
    suspend fun query(@Field("data") data: String): OverpassResponse
}
