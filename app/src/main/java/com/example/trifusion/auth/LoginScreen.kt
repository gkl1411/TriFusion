package com.example.trifusion.auth

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*



@Composable
fun LoginScreen() {

    val context = LocalContext.current
    val googleAuth = remember { GoogleAuthUiClient(context) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)

            googleAuth.firebaseAuthWithGoogle(account) { success, email ->
                if (success && email != null) {
                    if (email.endsWith("@bvrithyderabad.edu.in")) {
                        // allowed
                    } else {
                        googleAuth.signOut()
                        Toast.makeText(
                            context,
                            "Use your college email only",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Login failed", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = { launcher.launch(googleAuth.signInIntent()) },
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Sign in with College Google Account")
        }
    }
}
