package com.example.ticketbooking.Activities.SeatSelect

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.example.ticketbooking.Domain.Models.Flight
import com.example.ticketbooking.R
import com.example.ticketbooking.Activities.DashBoard.DashboardActivity
import com.example.ticketbooking.Activities.TicketDetail.TicketDetailActivity
import com.example.ticketbooking.Utils.TicketData
import com.google.firebase.firestore.FirebaseFirestore
import java.io.Serializable
import java.text.SimpleDateFormat
import java.util.*
import java.util.Date

enum class SeatStatus {
    AVAILABLE,
    SELECTED,
    UNAVAILABLE,
    EMPTY
}

data class Seat(
    var status: String,
    var seatName: String = ""
)

@Composable
fun SeatListScreen(
    flight: Flight,
    onBackClick: () -> Unit,
    onConfirm: (Flight) -> Unit
) {
    val context = LocalContext.current
    val seatList = remember { mutableStateListOf<Seat>() }
    val selectedSeatNames = remember { mutableStateListOf<String>() }
    var seatCount by remember { mutableStateOf(0) }
    var totalPrice by remember { mutableStateOf(0.0) }
    var showDownloadTicket by remember { mutableStateOf(false) }

    LaunchedEffect(flight) {
        seatList.clear()
        seatList.addAll(generateSeatList(flight))
        seatCount = selectedSeatNames.size
        totalPrice = seatCount * (flight.price.amount)
    }

    fun updatePriceAndCount() {
        seatCount = selectedSeatNames.size
        totalPrice = seatCount * (flight.price.amount)
    }

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.darkPurple2))
    ) {
        val (topSection, ticketCard, middleSection, bottomSection) = createRefs()
        TopSection(
            modifier = Modifier
                .constrainAs(topSection) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }, onBackClick = onBackClick
        )

        if (!showDownloadTicket) {
            // Show seat selection and "Confirm Seats" button
            TicketConfirmationCard(
                flight = flight,
                selectedSeats = selectedSeatNames.joinToString(","),
                totalPrice = totalPrice,
                modifier = Modifier
                    .padding(top = 60.dp)
                    .constrainAs(ticketCard) {
                        top.linkTo(topSection.bottom)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    },
                onDownloadClick = {
                    // When "Confirm Seats" is clicked, show the download ticket card
                    if (seatCount > 0) {
                        showDownloadTicket = true
                    } else {
                        Toast.makeText(context, "Please select your seat", Toast.LENGTH_SHORT).show()
                    }
                },
                confirmButtonText = "Confirm Seats"
            )

            // middle section
            ConstraintLayout(
                modifier = Modifier
                    .padding(top = 100.dp)
                    .constrainAs(middleSection) {
                        top.linkTo(parent.top)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    }
            ) {
                val (airplane, seatGrid) = createRefs()
                Image(
                    painter = painterResource(R.drawable.airple_seat),
                    contentDescription = null,
                    modifier = Modifier.constrainAs(airplane) {
                        top.linkTo(parent.top)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    }
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .padding(top = 240.dp)
                        .padding(horizontal = 64.dp)
                        .constrainAs(seatGrid) {
                            top.linkTo(parent.top)
                            start.linkTo(airplane.start)
                            end.linkTo(airplane.end)
                        }
                ) {
                    items(seatList.size) { index ->
                        val seat = seatList[index]
                        SeatItem(
                            seat = seat,
                            onSeatClick = {
                                when (seat.status) {
                                    SeatStatus.AVAILABLE.toString() -> {
                                        seatList[index] = seat.copy(status = SeatStatus.SELECTED.toString())
                                        selectedSeatNames.add(seat.seatName)
                                    }
                                    SeatStatus.SELECTED.toString() -> {
                                        seatList[index] = seat.copy(status = SeatStatus.AVAILABLE.toString())
                                        selectedSeatNames.remove(seat.seatName)
                                    }
                                    else -> {
                                        // Do nothing for UNAVAILABLE or EMPTY
                                    }
                                }
                                updatePriceAndCount()
                            }
                        )
                    }
                }
            }
            BottomSection(
                seatCount = seatCount,
                selectedSeats = selectedSeatNames.joinToString(","),
                totalPrice = totalPrice,
                onConfirmClick = {
                    // Remove navigation to main screen here!
                    if (seatCount > 0) {
                        showDownloadTicket = true
                    } else {
                        Toast.makeText(context, "Please select your seat", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.constrainAs(bottomSection) {
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
            )
        } else {
            // Center the download ticket card vertically and horizontally
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                DownloadTicketCard(
                    flight = flight,
                    selectedSeats = selectedSeatNames.joinToString(","),
                    totalPrice = totalPrice,
                    onDownloadClick = {
                        // Only save to Firestore when user clicks "Download Ticket"
                        // Always use the Firestore document ID as userId for consistency
                        val userPreferences = com.example.ticketbooking.Utils.UserPreferences(context)
                        val userEmail = userPreferences.getUserEmail()
                        var userId: String? = null

                        FirebaseFirestore.getInstance()
                            .collection("users")
                            .whereEqualTo("email", userEmail)
                            .limit(1)
                            .get()
                            .addOnSuccessListener { result ->
                                userId = result.documents.firstOrNull()?.id
                                if (userId.isNullOrEmpty()) {
                                    Toast.makeText(context, "User ID not found, please re-login.", Toast.LENGTH_SHORT).show()
                                    return@addOnSuccessListener
                                }
                                val ticket = TicketData(
                                    ticketId = UUID.randomUUID().toString(),
                                    userId = userId ?: "",
                                    flightDetails = mapOf(
                                        "airline" to flight.airline.name,
                                        "from" to flight.origin.city,
                                        "to" to flight.destination.city,
                                        "date" to formatDateLong(flight.departureTime),
                                        "price" to flight.price.amount.toString()
                                    ),
                                    seatNumber = selectedSeatNames.joinToString(","),
                                    downloadDate = System.currentTimeMillis()
                                )
                                FirebaseFirestore.getInstance()
                                    .collection("tickets")
                                    .add(ticket)
                                    .addOnSuccessListener {
                                        val intent = Intent(context, DashboardActivity::class.java)
                                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                                        context.startActivity(intent)
                                        (context as? android.app.Activity)?.finish()
                                    }
                                    .addOnFailureListener {
                                        Toast.makeText(context, "Failed to save ticket history", Toast.LENGTH_SHORT).show()
                                    }
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Failed to fetch user info", Toast.LENGTH_SHORT).show()
                            }
                    }
                )
            }
        }
    }
}

// TicketConfirmationCard with customizable button text
@Composable
fun TicketConfirmationCard(
    flight: Flight,
    selectedSeats: String,
    totalPrice: Double,
    modifier: Modifier = Modifier,
    onDownloadClick: () -> Unit,
    confirmButtonText: String = "Download Ticket"
) {
    Column(
        modifier = modifier
            .padding(16.dp)
            .background(
                color = colorResource(R.color.lightPurple),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
            )
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Airline logo (fallback to airline logo from URL or use a default icon)
        // If you use Coil/AsyncImage, you can load from URL, else use a local drawable
        // Replace with your actual airline logo logic if needed
        Image(
            painter = painterResource(R.drawable.seat_black_ic), // fallback icon, replace as needed
            contentDescription = null,
            modifier = Modifier
                .size(120.dp)
                .align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${flight.origin.code} → ${flight.destination.code}",
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = Color.Black,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("From", color = Color.Gray)
                Text(flight.origin.city, fontWeight = FontWeight.Bold)
            }
            Column {
                Text("To", color = Color.Gray)
                Text(flight.destination.city, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Date", color = Color.Gray)
                Text(
                    formatDateLong(flight.departureTime),
                    fontWeight = FontWeight.Bold
                )
            }
            Column {
                Text("Time", color = Color.Gray)
                Text(
                    formatTimeLong(flight.departureTime),
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Class", color = Color.Gray)
                Text("Business class", fontWeight = FontWeight.Bold) // Replace with actual class if available
            }
            Column {
                Text("Airlines", color = Color.Gray)
                Text(flight.airline.name, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Seats", color = Color.Gray)
                Text(selectedSeats, fontWeight = FontWeight.Bold)
            }
            Column {
                Text("Price", color = Color.Gray)
                Text("$${String.format("%.2f", totalPrice)}", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onDownloadClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(confirmButtonText)
        }
    }
}

// DownloadTicketCard composable for the download ticket page (matches Screenshot 2025-08-01 162933.png)
@Composable
fun DownloadTicketCard(
    flight: Flight,
    selectedSeats: String,
    totalPrice: Double,
    onDownloadClick: () -> Unit
) {
    // Remove .align(Alignment.CenterHorizontally) from the Column modifier
    Column(
        modifier = Modifier
            .padding(32.dp)
            .background(
                color = colorResource(R.color.lightPurple),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
            )
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Airline logo (replace with AsyncImage if you want network image)
        Image(
            painter = painterResource(R.drawable.seat_black_ic),
            contentDescription = null,
            modifier = Modifier
                .size(120.dp)
                .align(Alignment.CenterHorizontally) // This is correct here, keep it
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${flight.origin.code} → ${flight.destination.code}",
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = Color.Black,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("From", color = Color.Gray)
                Text(flight.origin.city, fontWeight = FontWeight.Bold)
            }
            Column {
                Text("To", color = Color.Gray)
                Text(flight.destination.city, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Date", color = Color.Gray)
                Text(
                    formatDateLong(flight.departureTime),
                    fontWeight = FontWeight.Bold
                )
            }
            Column {
                Text("Time", color = Color.Gray)
                Text(
                    formatTimeLong(flight.departureTime),
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Class", color = Color.Gray)
                Text("Business class", fontWeight = FontWeight.Bold)
            }
            Column {
                Text("Airlines", color = Color.Gray)
                Text(flight.airline.name, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Seats", color = Color.Gray)
                Text(selectedSeats, fontWeight = FontWeight.Bold)
            }
            Column {
                Text("Price", color = Color.Gray)
                Text("$${String.format("%.2f", totalPrice)}", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onDownloadClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Download Ticket")
        }
    }
}



fun generateSeatList(flight: Flight): List<Seat> {
    val seatList = mutableListOf<Seat>()
    val numberSeat = flight.availableSeats + (flight.availableSeats / 7) + 1
    val seatAlphabetMap = mapOf(
        0 to "A",
        1 to "B",
        2 to "C",
        4 to "D",
        5 to "E",
        6 to "F"
    )
    var row = 0
    for (i in 0 until numberSeat) {
        if (i % 7 == 0) {
            row++
        }
        if (i % 7 == 3) {
            seatList.add(Seat(SeatStatus.EMPTY.toString()))
        } else {
            val seatName = seatAlphabetMap[i % 7] + row
            // If you have reservedSeats in Flight, check here
            val seatStatus = SeatStatus.AVAILABLE
            seatList.add(Seat(seatStatus.toString(), seatName))
        }
    }
    return seatList
}

// Use Long (epoch millis) for date/time formatting
fun formatDateLong(dateMillis: Long): String {
    return try {
        val date = Date(dateMillis)
        val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        outputFormat.format(date)
    } catch (e: Exception) {
        e.printStackTrace()
        ""
    }
}

fun formatTimeLong(dateMillis: Long): String {
    return try {
        val date = Date(dateMillis)
        val outputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        outputFormat.format(date)
    } catch (e: Exception) {
        e.printStackTrace()
        ""
    }
}
