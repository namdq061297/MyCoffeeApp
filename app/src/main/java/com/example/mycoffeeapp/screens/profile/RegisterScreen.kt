package com.example.mycoffeeapp.screens.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mycoffeeapp.R
import com.example.mycoffeeapp.model.RegistrationErrors
import com.example.mycoffeeapp.model.RegistrationForm
import com.example.mycoffeeapp.ui.theme.CharcoalGray

// Màn Register riêng: có nút back, không có bottom nav
@Composable
fun RegisterScreen(
    errors: RegistrationErrors,
    onSubmit: (RegistrationForm) -> Unit,
    onBackClick: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    Scaffold(
        containerColor = ProfileBackground,
        topBar = {
            IconButton(onClick = onBackClick, modifier = Modifier.statusBarsPadding().padding(8.dp)) {
                Icon(
                    painter = painterResource(id = R.drawable.regular_outline_arrow_left),
                    contentDescription = "Back",
                    tint = CharcoalGray,
                    modifier = Modifier.size(24.dp),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
        ) {
            FormTitle("Sign up")
            FormField(value = name, onValueChange = { name = it }, label = "Name", error = errors.name)
            FormField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                error = errors.email,
                keyboardType = KeyboardType.Email,
            )
            FormField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                error = errors.password,
                isPassword = true,
            )
            FormField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirm password",
                error = errors.confirmPassword,
                isPassword = true,
            )
            Spacer(modifier = Modifier.height(16.dp))
            PrimaryButton(
                text = "Sign up",
                onClick = { onSubmit(RegistrationForm(name, email, password, confirmPassword)) },
            )
        }
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
    )
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenPreview() {
    RegisterScreen(
        errors = RegistrationErrors(email = "This email is already registered"),
        onSubmit = {},
        onBackClick = {},
    )
}
