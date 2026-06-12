package com.jerkovic.spritzr.ui.screens.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jerkovic.spritzr.ui.components.SpritzrButton
import com.jerkovic.spritzr.ui.components.SpritzrTextField
import com.jerkovic.spritzr.ui.screens.LoginViewModel
import com.jerkovic.spritzr.ui.theme.AppBackground
import com.jerkovic.spritzr.ui.theme.Dimens
import com.jerkovic.spritzr.ui.theme.PrimaryButton
import com.jerkovic.spritzr.ui.theme.TextPrimary
import com.jerkovic.spritzr.ui.theme.TextSecondary

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: LoginViewModel = viewModel() // Reusing the same ViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // We handle the password matching error locally before hitting Firebase
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onRegisterSuccess()
            viewModel.resetState()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(Dimens.PaddingLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Spritzr",
            color = TextPrimary,
            style = MaterialTheme.typography.displayLarge,
            modifier = Modifier.padding(bottom = Dimens.PaddingExtraLarge)
        )

        Text(
            text = "Register to continue",
            color = TextPrimary,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = Dimens.PaddingLarge)
        )

        SpritzrTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = "email"
        )

        Spacer(modifier = Modifier.height(Dimens.PaddingMedium))

        SpritzrTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = "password",
            isPassword = true
        )

        Spacer(modifier = Modifier.height(Dimens.PaddingMedium))

        SpritzrTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = "confirm password",
            isPassword = true
        )

        Spacer(modifier = Modifier.height(Dimens.PaddingMedium))

        val displayError = localError ?: uiState.error
        if (displayError != null) {
            Text(
                text = displayError,
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = Dimens.PaddingMedium)
            )
        }

        Spacer(modifier = Modifier.height(Dimens.PaddingSmall))

        if (uiState.isLoading) {
            CircularProgressIndicator(color = PrimaryButton)
        } else {
            SpritzrButton(
                text = "Register",
                onClick = {
                    localError = null
                    if (password != confirmPassword) {
                        localError = "Passwords do not match."
                    } else {
                        viewModel.registerUser(email, password)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(Dimens.PaddingLarge))

        Text(
            text = "Already have an account? Log in.",
            color = TextSecondary,
            fontSize = 14.sp,
            modifier = Modifier.clickable {
                viewModel.resetState()
                onNavigateToLogin()
            }
        )
    }
}