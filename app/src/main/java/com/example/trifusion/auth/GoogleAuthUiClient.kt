package com.example.trifusion.auth

import android.content.Context
import android.content.Intent

import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

import com.example.trifusion.R


class GoogleAuthUiClient(
    context: Context
) {
    private val auth = FirebaseAuth.getInstance()

    private val googleSignInClient: GoogleSignInClient =
        GoogleSignIn.getClient(
            context,
            GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(context.getString(R.string.default_web_client_id))
                .requestEmail()
                .build()
        )

    fun signInIntent(): Intent = googleSignInClient.signInIntent

    fun signOut() {
        auth.signOut()
        googleSignInClient.signOut()
    }

    fun firebaseAuthWithGoogle(
        account: GoogleSignInAccount,
        onResult: (Boolean, String?) -> Unit
    ) {
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)

        auth.signInWithCredential(credential)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    onResult(true, auth.currentUser?.email)
                } else {
                    onResult(false, null)
                }
            }

    }
}