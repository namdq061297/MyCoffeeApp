package com.example.mycoffeeapp.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mycoffeeapp.model.Account
import com.example.mycoffeeapp.navigation.Routes
import com.example.mycoffeeapp.screens.ui_components.BottomAppNavBar
import com.example.mycoffeeapp.ui.theme.CharcoalGray
import com.example.mycoffeeapp.ui.theme.LightBrown

internal val ProfileBackground = Color(0xFFF9F2ED)
internal val SecondaryText = Color(0xFF808080)
internal val ErrorRed = Color(0xFFD32F2F)

// Tab Profile: chưa đăng nhập thì hiện form Login, đã đăng nhập thì hiện thông tin Account
@Composable
fun ProfileScreen(
    account: Account?,
    loginError: String?,
    onLogin: (email: String, password: String) -> Unit,
    onSignUpClick: () -> Unit,
    onLogout: () -> Unit,
    onBottomNavClick: (String) -> Unit = {},
) {
    Scaffold(
        containerColor = ProfileBackground,
        bottomBar = {
            BottomAppNavBar(currentRoute = Routes.PROFILE, onItemClick = onBottomNavClick)
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
        ) {
            if (account == null) {
                LoginForm(error = loginError, onLogin = onLogin, onSignUpClick = onSignUpClick)
            } else {
                AccountDetails(account = account, onLogout = onLogout)
            }
        }
    }
}

@Composable
private fun LoginForm(
    error: String?,
    onLogin: (email: String, password: String) -> Unit,
    onSignUpClick: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    FormTitle("Login")
    OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(12.dp))
    OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("Password") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth(),
    )
    if (error != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = error, color = ErrorRed, fontSize = 13.sp)
    }
    Spacer(modifier = Modifier.height(24.dp))
    PrimaryButton(text = "Login", onClick = { onLogin(email, password) })
    Spacer(modifier = Modifier.height(12.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = "Don't have an account?", color = SecondaryText, fontSize = 14.sp)
        TextButton(onClick = onSignUpClick) {
            Text(text = "Sign up", color = LightBrown, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AccountDetails(account: Account, onLogout: () -> Unit) {
    FormTitle("Profile")
    Text(text = "Name", color = SecondaryText, fontSize = 13.sp)
    Text(text = account.name, color = CharcoalGray, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(16.dp))
    Text(text = "Email", color = SecondaryText, fontSize = 13.sp)
    Text(text = account.email, color = CharcoalGray, fontSize = 18.sp)
    Spacer(modifier = Modifier.height(32.dp))
    PrimaryButton(text = "Log out", onClick = onLogout)
}

@Composable
internal fun FormTitle(text: String) {
    Text(
        text = text,
        color = CharcoalGray,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 24.dp),
    )
}

@Composable
internal fun PrimaryButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = LightBrown),
    ) {
        Text(text = text, color = Color.White, fontSize = 16.sp)
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenLoggedOutPreview() {
    ProfileScreen(account = null, loginError = null, onLogin = { _, _ -> }, onSignUpClick = {}, onLogout = {})
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenLoggedInPreview() {
    ProfileScreen(
        account = Account(name = "An Nguyen", email = "an@example.com", salt = "", passwordHash = ""),
        loginError = null,
        onLogin = { _, _ -> },
        onSignUpClick = {},
        onLogout = {},
    )
}
