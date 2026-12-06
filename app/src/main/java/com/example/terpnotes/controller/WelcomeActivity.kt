package com.example.terpnotes.controller

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.example.terpnotes.MainActivity
import com.example.terpnotes.R
import com.example.terpnotes.model.UserSession
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

class WelcomeActivity : AppCompatActivity() {
    private lateinit var googleButton : Button
    private lateinit var credentialManager : CredentialManager

    override fun onCreate(savedInstanceState : Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)
        googleButton = findViewById(R.id.googleButton)
        credentialManager = CredentialManager.create(this)
        googleButton.setOnClickListener {
            signInWithGoogle()
        }
    }

    fun signInWithGoogle() {
        var clientId : String = getString(R.string.google_web_client_id)
        var googleOption : GetSignInWithGoogleOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        var request : GetCredentialRequest = GetCredentialRequest.Builder().addCredentialOption(googleOption).build()

        googleButton.isEnabled = false

        lifecycleScope.launch {
            try {
                var result : GetCredentialResponse =
                    credentialManager.getCredential(context = this@WelcomeActivity, request = request)

                handleGoogleResult(result)
            } catch(e : GetCredentialException) {
                Toast.makeText(this@WelcomeActivity, "Google Sign-In canceled or failed", Toast.LENGTH_SHORT).show()
            } catch(e : Exception) {
                Toast.makeText(this@WelcomeActivity, "Unable to complete Google Sign-In", Toast.LENGTH_SHORT).show()
            } finally {
                googleButton.isEnabled = true
            }
        }
    }

    fun handleGoogleResult(result : GetCredentialResponse) {

        var credential = result.credential

        if(credential is CustomCredential) {
            if(credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {

                var googleUser : GoogleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

                var email : String = googleUser.id

                if(email.isEmpty()) {
                    Toast.makeText(this, "No Google email found", Toast.LENGTH_SHORT).show()
                    return
                }

                var session : UserSession = UserSession(this)
                session.saveEmail(email)
                openHome()
                return
            }
        }
        Toast.makeText(this, "Invalid Google credentials", Toast.LENGTH_SHORT).show()
    }

    fun openHome() {
        var intent : Intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
