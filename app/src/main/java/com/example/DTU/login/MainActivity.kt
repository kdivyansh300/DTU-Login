package com.example.DTU.login

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import java.net.URL
import java.net.URLEncoder
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

class MainActivity : Activity() {

    // TODO: put your real credentials here
    private val username = ""
    private val password = ""

    private val loginUrl = "https://10.50.0.100:6081/php/uid.php?vsys=1&rule=0"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        performLogin()
    }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    private fun performLogin() {

        if (username.isBlank() || password.isBlank()) {
            Toast.makeText(
                this,
                "Please build the apk again using correct credentials, the credentials are not present",
                Toast.LENGTH_LONG
            ).show()

            Handler(Looper.getMainLooper()).postDelayed({
                finish()
            }, 3000)

            return
        }
        Thread {
            try {
                trustSelfSignedCert()

                val conn = URL(loginUrl).openConnection() as HttpsURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

                // Verified against the portal's actual HTML form, including
                // the hidden fields the page's own JS sets before submitting.
                val postData = listOf(
                    "inputStr=",
                    "escapeUser=" + enc(username),
                    "preauthid=",
                    "user=" + enc(username),
                    "passwd=" + enc(password),
                    "ok=" + enc("Login")
                ).joinToString("&")

                conn.outputStream.use { it.write(postData.toByteArray()) }

                val code = conn.responseCode
                val msg = if (code in 200..299) "Logged in ✔" else "Failed (HTTP $code)"
                notifyAndClose(msg)
            } catch (e: Exception) {
                notifyAndClose("Error: ${e.message}")
            }
        }.start()
    }

    private fun notifyAndClose(message: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            finish()
        }
    }

    // Needed only because the portal (10.50.0.100) uses a self-signed cert.
    private fun trustSelfSignedCert() {
        val trustAll = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })
        val ctx = SSLContext.getInstance("SSL")
        ctx.init(null, trustAll, SecureRandom())
        HttpsURLConnection.setDefaultSSLSocketFactory(ctx.socketFactory)
        HttpsURLConnection.setDefaultHostnameVerifier { _, _ -> true }
    }
}