package com.example.studybuddy

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class LoginActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var btnGoogle: Button
    private lateinit var btnFacebook: Button
    private lateinit var btnPhone: Button
    private lateinit var btnGuest: Button
    private lateinit var progress: ProgressBar
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        if (AuthHelper.hasSession(this)) {
            AuthHelper.openHome(this)
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.loginRoot)
        ) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        btnGoogle = findViewById(R.id.btnGoogle)
        btnFacebook = findViewById(R.id.btnFacebook)
        btnPhone = findViewById(R.id.btnPhone)
        btnGuest = findViewById(R.id.btnGuest)
        progress = findViewById(R.id.loginProgress)
        status = findViewById(R.id.loginStatus)

        btnGoogle.setOnClickListener {
            loginWithGoogle()
        }

        btnFacebook.setOnClickListener {
            status.text = "Facebook login is not configured yet."
        }

        btnPhone.setOnClickListener {
            startActivity(
                Intent(this, PhoneLoginActivity::class.java)
            )
        }

        btnGuest.setOnClickListener {
            AuthHelper.continueAsGuest(this)
            AuthHelper.openHome(this)
            finish()
        }
    }

    private fun loginWithGoogle() {

        setLoading(true)
        status.text = "Connecting to Google..."

        lifecycleScope.launch {
            try {

                val googleOption =
                    GetSignInWithGoogleOption.Builder(
                        getString(R.string.default_web_client_id)
                    ).build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleOption)
                    .build()

                val manager =
                    CredentialManager.create(this@LoginActivity)

                val result = manager.getCredential(
                    context = this@LoginActivity,
                    request = request
                )

                val credential = result.credential

                if (credential is CustomCredential &&
                    credential.type ==
                    GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {

                    val googleCredential =
                        GoogleIdTokenCredential.createFrom(
                            credential.data
                        )

                    val firebaseCredential =
                        GoogleAuthProvider.getCredential(
                            googleCredential.idToken,
                            null
                        )

                    auth.signInWithCredential(firebaseCredential)
                        .addOnCompleteListener(this@LoginActivity) { task ->

                            setLoading(false)

                            if (task.isSuccessful) {
                                AuthHelper.signedIn(this@LoginActivity)
                                AuthHelper.openHome(this@LoginActivity)
                                finish()
                            } else {
                                status.text =
                                    task.exception?.localizedMessage
                                        ?: "Google sign-in failed."
                            }
                        }

                } else {
                    setLoading(false)
                    status.text = "Unable to retrieve Google account."
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                setLoading(false)
                status.text =
                    e.localizedMessage ?: "Google sign-in cancelled."
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        progress.visibility =
            if (loading) View.VISIBLE else View.GONE

        btnGoogle.isEnabled = !loading
        btnFacebook.isEnabled = !loading
        btnPhone.isEnabled = !loading
        btnGuest.isEnabled = !loading
    }
}