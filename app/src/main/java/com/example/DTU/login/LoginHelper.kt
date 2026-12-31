package com.example.DTU.login

import android.content.Context
import android.os.Handler
import android.os.Looper
import java.net.URL
import java.net.URLEncoder
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

data class Credentials(
    val username: String,
    val password: String
)

object LoginHelper {
    private const val PREFS_NAME = "dtu_login_prefs"
    private const val KEY_USERNAME = "username"
    private const val KEY_PASSWORD = "password"
    private const val LOGIN_URL = "https://10.50.0.100:6081/php/uid.php?vsys=1&rule=0"

    fun saveCredentials(context: Context, username: String, password: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_USERNAME, username)
            .putString(KEY_PASSWORD, password)
            .apply()
    }

    fun getCredentials(context: Context): Credentials {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return Credentials(
            username = prefs.getString(KEY_USERNAME, "").orEmpty(),
            password = prefs.getString(KEY_PASSWORD, "").orEmpty()
        )
    }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    fun performLogin(
        username: String,
        password: String,
        onResult: (String) -> Unit
    ) {
        val mainHandler = Handler(Looper.getMainLooper())

        if (username.isBlank() || password.isBlank()) {
            mainHandler.post {
                onResult("Please open the app and save your credentials first")
            }
            return
        }

        Thread {
            val message = try {
                val conn = URL(LOGIN_URL).openConnection() as HttpsURLConnection
                configureSelfSignedTrust(conn)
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
                conn.disconnect()
                if (code in 200..299) "Logged in ✔" else "Failed (HTTP $code)"
            } catch (e: Exception) {
                "Error: ${e.message}"
            }

            mainHandler.post {
                onResult(message)
            }
        }.start()
    }

    // Needed only because the portal (10.50.0.100) uses a self-signed cert.
    private fun configureSelfSignedTrust(conn: HttpsURLConnection) {
        val trustAll = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })
        val ctx = SSLContext.getInstance("SSL")
        ctx.init(null, trustAll, SecureRandom())
        conn.sslSocketFactory = ctx.socketFactory
        conn.hostnameVerifier = javax.net.ssl.HostnameVerifier { _, _ -> true }
    }
}
