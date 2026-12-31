package com.example.DTU.login

import android.app.Activity
import android.os.Bundle
import android.widget.Toast

class OneTapLoginActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val credentials = LoginHelper.getCredentials(this)
        LoginHelper.performLogin(credentials.username, credentials.password) { message ->
            Toast.makeText(applicationContext, message, Toast.LENGTH_LONG).show()
            finish()
        }
    }
}
