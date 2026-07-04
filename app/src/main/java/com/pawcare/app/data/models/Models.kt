package com.pawcare.app.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Pet(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    val name: String = "",
    val species: String = "",
    val breed: String = "",
    val age: Int = 0,
    val weight: Double = 0.0,
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class FeedingSchedule(
    val id: String = "",
    @SerialName("pet_id") val petId: String = "",
    val time: String = "",
    val portion: String = "",
    val notes: String? = null
)

@Serializable
data class VetAppointment(
    val id: String = "",
    @SerialName("pet_id") val petId: String = "",
    @SerialName("appointment_date") val appointmentDate: String = "",
    val reason: String = "",
    val notes: String? = null
)

@Serializable
data class Vaccination(
    val id: String = "",
    @SerialName("pet_id") val petId: String = "",
    @SerialName("vaccine_name") val vaccineName: String = "",
    @SerialName("date_given") val dateGiven: String = "",
    @SerialName("next_due") val nextDue: String = ""
)

@Serializable
data class HealthNote(
    val id: String = "",
    @SerialName("pet_id") val petId: String = "",
    val note: String = "",
    @SerialName("created_at") val createdAt: String = ""
)
