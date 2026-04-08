package com.example.agrisenceai.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Data classes for parsing OpenStreetMap Overpass API responses.
 * The Overpass API returns nodes/ways with tags that describe points of interest.
 */

@JsonClass(generateAdapter = true)
data class OverpassResponse(
    @Json(name = "elements") val elements: List<OverpassElement> = emptyList()
)

@JsonClass(generateAdapter = true)
data class OverpassElement(
    @Json(name = "type") val type: String = "",
    @Json(name = "id") val id: Long = 0,
    @Json(name = "lat") val lat: Double? = null,
    @Json(name = "lon") val lon: Double? = null,
    @Json(name = "center") val center: OverpassCenter? = null,
    @Json(name = "tags") val tags: OverpassTags? = null
) {
    /** Get effective latitude (from node directly or from way/relation center) */
    fun getLatitude(): Double? = lat ?: center?.lat
    /** Get effective longitude */
    fun getLongitude(): Double? = lon ?: center?.lon
}

@JsonClass(generateAdapter = true)
data class OverpassCenter(
    @Json(name = "lat") val lat: Double = 0.0,
    @Json(name = "lon") val lon: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class OverpassTags(
    @Json(name = "name") val name: String? = null,
    @Json(name = "name:en") val nameEn: String? = null,
    @Json(name = "shop") val shop: String? = null,
    @Json(name = "amenity") val amenity: String? = null,
    @Json(name = "phone") val phone: String? = null,
    @Json(name = "contact:phone") val contactPhone: String? = null,
    @Json(name = "addr:full") val addrFull: String? = null,
    @Json(name = "addr:street") val addrStreet: String? = null,
    @Json(name = "addr:city") val addrCity: String? = null,
    @Json(name = "addr:district") val addrDistrict: String? = null,
    @Json(name = "addr:state") val addrState: String? = null,
    @Json(name = "addr:postcode") val addrPostcode: String? = null,
    @Json(name = "opening_hours") val openingHours: String? = null,
    @Json(name = "website") val website: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "operator") val operator: String? = null
) {
    /** Build a display-friendly address from the available address tags */
    fun getDisplayAddress(): String {
        val fullAddr = addrFull
        if (!fullAddr.isNullOrBlank()) return fullAddr

        val parts = listOfNotNull(addrStreet, addrCity, addrDistrict, addrState, addrPostcode)
            .filter { it.isNotBlank() }
        return if (parts.isNotEmpty()) parts.joinToString(", ") else ""
    }

    /** Get the best available phone number */
    fun getDisplayPhone(): String {
        return phone ?: contactPhone ?: ""
    }

    /** Get the best available name */
    fun getDisplayName(): String {
        return name ?: nameEn ?: operator ?: "Agricultural Shop"
    }
}
