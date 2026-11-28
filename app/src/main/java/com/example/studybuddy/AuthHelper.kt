package com.example.studybuddy

import android.content.Context
import android.content.Intent
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.firebase.auth.FirebaseAuth

object AuthHelper {

    private const val PREFS = "studybuddy_auth"
    private const val GUEST = "guest_mode"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isGuest(context: Context): Boolean {
        return prefs(context).getBoolean(GUEST, false)
    }

    fun hasSession(context: Context): Boolean {
        return FirebaseAuth.getInstance().currentUser != null ||
                isGuest(context)
    }

    fun continueAsGuest(context: Context) {
        FirebaseAuth.getInstance().signOut()
        prefs(context).edit()
            .putBoolean(GUEST, true)
            .apply()
    }

    fun signedIn(context: Context) {
        prefs(context).edit()
            .putBoolean(GUEST, false)
            .apply()
    }

    fun accountName(context: Context): String {
        val user = FirebaseAuth.getInstance().currentUser

        return when {
            isGuest(context) -> "Guest"
            !user?.displayName.isNullOrBlank() ->
                user?.displayName.orEmpty()
            user?.email != null -> user.email.orEmpty()
            user?.phoneNumber != null -> user.phoneNumber.orEmpty()
            else -> "Student"
        }
    }

    fun accountDetails(context: Context): String {
        val user = FirebaseAuth.getInstance().currentUser

        return when {
            isGuest(context) -> "Guest account - Offline mode"
            user?.email != null -> user.email.orEmpty()
            user?.phoneNumber != null -> user.phoneNumber.orEmpty()
            else -> "StudyBuddy account"
        }
    }

    fun openHome(context: Context) {
        val intent = Intent(context, MainActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        context.startActivity(intent)
    }

    suspend fun logout(context: Context) {
        FirebaseAuth.getInstance().signOut()

        prefs(context).edit()
            .remove(GUEST)
            .apply()

        try {
            CredentialManager.create(context)
                .clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            // Local account is already signed out.
        }

        val intent = Intent(context, LoginActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        context.startActivity(intent)
    }
}