package com.example.app_tickets.Model

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Comprueba que los cuerpos de las peticiones se serializan con los nombres
 * de campo que espera el backend de Django (request.data.get(...)).
 */
class ApiRequestBodiesTest {

    private val gson = Gson()

    private fun keysOf(body: Any): Set<String> = gson.toJsonTree(body).asJsonObject.keySet()

    @Test
    fun `gastos de un empleado envian user_id y year`() {
        val json = gson.toJsonTree(EmployeeYearBody(userId = "7", year = 2025)).asJsonObject

        assertEquals(setOf("user_id", "year"), json.keySet())
        assertEquals("7", json["user_id"].asString)
        assertEquals(2025, json["year"].asInt)
    }

    @Test
    fun `invitacion a grupo envia group_uuid y email`() {
        val json = gson.toJsonTree(InviteMemberBody(groupUuid = "uuid-1", email = "a@b.c")).asJsonObject

        assertEquals(setOf("group_uuid", "email"), json.keySet())
        assertEquals("uuid-1", json["group_uuid"].asString)
        assertEquals("a@b.c", json["email"].asString)
    }

    @Test
    fun `login con Google envia access_token e id_token`() {
        assertEquals(setOf("access_token", "id_token"), keysOf(GoogleLoginBody("t", "t")))
    }

    @Test
    fun `login y registro usan los campos esperados por dj-rest-auth`() {
        assertEquals(setOf("username", "password"), keysOf(LoginBody("ana", "x")))
        assertEquals(
            setOf("username", "firstName", "lastName", "email", "password1", "password2"),
            keysOf(RegisterBody("ana", "Ana", "Pérez", "a@b.c", "x", "x"))
        )
    }

    @Test
    fun `actualizacion de perfil usa snake_case`() {
        assertEquals(
            setOf("username", "first_name", "last_name"),
            keysOf(ProfileInfoBody("ana", "Ana", "Pérez"))
        )
    }
}
