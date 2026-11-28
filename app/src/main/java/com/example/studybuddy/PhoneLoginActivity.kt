package com.example.studybuddy

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

class PhoneLoginActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var editPhone: EditText
    private lateinit var editOtp: EditText
    private lateinit var btnSendCode: Button
    private lateinit var btnVerify: Button
    private lateinit var btnChangeNumber: Button
    private lateinit var otpSection: LinearLayout
    private lateinit var progress: ProgressBar
    private lateinit var status: TextView

    private var verificationId: String? = null
    private var signingIn = false
    private var requestNumber = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_phone_login)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.phoneRoot)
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

        auth = FirebaseAuth.getInstance()

        editPhone = findViewById(R.id.editPhone)
        editOtp = findViewById(R.id.editOtp)
        btnSendCode = findViewById(R.id.btnSendCode)
        btnVerify = findViewById(R.id.btnVerify)
        btnChangeNumber = findViewById(R.id.btnChangeNumber)
        otpSection = findViewById(R.id.otpSection)
        progress = findViewById(R.id.phoneProgress)
        status = findViewById(R.id.phoneStatus)

        findViewById<ImageButton>(R.id.btnBack)
            .setOnClickListener {
                finish()
            }

        verificationId =
            savedInstanceState?.getString("verification_id")

        if (verificationId != null) {
            otpSection.visibility = View.VISIBLE
            editPhone.isEnabled = false
            btnSendCode.isEnabled = false
        }

        btnSendCode.setOnClickListener {
            sendCode()
        }

        btnVerify.setOnClickListener {
            verifyCode()
        }

        btnChangeNumber.setOnClickListener {
            requestNumber++
            verificationId = null
            editOtp.text.clear()
            otpSection.visibility = View.GONE
            status.text = ""
            setLoading(false)
            editPhone.requestFocus()
        }
    }

    private fun formatPhoneNumber(input: String): String {

        val number = input
            .replace(" ", "")
            .replace("-", "")

        return when {
            number.startsWith("09") && number.length == 11 ->
                "+63" + number.substring(1)

            number.startsWith("9") && number.length == 10 ->
                "+63$number"

            number.startsWith("63") && number.length == 12 ->
                "+$number"

            else -> number
        }
    }

    private fun sendCode() {

        val number = formatPhoneNumber(
            editPhone.text.toString().trim()
        )

        if (!number.matches(Regex("^\\+[1-9][0-9]{7,14}$"))) {
            editPhone.error = "Enter a valid phone number"
            return
        }

        editPhone.setText(number)
        verificationId = null
        otpSection.visibility = View.GONE

        val currentRequest = ++requestNumber

        setLoading(true)
        status.text = "Sending verification code..."

        val callbacks = object :
            PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

            override fun onVerificationCompleted(
                credential: PhoneAuthCredential
            ) {
                if (currentRequest != requestNumber) return
                signIn(credential)
            }

            override fun onVerificationFailed(
                e: FirebaseException
            ) {
                if (currentRequest != requestNumber) return

                setLoading(false)

                status.text =
                    e.localizedMessage ?: "Verification failed."
            }

            override fun onCodeSent(
                id: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                if (currentRequest != requestNumber) return

                verificationId = id
                otpSection.visibility = View.VISIBLE

                if (!signingIn) {
                    setLoading(false)
                    status.text = "Enter the verification code."
                    editOtp.requestFocus()
                }
            }

            override fun onCodeAutoRetrievalTimeOut(id: String) {
                if (currentRequest != requestNumber) return

                verificationId = id
                otpSection.visibility = View.VISIBLE

                if (!signingIn) {
                    setLoading(false)
                    status.text = "Enter the code manually."
                }
            }
        }

        try {
            val options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(number)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(callbacks)
                .build()

            PhoneAuthProvider.verifyPhoneNumber(options)

        } catch (e: Exception) {
            setLoading(false)

            status.text =
                e.localizedMessage ?: "Unable to send code."
        }
    }

    private fun verifyCode() {

        val code = editOtp.text.toString().trim()
        val id = verificationId

        if (id == null) {
            status.text = "Request a verification code first."
            return
        }

        if (code.length != 6 || !code.all { it.isDigit() }) {
            editOtp.error = "Enter the 6-digit code"
            return
        }

        val credential = PhoneAuthProvider.getCredential(id, code)

        signIn(credential)
    }

    private fun signIn(credential: PhoneAuthCredential) {

        if (signingIn) return

        signingIn = true
        setLoading(true)

        status.text = "Verifying your account..."

        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->

                signingIn = false
                setLoading(false)

                if (task.isSuccessful) {
                    AuthHelper.signedIn(this)
                    AuthHelper.openHome(this)
                    finish()
                } else {
                    status.text =
                        task.exception?.localizedMessage
                            ?: "Incorrect verification code."
                }
            }
    }

    private fun setLoading(loading: Boolean) {

        progress.visibility =
            if (loading) View.VISIBLE else View.GONE

        editPhone.isEnabled =
            !loading && verificationId == null

        btnSendCode.isEnabled =
            !loading && verificationId == null

        btnVerify.isEnabled = !loading
        btnChangeNumber.isEnabled = !loading
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("verification_id", verificationId)
        super.onSaveInstanceState(outState)
    }
}