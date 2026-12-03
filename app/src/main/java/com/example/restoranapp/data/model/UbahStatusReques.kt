package com.example.restoranapp.data.model

import com.google.gson.annotations.SerializedName

data class UbahStatusRequest(

    @SerializedName("status")
    val status: String
)
