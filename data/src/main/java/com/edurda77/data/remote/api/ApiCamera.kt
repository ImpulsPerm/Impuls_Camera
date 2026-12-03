package com.edurda77.data.remote.api

import com.edurda77.data.remote.dto.login.LoginDto
import com.edurda77.data.remote.dto.monitors.MonitorDto
import com.edurda77.data.remote.dto.video.MonitorVideoDto
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiCamera {

    @FormUrlEncoded
    @POST(" ")
    suspend fun onLogin(
        @Field("mail") email: String,
        @Field("pass") password: String,
        @Field("machineID") machineID: String = "fMUVxYdG1X3hWb7GNkTd",
        @Field("function") dash: String = "dash",
        @Query("json") json: Boolean = true,
    ): LoginDto

    @GET("{token}/monitor/{group}")
    suspend fun getMonitors(
      @Path("token") token:String,
      @Path("group") group:String,
    ): List<MonitorDto>

    @GET("{token}/videos/{group}/{monitor}")
    suspend fun getMonitorVideosByDate(
        @Path("token") token:String,
        @Path("group") group:String,
        @Path("monitor") monitor:String,
        @Query("start") start:String,
        @Query("end") end:String,
    ): MonitorVideoDto
}