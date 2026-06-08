package com.example.app_tickets.Model

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {
    @GET("csrf/")
    suspend fun getCsrf(): Response<Any>

    @POST("tickets/")
    suspend fun createTicket(@Body ticket: Ticket): Response<Ticket>

    @POST("registration/")
    suspend fun register(@Body body: RegisterBody): Response<LoginResponse>

    @POST("authentication/login/")
    suspend fun login(@Body body: LoginBody): Response<LoginResponse>

    // Para enviar archivos (FormData en Angular) se usa @Multipart y MultipartBody.Part
    @Multipart
    @POST("tickets/")
    suspend fun getTicketInfo(
        @Part image: MultipartBody.Part,
    ): Response<TicketResponse>

    @GET("my-tickets/")
    suspend fun getAllUserTickets(): Response<List<Ticket>>

    @GET("my-tickets/ticketdetail/{ticket_uuid}/")
    suspend fun getUserTicket(@Path("ticket_uuid") ticketUuid: String): Response<Ticket>

    @DELETE("delete/{ticket_uuid}/")
    suspend fun deleteUserTicket(@Path("ticket_uuid") ticketUuid: String): Response<Unit>

    @GET("authentication/userdetails/")
    suspend fun getUserInfo(): Response<UserData>

    @POST("authentication/token/refresh/")
    suspend fun refreshToken(): Response<Unit>

    @POST("authentication/logout/")
    suspend fun logout(): Response<Unit>

    @POST("registration/verify-email/")
    suspend fun verifyEmail(@Body body: KeyBody): Response<Unit>

    @POST("getExpensesMonth/")
    suspend fun getExpensesPerMonth(@Body body: YearBody): Response<List<ExpensesPerMonth>>

    @POST("getExpensesCompany/")
    suspend fun getExpensesPerCompany(@Body body: YearBody): Response<List<ExpensesPerCompany>>

    @GET("getExpensesPerEmployee/{group_uuid}/")
    suspend fun getGroupExpenses(@Path("group_uuid") groupUuid: String): Response<List<Any>>

    @POST("getExpensesEmployeePerMonth/")
    suspend fun getEmployeeExpensesPerMonth(@Body body: EmployeeYearBody): Response<List<Any>>

    @POST("getExpensesEmployeePerCompany/")
    suspend fun getEmployeeExpensesPerCompany(@Body body: EmployeeYearBody): Response<List<Any>>

    @GET("authentication/user/")
    suspend fun verifySession(): Response<Unit>

    @PATCH("updateTicket/{ticket_uuid}/")
    suspend fun updateTicketInfo(@Path("ticket_uuid") ticketUuid: String, @Body ticket: Ticket): Response<Any>

    @Multipart
    @PATCH("profile/updateImage/")
    suspend fun updateProfilePicture(@Part image: MultipartBody.Part): Response<Any>

    @PATCH("profile/updateInfo/")
    suspend fun updateProfileInfo(@Body body: ProfileInfoBody): Response<Any>

    @POST("roleRequest/")
    suspend fun supervisorRequest(): Response<Unit>

    @GET("countRoleRequests/")
    suspend fun countSupervisorRequest(): Response<Any>

    @GET("getMyRoleRequests/")
    suspend fun getMyRoleRequests(): Response<List<Any>>

    @PATCH("acceptRoleRequest/")
    suspend fun acceptRequest(@Body body: IdBody): Response<Unit>

    @PATCH("rejectRoleRequest/")
    suspend fun rejectRequest(@Body body: IdBody): Response<Unit>

    @POST("createGroup/")
    suspend fun createGroup(@Body body: GroupNameBody): Response<Any>

    @POST("inviteMember/")
    suspend fun inviteMember(@Body body: InviteMemberBody): Response<Any>

    @GET("getSupervisorDashboard/")
    suspend fun getSupervisorDashboard(): Response<Any>

    @GET("getGroupDetails/{group_uuid}/")
    suspend fun getGroupDetails(@Path("group_uuid") groupUuid: String): Response<Any>

    @PATCH("accepGroupInvitation/")
    suspend fun acceptGroupInvitation(@Body body: IdBody): Response<Any>

    @PATCH("rejectGroupInvitation/")
    suspend fun rejectGroupInvitation(@Body body: IdBody): Response<Any>

    @GET("countInvitations/")
    suspend fun countGroupInvitation(): Response<Any>

    @GET("getUserInvitation/")
    suspend fun getUserInvitations(): Response<List<Any>>

    @GET("getUserGroups/")
    suspend fun getUserGroups(): Response<List<Any>>

    @POST("google/login/")
    suspend fun googleLogin(@Body body: GoogleLoginBody): Response<LoginResponse>
}