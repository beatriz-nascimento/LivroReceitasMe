package com.dhiego.livroreceitas.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import com.dhiego.livroreceitas.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

/**
 * Wraps everything about "who is signed in".
 * Uses Credential Manager (the modern Android way) to get a Google account,
 * then hands the resulting token to Firebase Authentication.
 */
class AuthRepository(private val appContext: Context) {

    private val auth = FirebaseAuth.getInstance()
    private val credentialManager = CredentialManager.create(appContext)

    /** The signed-in user, or null if nobody is signed in. */
    val currentUser: FirebaseUser? get() = auth.currentUser

    /**
     * Signs the user in with Google and into Firebase.
     * Needs an Activity context (the screen), so we pass it in from the UI.
     */
    suspend fun signInWithGoogle(activityContext: Context): Result<FirebaseUser> {
        return try {
            val idToken = fetchGoogleIdToken(activityContext)
            val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = auth.signInWithCredential(firebaseCredential).await()
            val user = authResult.user
            if (user != null) Result.success(user)
            else Result.failure(IllegalStateException("Login falhou: usuário nulo"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Gets a Google ID token. First tries the seamless picker of existing accounts;
     * if that finds nothing usable (common on real phones), falls back to the explicit
     * "Sign in with Google" flow, which always shows the full sign-in UI.
     */
    private suspend fun fetchGoogleIdToken(activityContext: Context): String {
        val webClientId = appContext.getString(R.string.default_web_client_id)

        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val response = credentialManager.getCredential(activityContext, request)
            GoogleIdTokenCredential.createFrom(response.credential.data).idToken
        } catch (e: NoCredentialException) {
            // Fallback: explicit "Sign in with Google" button flow.
            val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val response = credentialManager.getCredential(activityContext, request)
            GoogleIdTokenCredential.createFrom(response.credential.data).idToken
        }
    }

    fun signOut() = auth.signOut()
}
