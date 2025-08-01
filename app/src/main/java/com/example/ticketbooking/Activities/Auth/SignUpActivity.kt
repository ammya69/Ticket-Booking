package com.example.ticketbooking.Activities.Auth

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.example.ticketbooking.Activities.DashBoard.DashboardActivity
import com.example.ticketbooking.Activities.GradientButton
import com.example.ticketbooking.Activities.StatusTopBarColour
import com.example.ticketbooking.R
import com.example.ticketbooking.Utils.UserPreferences
import com.example.ticketbooking.Utils.FirebaseHelper
import com.example.ticketbooking.Utils.UserData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date

class SignUpActivity : AppCompatActivity() {
    
    private lateinit var userPreferences: UserPreferences
    private lateinit var firebaseHelper: FirebaseHelper
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        userPreferences = UserPreferences(this)
        firebaseHelper = FirebaseHelper()
        
        setContent {
            SignUpScreen(
                onSignUpClick = { name, email, phoneNumber, password ->
                    // Save user information to Firebase and send WhatsApp message
                    saveUserToFirebase(name, email, phoneNumber, password)
                },
                onSignInClick = {
                    startActivity(Intent(this, SignInActivity::class.java))
                    finish()
                },
                onSuccessfulSignUp = {
                    userPreferences.setSignedIn(true)
                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                }
            )
        }
    }
    
    private fun saveUserToFirebase(name: String, email: String, phoneNumber: String, password: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Check if user already exists
                val userExists = firebaseHelper.userExists(email)
                if (userExists) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@SignUpActivity, "User with this email already exists", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }
                
                // Create user data
                val userData = UserData(
                    name = name,
                    email = email,
                    phoneNumber = phoneNumber,
                    password = password, // Save password
                    isGoogleUser = false,
                    registrationDate = Date(),
                    lastLoginDate = Date()
                )
                
                // Save to Firebase
                val result = firebaseHelper.saveUserRegistration(userData)
                result.fold(
                    onSuccess = { userId ->
                        // Save to local preferences
                        userPreferences.saveUserInfo(name, email, phoneNumber)
                        userPreferences.setSignedIn(true)
                        
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@SignUpActivity, "Registration successful! Please sign in.", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@SignUpActivity, SignInActivity::class.java))
                            finish()
                        }
                    },
                    onFailure = { exception ->
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@SignUpActivity, "Registration failed: ${exception.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@SignUpActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpScreen(
    onSignUpClick: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onSignInClick: () -> Unit = {},
    onSuccessfulSignUp: () -> Unit = {}
) {
    StatusTopBarColour()
    
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.darkPurple2))
    ) {
        ConstraintLayout(
            modifier = Modifier.fillMaxSize()
        ) {
            val (backgroundImg, title, subtitle, formCard, signInText) = createRefs()

            // Background Image
            Image(
                painter = painterResource(R.drawable.splash_bg),
                contentDescription = null,
                modifier = Modifier
                    .constrainAs(backgroundImg) {
                        top.linkTo(parent.top)
                        start.linkTo(parent.start)
                    }
                    .fillMaxSize()
            )

            // Title
            Text(
                text = "Create Account",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .padding(top = 60.dp, start = 24.dp)
                    .constrainAs(title) {
                        top.linkTo(parent.top)
                        start.linkTo(parent.start)
                    }
            )

            // Subtitle
            Text(
                text = "Join us and start your journey",
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier
                    .padding(top = 8.dp, start = 24.dp)
                    .constrainAs(subtitle) {
                        top.linkTo(title.bottom)
                        start.linkTo(title.start)
                    }
            )

            // Form Card
            Card(
                modifier = Modifier
                    .padding(24.dp)
                    .constrainAs(formCard) {
                        top.linkTo(subtitle.bottom, margin = 30.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    },
                shape = RoundedCornerShape(20.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = colorResource(R.color.darkPurple)
                ),
                elevation = androidx.compose.material3.CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Sign Up",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    // Name Input
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name", color = Color.White.copy(alpha = 0.7f)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = colorResource(R.color.orange)
                            )
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )

                    // Email Input
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email", color = Color.White.copy(alpha = 0.7f)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = colorResource(R.color.orange)
                            )
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )

                    // Phone Number Input
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text("Phone Number", color = Color.White.copy(alpha = 0.7f)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = colorResource(R.color.orange)
                            )
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )

                    // Password Input
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password", color = Color.White.copy(alpha = 0.7f)) },
                        visualTransformation = PasswordVisualTransformation(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = colorResource(R.color.orange)
                            )
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                    )

                    // Confirm Password Input
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm Password", color = Color.White.copy(alpha = 0.7f)) },
                        visualTransformation = PasswordVisualTransformation(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = colorResource(R.color.orange)
                            )
                        },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                    )

                    // Sign Up Button
                    GradientButton(
                        onClick = { onSignUpClick(name, email, phoneNumber, password) },
                        text = "Sign Up",
                        padding = 0
                    )

                    // Replace 'Continue as Guest' with another 'Already have an account? Sign In' row
                    Row(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Already have an account? ",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 16.sp
                        )
                        TextButton(onClick = onSignInClick) {
                            Text(
                                text = "Sign In",
                                color = colorResource(R.color.orange),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}






