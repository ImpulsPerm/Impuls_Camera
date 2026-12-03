package com.edurda77.data.remote.dto.video

import com.google.gson.annotations.SerializedName


data class VideoDto(
    @SerializedName("actionUrl")
    val actionUrl: String,
    @SerializedName("archive")
    val archive: Int,
    @SerializedName("end")
    val end: String,
    @SerializedName("ext")
    val ext: String,
    @SerializedName("filename")
    val filename: String,
    @SerializedName("href")
    val href: String,
    @SerializedName("ke")
    val ke: String,
    @SerializedName("links")
    val linksDto: LinksDto,
    @SerializedName("mid")
    val mid: String,
    @SerializedName("objects")
    val objects: String,
    @SerializedName("size")
    val size: Int,
    @SerializedName("status")
    val status: Int,
    @SerializedName("time")
    val time: String
)