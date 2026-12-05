package com.example.app_tickets.Model
import com.google.gson.annotations.SerializedName

data class TicketResponse(
    @SerializedName("status")
    val status: String?,

    @SerializedName("data")
    val data: Ticket?,

    @SerializedName("annotated_image")
    val annotatedImage: String?
)

data class Ticket(
    @SerializedName("uuid")
    val uuid: String?,

    @SerializedName(value = "company_name", alternate = ["company"])
    val companyName: String?,

    @SerializedName("total")
    val total: String?,

    @SerializedName("date")
    val date: String?,

    @SerializedName("invoice_number")
    val invoiceNumber: String?,

    @SerializedName("cif")
    val cif: String?,

    @SerializedName("igic")
    val igic: String?,

    @SerializedName("base_amount")
    val baseAmount: String?,

    val image: String? = null
)

data class ExpensesPerMonth(
    @SerializedName("month")
    val month: String,

    @SerializedName("total_spent")
    val totalSpent: Double
)

data class ExpensesPerCompany(
    @SerializedName("company_name")
    val company_name: String,

    @SerializedName("total_spent")
    val totalSpent: Double
)

data class UserData(
    @SerializedName("id")
    val id: Number,

    @SerializedName("email")
    val email: String,

    @SerializedName("username")
    val username: String,

    // Le decimos a Gson: "Busca 'is_superuser' en el JSON y guárdalo aquí"
    @SerializedName("is_superuser")
    val isSuperuser: Boolean,

    @SerializedName("first_name")
    val firstName: String,

    @SerializedName("last_name")
    val lastName: String,

    // Vinculamos la clase anidada que creamos abajo
    @SerializedName("profile")
    val profile: UserProfile
)

data class UserProfile(
    @SerializedName("role")
    val role: String,

    @SerializedName("image")
    val image: String?
)

data class LoginResponse(

    @SerializedName("accessToken")
    val accessToken: String?,

    @SerializedName("refreshToken")
    val refreshToken: String?,

    @SerializedName("user")
    val user: UserData,
)

data class LoginBody(val username: String, val password: String)
data class RegisterBody(val username: String, val firstName: String, val lastName: String, val email: String, val password1: String, val password2: String)
data class YearBody(val year: Int)
data class EmployeeYearBody(@SerializedName("user_id") val userId: String, val year: Int)
data class ProfileInfoBody(val username: String, val first_name: String, val last_name: String)
data class IdBody(val id: Int)
data class GroupNameBody(val name: String)
data class InviteMemberBody(@SerializedName("group_uuid") val groupUuid: String, val email: String)
data class GoogleLoginBody(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("id_token") val idToken: String
)
data class KeyBody(val key: String)