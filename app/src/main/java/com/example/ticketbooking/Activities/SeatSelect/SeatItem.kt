package com.example.ticketbooking.Activities.SeatSelect

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ticketbooking.R

@Composable
fun SeatItem(
    seat: Seat,
    onSeatClick: () -> Unit
) {
    val backgroundColor = when (seat.status) {
        SeatStatus.AVAILABLE.toString() -> colorResource(R.color.green)
        SeatStatus.SELECTED.toString() -> colorResource(R.color.orange)
        SeatStatus.UNAVAILABLE.toString() -> colorResource(R.color.grey)
        SeatStatus.EMPTY.toString() -> Color.Transparent
        else -> Color.Transparent
    }

    val textColor = when (seat.status) {
        SeatStatus.AVAILABLE.toString() -> Color.White
        SeatStatus.SELECTED.toString() -> Color.Black
        SeatStatus.UNAVAILABLE.toString() -> Color.Gray
        else -> Color.Transparent
    }
    val clickableEnabled = seat.status == SeatStatus.AVAILABLE.toString() || seat.status == SeatStatus.SELECTED.toString()

    if (seat.status != SeatStatus.EMPTY.toString()) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .padding(4.dp)
                .background(backgroundColor)
                .clickable(enabled = clickableEnabled) { onSeatClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = seat.seatName,
                color = textColor,
                fontSize = 12.sp
            )
        }
    } else {
        Box(
            modifier = Modifier
                .size(28.dp)
                .padding(4.dp)
        )
    }
}