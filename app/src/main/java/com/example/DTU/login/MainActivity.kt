package com.example.DTU.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.DTU.login.ui.theme.DTULoginTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DTULoginTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LoginSettingsScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .imePadding()
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginSettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val initialCredentials = remember { LoginHelper.getCredentials(context) }

    var username by remember { mutableStateOf(initialCredentials.username) }
    var password by remember { mutableStateOf(initialCredentials.password) }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "DTU Wi-Fi Login",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Save your credentials for one-tap login",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            trailingIcon = {
                TextButton(onClick = { passwordVisible = !passwordVisible }) {
                    Text(if (passwordVisible) "Hide" else "Show")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val trimmedUser = username.trim()
                if (trimmedUser.isBlank() || password.isBlank()) {
                    Toast.makeText(
                        context,
                        "Please enter both username and password",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    LoginHelper.saveCredentials(context, trimmedUser, password)
                    Toast.makeText(
                        context,
                        "Credentials saved",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                val trimmedUser = username.trim()
                if (trimmedUser.isNotBlank() && password.isNotBlank()) {
                    LoginHelper.saveCredentials(context, trimmedUser, password)
                }
                createOneTapShortcut(context)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create one tap login shortcut")
        }
    }
}

private fun createOneTapShortcut(context: Context) {
    val saved = LoginHelper.getCredentials(context)
    if (saved.username.isBlank() || saved.password.isBlank()) {
        Toast.makeText(
            context,
            "Please save your username and password first",
            Toast.LENGTH_SHORT
        ).show()
        return
    }

    if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
        Toast.makeText(
            context,
            "Pinned shortcuts are not supported by your launcher",
            Toast.LENGTH_LONG
        ).show()
        return
    }

    val shortcutIntent = Intent(context, OneTapLoginActivity::class.java).apply {
        action = Intent.ACTION_VIEW
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    val shortcutInfo = ShortcutInfoCompat.Builder(context, "one_tap_dtu_login")
        .setShortLabel("One Tap Login")
        .setLongLabel("DTU WiFi One Tap Login")
        .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher))
        .setIntent(shortcutIntent)
        .build()

    val requested = ShortcutManagerCompat.requestPinShortcut(context, shortcutInfo, null)
    if (requested) {
        Toast.makeText(
            context,
            "Shortcut request sent to home screen",
            Toast.LENGTH_SHORT
        ).show()
    } else {
        Toast.makeText(
            context,
            "Could not create shortcut",
            Toast.LENGTH_SHORT
        ).show()
    }
}
