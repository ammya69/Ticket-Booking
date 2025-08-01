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
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Lock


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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ticketbooking.Activities.DashBoard.DashboardActivity
import com.example.ticketbooking.Activities.GradientButton
import com.example.ticketbooking.Activities.StatusTopBarColour
import com.example.ticketbooking.R
import com.example.ticketbooking.Utils.UserPreferences
import com.example.ticketbooking.Utils.FirebaseHelper
import com.example.ticketbooking.Utils.UserData
import com.example.ticketbooking.Utils.SmsHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.constraintlayout.compose.ConstraintLayout

class SignInActivity : AppCompatActivity() {
    
    private lateinit var userPreferences: UserPreferences
    private lateinit var firebaseHelper: FirebaseHelper

    private var generatedOtp: String? = null
    private var otpPhoneNumber: String? = null

    private fun sendOtpToPhone(phoneNumber: String) {
        generatedOtp = (100000..999999).random().toString()
        otpPhoneNumber = phoneNumber
        val message = "Your OTP for password reset is: $generatedOtp"
        val smsHelper = SmsHelper(this)
        smsHelper.sendTicketDownloadSms(
            phoneNumber = phoneNumber,
            ticketDetails = message,
            onSuccess = {
                runOnUiThread {
                    showOtpInputDialog()
                }
            },
            onError = { error ->
                runOnUiThread {
                    Toast.makeText(this, "Failed to send OTP: $error", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun showOtpInputDialog() {
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Enter OTP")

        val input = android.widget.EditText(this)
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        builder.setView(input)

        builder.setPositiveButton("Verify") { dialog, _ ->
            val enteredOtp = input.text.toString()
            if (enteredOtp == generatedOtp) {
                Toast.makeText(this, "OTP verified! Welcome to ticket booking.", Toast.LENGTH_SHORT).show()
                userPreferences.setSignedIn(true)
                startActivity(Intent(this@SignInActivity, DashboardActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Incorrect OTP. Please try again.", Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
        builder.show()
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        userPreferences = UserPreferences(this)
        firebaseHelper = FirebaseHelper()
        
        setContent {
            SignInScreen(
                onSignInClick = { phoneNumber, password ->
                    CoroutineScope(Dispatchers.IO).launch {
                        val userResult = firebaseHelper.getUserDataByPhone(phoneNumber)
                        withContext(Dispatchers.Main) {
                            val user = userResult.getOrNull()
                            if (user != null && user.password == password) {
                                userPreferences.setSignedIn(true)
                                startActivity(Intent(this@SignInActivity, DashboardActivity::class.java))
                                finish()
                            } else {
                                Toast.makeText(this@SignInActivity, "Please fill the correct data", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                onSignUpClick = {
                    startActivity(Intent(this, SignUpActivity::class.java))
                    finish()
                },
                onForgotPasswordClick = { phoneNumber ->
                    sendOtpToPhone(phoneNumber)
                },
                onSuccessfulSignIn = {
                    userPreferences.setSignedIn(true)
                    startActivity(Intent(this, DashboardActivity::class.java))
                    finish()
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignInScreen(
    onSignInClick: (String, String) -> Unit = { _, _ -> },
    onSignUpClick: () -> Unit = {},
    onForgotPasswordClick: (String) -> Unit = {},
    onSuccessfulSignIn: () -> Unit = {}
) {
    StatusTopBarColour()
    
    var phoneNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.darkPurple2))
    ) {
        ConstraintLayout(
            modifier = Modifier.fillMaxSize()
        ) {
            val (backgroundImg, title, subtitle, formCard, signUpText) = createRefs()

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
                text = "Welcome Back!",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier
                    .padding(top = 80.dp, start = 24.dp)
                    .constrainAs(title) {
                        top.linkTo(parent.top)
                        start.linkTo(parent.start)
                    }
            )

            // Subtitle
            Text(
                text = "Sign in to continue your journey",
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
                        top.linkTo(subtitle.bottom, margin = 40.dp)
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
                        text = "Sign In",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 24.dp)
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
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )

                    // Forgot Password
                    TextButton(
                        onClick = { onForgotPasswordClick(phoneNumber) },
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(bottom = 24.dp)
                    ) {
                        Text(
                            text = "Forgot Password?",
                            color = colorResource(R.color.orange),
                            fontSize = 14.sp
                        )
                    }

                    // Sign In Button
                    GradientButton(
                        onClick = { onSignInClick(phoneNumber, password) },
                        text = "Sign In",
                        padding = 0
                    )

                    // Continue as Guest Button
                    OutlinedButton(
                        onClick = { onSuccessfulSignIn() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(top = 12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "Continue as Guest",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    // Move the 'Don't have an account? Sign Up' text here, just below the form
                    Row(
                        modifier = Modifier
                            .padding(top = 24.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Don't have an account? ",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 16.sp
                        )
                        TextButton(onClick = onSignUpClick) {
                            Text(
                                text = "Sign Up",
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


