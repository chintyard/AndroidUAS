package com.example.uasplanner.data.repository

import android.content.Context
import android.content.Intent
import android.content.IntentSender
import com.example.uasplanner.data.model.SignInResult
import com.example.uasplanner.data.model.UserData
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.google.android.gms.auth.api.identity.SignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.concurrent.CancellationException

class GoogleAuthUiClient(
    private val context: Context,
    private val oneTapClient: SignInClient
) {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun signIn(): IntentSender? {
        val result = try {
            oneTapClient.beginSignIn(
                buildSignInRequest()
            ).await()
        } catch (e: Exception) {
            e.printStackTrace()
            if (e is CancellationException) throw e
            null
        }
        return result?.pendingIntent?.intentSender
    }

    suspend fun signInWithIntent(intent: Intent): SignInResult {
        val credential = oneTapClient.getSignInCredentialFromIntent(intent)
        val googleIdToken = credential.googleIdToken
        val googleCredentials = GoogleAuthProvider.getCredential(googleIdToken, null)

        return try {
            val user = auth.signInWithCredential(googleCredentials).await().user

            if (user != null) {
                saveUserToFirestore(
                    userId = user.uid,
                    displayName = user.displayName,
                    email = user.email,
                    photoUrl = user.photoUrl?.toString()
                )

                SignInResult(
                    data = UserData(
                        userId = user.uid,
                        username = user.displayName,
                        profilePictureUrl = user.photoUrl?.toString()
                    ),
                    errorMessage = null
                )
            } else {
                SignInResult(
                    data = null,
                    errorMessage = "Sign in failed"
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            if (e is CancellationException) throw e
            SignInResult(
                data = null,
                errorMessage = e.message
            )
        }
    }

    private suspend fun saveUserToFirestore(
        userId: String,
        displayName: String?,
        email: String?,
        photoUrl: String?
    ) {
        try {
            val userDoc = firestore.collection("users").document(userId)
            val snapshot = userDoc.get().await()

            if (!snapshot.exists()) {
                val userData = hashMapOf(
                    "userId" to userId,
                    "displayName" to (displayName ?: ""),
                    "email" to (email ?: ""),
                    "photoUrl" to (photoUrl ?: ""),
                    "createdAt" to System.currentTimeMillis()
                )

                userDoc.set(userData).await()
            } else {
                val updates = hashMapOf(
                    "displayName" to (displayName ?: ""),
                    "email" to (email ?: ""),
                    "photoUrl" to (photoUrl ?: ""),
                    "lastLogin" to System.currentTimeMillis()
                )

                userDoc.update(updates as Map<String, Any>).await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun signOut() {
        try {
            oneTapClient.signOut().await()
            auth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
            if (e is CancellationException) throw e
        }
    }

    fun getSignedInUser(): UserData? = auth.currentUser?.run {
        UserData(
            userId = uid,
            username = displayName,
            profilePictureUrl = photoUrl?.toString()
        )
    }

    @Suppress("DEPRECATION")
    private fun buildSignInRequest(): BeginSignInRequest {
        return BeginSignInRequest.Builder()
            .setGoogleIdTokenRequestOptions(
                BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                    .setSupported(true)
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(
                        context.getString(
                            context.resources.getIdentifier(
                                "default_web_client_id",
                                "string",
                                context.packageName
                            )
                        )
                    )
                    .build()
            )
            .setAutoSelectEnabled(true)
            .build()
    }
}