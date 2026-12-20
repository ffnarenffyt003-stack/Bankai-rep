package com.example.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun GoogleSignInButton(onAuthSuccess: () -> Unit, onAuthError: (String) -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onAuthSuccess, shape = RoundedCornerShape(16.dp), modifier = modifier.fillMaxWidth().height(54.dp).testTag("google_sign_in_button")) {
        Icon(Icons.Rounded.AccountCircle, contentDescription = null)
        Spacer(Modifier.width(10.dp))
        Text("CONTINUE OFFLINE", fontWeight = FontWeight.Bold)
    }
}

fun signOutUser(onSignOutComplete: () -> Unit = {}) = onSignOutComplete()
