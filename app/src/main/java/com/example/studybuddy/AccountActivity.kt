package com.example.studybuddy

import android.app.AlertDialog
import android.os.Bundle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AccountActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        heading(
            "My account",
            "Manage your StudyBuddy account."
        )

        val accountCard = card("Account information")

        add(
            accountCard,
            label(
                AuthHelper.accountName(this),
                24f,
                true
            )
        )

        add(
            accountCard,
            label(
                AuthHelper.accountDetails(this),
                14f,
                false,
                theme.secondary
            )
        )

        add(content, accountCard)

        val information = card("Your data")

        add(
            information,
            label(
                "Your study records are stored on this device.",
                15f
            )
        )

        add(
            information,
            label(
                "Signing in does not automatically sync your records across devices.",
                14f,
                false,
                theme.secondary
            )
        )

        add(content, information)

        val guest = AuthHelper.isGuest(this)

        button(
            content,
            if (guest) {
                "Sign in or create an account"
            } else {
                "Sign out"
            }
        ) {
            AlertDialog.Builder(this)
                .setTitle(
                    if (guest) {
                        "Leave guest mode?"
                    } else {
                        "Sign out?"
                    }
                )
                .setMessage(
                    "Your saved study records will remain on this device."
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Continue") { _, _ ->

                    CoroutineScope(Dispatchers.Main).launch {
                        AuthHelper.logout(this@AccountActivity)
                    }
                }
                .show()
        }

        button(content, "Back", true) {
            finish()
        }
    }
}