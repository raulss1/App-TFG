package com.example.app_tickets.Model

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprueba que las respuestas JSON del backend (Django) y del servicio de IA (FastAPI)
 * se deserializan correctamente en los modelos de la app.
 *
 * Se usa un `Gson()` por defecto, igual que `GsonConverterFactory.create()` en RetrofitClient.
 */
class ApiModelsParsingTest {

    private val gson = Gson()

    private inline fun <reified T> parse(json: String): T =
        gson.fromJson(json, object : TypeToken<T>() {}.type)

    // ---------- Servicio de IA: POST /predict/ ----------

    @Test
    fun `respuesta de la IA usa la clave 'company' como nombre de empresa`() {
        val json = """
            {
              "status": "success",
              "data": {
                "company": "Mercadona S.A.",
                "cif": "A46103834",
                "invoice_number": "F-2025-001",
                "date": "14/02/2025",
                "total": "14,95",
                "igic": "0,98",
                "base_amount": "13,97"
              },
              "annotated_image": "iVBORw0KGgo="
            }
        """.trimIndent()

        val response = parse<TicketResponse>(json)

        assertEquals("success", response.status)
        assertEquals("iVBORw0KGgo=", response.annotatedImage)

        val ticket = response.data!!
        assertEquals("Mercadona S.A.", ticket.companyName)
        assertEquals("A46103834", ticket.cif)
        assertEquals("F-2025-001", ticket.invoiceNumber)
        assertEquals("14/02/2025", ticket.date)
        assertEquals("14,95", ticket.total)
        assertEquals("0,98", ticket.igic)
        assertEquals("13,97", ticket.baseAmount)
        assertNull("La IA no devuelve uuid: el ticket aún no está guardado", ticket.uuid)
        assertNull(ticket.image)
    }

    @Test
    fun `campos que la IA no detecta llegan como null`() {
        val json = """
            {"status": "success", "data": {"company": null, "total": "3.50"}, "annotated_image": null}
        """.trimIndent()

        val response = parse<TicketResponse>(json)

        assertNull(response.annotatedImage)
        assertNull(response.data!!.companyName)
        assertNull(response.data!!.cif)
        assertNull(response.data!!.date)
        assertEquals("3.50", response.data!!.total)
    }

    @Test
    fun `la imagen anotada se combina con los datos extraidos como en UploadTicketViewModel`() {
        val response = parse<TicketResponse>(
            """{"data": {"company": "Spar"}, "annotated_image": "BASE64DATA"}"""
        )

        val ticket = response.data?.copy(image = response.annotatedImage)

        assertEquals("Spar", ticket!!.companyName)
        assertEquals("BASE64DATA", ticket.image)
    }

    // ---------- Backend: tickets ----------

    @Test
    fun `lista de tickets del backend con importes decimales como string`() {
        // DRF serializa los DecimalField como string por defecto
        val json = """
            [
              {
                "uuid": "7f1c2a8e-0000-4000-8000-000000000001",
                "id": 1,
                "image": "https://res.cloudinary.com/demo/image/upload/ticket1.jpg",
                "company_name": "Mercadona S.A.",
                "total": "14.95",
                "date": "2025-02-14",
                "igic": "0.98",
                "base_amount": "13.97",
                "cif": "A46103834",
                "invoice_number": "F-2025-001"
              },
              {
                "uuid": "7f1c2a8e-0000-4000-8000-000000000002",
                "id": 2,
                "image": null,
                "company_name": null,
                "total": null,
                "date": null,
                "igic": null,
                "base_amount": null,
                "cif": null,
                "invoice_number": null
              }
            ]
        """.trimIndent()

        val tickets = parse<List<Ticket>>(json)

        assertEquals(2, tickets.size)
        with(tickets[0]) {
            assertEquals("7f1c2a8e-0000-4000-8000-000000000001", uuid)
            assertEquals("Mercadona S.A.", companyName)
            assertEquals("14.95", total)
            assertEquals("2025-02-14", date)
            assertEquals("13.97", baseAmount)
            assertEquals("https://res.cloudinary.com/demo/image/upload/ticket1.jpg", image)
        }
        with(tickets[1]) {
            assertNull(companyName)
            assertNull(total)
            assertNull(image)
        }
    }

    @Test
    fun `un ticket serializado usa los nombres de campo del backend`() {
        val ticket = Ticket(
            uuid = "abc",
            companyName = "Spar",
            total = "10.00",
            date = "2025-01-01",
            invoiceNumber = "F-1",
            cif = "B35000000",
            igic = "0.65",
            baseAmount = "9.35",
        )

        val json = gson.toJsonTree(ticket).asJsonObject

        assertEquals("Spar", json["company_name"].asString)
        assertEquals("F-1", json["invoice_number"].asString)
        assertEquals("9.35", json["base_amount"].asString)
        assertFalse(json.has("companyName"))
        assertFalse(json.has("baseAmount"))
    }

    // ---------- Backend: autenticación ----------

    @Test
    fun `respuesta de login con usuario y perfil anidado`() {
        // Con JWT en cookies HttpOnly el backend no devuelve los tokens en el cuerpo
        val json = """
            {
              "user": {
                "id": 7,
                "email": "ana@example.com",
                "username": "ana",
                "is_superuser": false,
                "first_name": "Ana",
                "last_name": "Pérez",
                "profile": {"role": "SUPERVISOR", "image": null}
              }
            }
        """.trimIndent()

        val login = parse<LoginResponse>(json)

        assertNull(login.accessToken)
        assertNull(login.refreshToken)
        with(login.user) {
            assertEquals(7, id.toInt())
            assertEquals("ana@example.com", email)
            assertEquals("ana", username)
            assertFalse(isSuperuser)
            assertEquals("Ana", firstName)
            assertEquals("Pérez", lastName)
            assertEquals("SUPERVISOR", profile.role)
            assertNull(profile.image)
        }
    }

    @Test
    fun `el usuario se guarda y se recupera de SharedPreferences sin perder datos`() {
        // HttpRepository guarda el usuario como JSON con este mismo Gson
        val original = parse<LoginResponse>(
            """{"user": {"id": 1, "email": "a@b.c", "username": "a", "is_superuser": true,
               "first_name": "A", "last_name": "B", "profile": {"role": "USER", "image": "https://x/y.png"}}}"""
        ).user

        val restored = gson.fromJson(gson.toJson(original), UserData::class.java)

        assertEquals(original.username, restored.username)
        assertTrue(restored.isSuperuser)
        assertEquals("https://x/y.png", restored.profile.image)
    }

    // ---------- Backend: estadísticas ----------

    @Test
    fun `gastos por mes y por empresa`() {
        val perMonth = parse<List<ExpensesPerMonth>>(
            """[{"month": "2025-01-01", "total_spent": 120.5}, {"month": "2025-02-01", "total_spent": 80}]"""
        )
        val perCompany = parse<List<ExpensesPerCompany>>(
            """[{"company_name": "Mercadona S.A.", "total_spent": 200.45}]"""
        )

        assertEquals(listOf("2025-01-01", "2025-02-01"), perMonth.map { it.month })
        assertEquals(120.5, perMonth[0].totalSpent, 0.001)
        assertEquals(80.0, perMonth[1].totalSpent, 0.001)
        assertEquals("Mercadona S.A.", perCompany.single().company_name)
        assertEquals(200.45, perCompany.single().totalSpent, 0.001)
    }
}
