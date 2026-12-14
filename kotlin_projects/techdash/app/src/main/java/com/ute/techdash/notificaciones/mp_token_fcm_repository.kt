// mp página 20 — Un topic de FCM por cada equipo de la LigaPro
package com.ute.techdash.notificaciones

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class MpTokenFcmRepository {

    // "Barcelona SC" -> "barcelona_sc" (los topics solo aceptan [a-zA-Z0-9-_.~%])
    fun topicDe(equipo: String) = equipo.lowercase().replace(" ", "_")

    suspend fun token(): String? = try {
        FirebaseMessaging.getInstance().token.await()
    } catch (e: Exception) { null }

    suspend fun seguirEquipo(equipo: String): Boolean = try {
        FirebaseMessaging.getInstance().subscribeToTopic(topicDe(equipo)).await(); true
    } catch (e: Exception) { false }

    suspend fun dejarDeSeguir(equipo: String): Boolean = try {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(topicDe(equipo)).await(); true
    } catch (e: Exception) { false }
}
