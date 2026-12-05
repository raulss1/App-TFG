package com.example.app_tickets.Model

import android.content.SharedPreferences
import com.example.app_tickets.Client.RetrofitClient
import com.example.app_tickets.Model.ApiService
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.MultipartBody
import retrofit2.Response

class HttpRepository(
    private val api: ApiService,
    private val prefs: SharedPreferences // Equivale a tu localStorage
) {
    private val gson = Gson()
    private var cachedTickets: List<Ticket> = emptyList()

    private val _currentUser = MutableStateFlow<UserData?>(getUserFromStorage())
    val currentUser: StateFlow<UserData?> = _currentUser.asStateFlow()

    private val _notificacionesBuzon = MutableStateFlow(0)
    val notificacionesBuzon: StateFlow<Int> = _notificacionesBuzon.asStateFlow()

    private val _respuestasUsuario = MutableStateFlow<List<Any>>(emptyList())
    val respuestasUsuario: StateFlow<List<Any>> = _respuestasUsuario.asStateFlow()

    suspend fun login(username: String, password: String): Response<LoginResponse> {
        val response = api.login(LoginBody(username, password))
        // Esto es el equivalente a tu .pipe(tap(...))
        if (response.isSuccessful) {
            response.body()?.user?.let { saveUserToStorage(it) }
        }
        return response
    }

    suspend fun register(body: RegisterBody): Response<LoginResponse> {
        val response = api.register(body)
        if (response.isSuccessful) {
            response.body()?.user?.let { saveUserToStorage(it) }
        }
        return response
    }

    suspend fun logout(): Response<Unit> {
        val response = api.logout()
        if (response.isSuccessful) {
            removeUserFromStorage()
        }
        return response
    }

    suspend fun googleLogin(idToken: String): Response<LoginResponse> {
        val response = api.googleLogin(GoogleLoginBody(idToken, idToken))
        if (response.isSuccessful) {
            response.body()?.user?.let { saveUserToStorage(it) }
        }
        return response
    }

    suspend fun verifySession(): Boolean {
        return try {
            val response = api.verifySession()
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateProfileInfo(username: String, firstName: String, lastName: String): Response<Any> {
        val response = api.updateProfileInfo(ProfileInfoBody(username, firstName, lastName))
        if (response.isSuccessful) {
            _currentUser.value?.let { current ->
                val updated = current.copy(username = username, firstName = firstName, lastName = lastName)
                saveUserToStorage(updated)
            }
        }
        return response
    }

    suspend fun getTicketInfo(ticket: MultipartBody.Part): Response<TicketResponse> {
        val response = RetrofitClient.aiApiService.predictTicket(ticket)

        return response
    }

    suspend fun createTicket(ticket: Ticket): Response<Ticket> = api.createTicket(ticket)

    suspend fun getAllUserTickets(): Response<List<Ticket>> {
        val response = api.getAllUserTickets()

        if (response.isSuccessful) {
            cachedTickets = response.body() ?: emptyList()
        }
        return response
    }

    fun getTicketFromCache(uuid: String): Ticket? {
        return cachedTickets.find { it.uuid == uuid }
    }

    suspend fun getUserTicket(ticketUuid: String): Response<Ticket> = api.getUserTicket(ticketUuid)

    suspend fun deleteUserTicket(ticketUuid: String): Response<Unit> = api.deleteUserTicket(ticketUuid)

    suspend fun updateTicketInfo(ticketUuid: String, ticket: Ticket): Response<Any> =
        api.updateTicketInfo(ticketUuid, ticket)

    suspend fun getExpensesPerMonth(year: Int): Response<List<ExpensesPerMonth>> =
        api.getExpensesPerMonth(YearBody(year))

    suspend fun getExpensesPerCompany(year: Int): Response<List<ExpensesPerCompany>> =
        api.getExpensesPerCompany(YearBody(year))

    suspend fun getGroupExpenses(groupUuid: String): Response<List<Any>> =
        api.getGroupExpenses(groupUuid)

    suspend fun getEmployeeExpensesPerMonth(employeeUuid: String, year: Int): Response<List<Any>> =
        api.getEmployeeExpensesPerMonth(EmployeeYearBody(employeeUuid, year))

    suspend fun getEmployeeExpensesPerCompany(employeeUuid: String, year: Int): Response<List<Any>> =
        api.getEmployeeExpensesPerCompany(EmployeeYearBody(employeeUuid, year))

    suspend fun getUserInfo(): Response<UserData> = api.getUserInfo()

    suspend fun verifyEmail(key: String): Response<Unit> = api.verifyEmail(KeyBody(key))

    suspend fun updateProfilePicture(image: MultipartBody.Part): Response<Any> =
        api.updateProfilePicture(image)

    // --- GESTIÓN DE ROLES Y SOLICITUDES (SUPERVISOR) ---

    suspend fun supervisorRequest(): Response<Unit> = api.supervisorRequest()

    suspend fun acceptRequest(id: Int): Response<Unit> = api.acceptRequest(IdBody(id))

    suspend fun rejectRequest(id: Int): Response<Unit> = api.rejectRequest(IdBody(id))

    suspend fun getMyRoleRequests(): Response<List<Any>> = api.getMyRoleRequests()


    suspend fun createGroup(name: String): Response<Any> = api.createGroup(GroupNameBody(name))

    suspend fun inviteMember(email: String, groupUuid: String): Response<Any> =
        api.inviteMember(InviteMemberBody(groupUuid = groupUuid, email = email))

    suspend fun getSupervisorDashboard(): Response<Any> = api.getSupervisorDashboard()

    suspend fun getGroupDetails(groupUuid: String): Response<Any> = api.getGroupDetails(groupUuid)

    suspend fun getUserGroups(): Response<List<Any>> = api.getUserGroups()

    suspend fun getUserInvitations(): Response<List<Any>> = api.getUserInvitations()

    suspend fun countGroupInvitation(): Response<Any> = api.countGroupInvitation()

    suspend fun acceptGroupInvitation(id: Int): Response<Any> = api.acceptGroupInvitation(IdBody(id))

    suspend fun rejectGroupInvitation(id: Int): Response<Any> = api.rejectGroupInvitation(IdBody(id))


    suspend fun actualizarConteoBuzon() {
        try {
            val response = api.countSupervisorRequest()
            if (response.isSuccessful) {
                // Suponiendo que la respuesta tiene un campo "count"
                // Necesitarás castearlo o usar un DataClass específico
                // _notificacionesBuzon.value = response.body()?.count ?: 0
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun actualizarRespuestasUsuario() {
        try {
            val response = api.getMyRoleRequests()
            if (response.isSuccessful) {
                _respuestasUsuario.value = response.body() ?: emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    val currentUserValue: UserData?
        get() = _currentUser.value

    private fun saveUserToStorage(user: UserData) {
        val userJson = gson.toJson(user)
        prefs.edit().putString("user_data", userJson).apply()
        _currentUser.value = user
    }

    private fun getUserFromStorage(): UserData? {
        val data = prefs.getString("user_data", null)
        return if (data != null) {
            try {
                gson.fromJson(data, UserData::class.java)
            } catch (e: Exception) {
                null
            }
        } else null
    }

    private fun removeUserFromStorage() {
        prefs.edit().remove("user_data").apply()
        _currentUser.value = null
    }
}