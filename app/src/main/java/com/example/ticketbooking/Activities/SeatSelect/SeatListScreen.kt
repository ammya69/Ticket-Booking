package com.example.ticketbooking.Activities.SeatSelect

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.example.ticketbooking.Domain.FlightModel
import com.example.ticketbooking.R


enum class SeatStatus{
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
fun SeatListScreen(flight: FlightModel,
                   onBackClick:()->Unit,
                   onConfirm:(FlightModel)-> Unit
                   ){
    val context = LocalContext.current
    val seatList = remember { mutableStateListOf<Seat>() }
    val selectedSeatNames = remember { mutableStateListOf<String>() }

    var seatCount by remember { mutableIntStateOf(0) }
    var totalPrice by remember { mutableDoubleStateOf(0.0) }

    LaunchedEffect(flight) {
        seatList.clear()
        seatList.addAll(generateSeatList(flight))
        seatCount = selectedSeatNames.size
        totalPrice = seatCount * flight.price
    }

    fun updatePriceAndCount(){
         seatCount = selectedSeatNames.size
        totalPrice = seatCount * flight.price
    }


    ConstraintLayout (
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.darkPurple2))
    ){
        val(topSection , middleSection ,bottomSection)=createRefs()
        TopSection(
            modifier = Modifier
                .constrainAs(topSection){
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },onBackClick = onBackClick
        )
        // middle section
        ConstraintLayout (
            modifier = Modifier
                .padding(top = 100.dp)
                .constrainAs(middleSection) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
        ){
            val (airplane,seatGrid)=createRefs()
            Image(
                painter = painterResource(R.drawable.airple_seat),
                contentDescription = null,
                modifier = Modifier.constrainAs(airplane){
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
                            when(seat.status){
                                SeatStatus.AVAILABLE.toString() -> {
                                    seatList[index] = seat.copy(status = SeatStatus.SELECTED.toString())
                                    selectedSeatNames.add(seat.seatName)
                                }
                                SeatStatus.SELECTED.toString() -> {
                                    seatList[index] = seat.copy(status = SeatStatus.AVAILABLE.toString())
                                    selectedSeatNames.remove(seat.seatName)
                                }
                                else -> {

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
            selectedSeats = selectedSeatNames.joinToString (","),
            totalPrice = totalPrice,
            onConfirmClick = {
                if(seatCount > 0){
                    flight.passenger = selectedSeatNames.joinToString (",")
                    flight.price = totalPrice
                    onConfirm(flight)
                }else{
                    Toast.makeText(context, "Please select your seat", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.constrainAs(bottomSection){
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        )
    }
}



 fun generateSeatList(flight: FlightModel): List<Seat> {
    val seatList = mutableListOf<Seat>()
     val numberSeat = flight.numberSeat + (flight.numberSeat / 7) + 1
     val seatAlphabetMap = mapOf(
         0 to "A",
         1 to "B",
         2 to "C",
         4 to "D",
         5 to "E",
         6 to "F",
     )
     var row=0
     for (i in 0 until numberSeat) {
         if( i%7==0){
             row++
         }
         if(i%7==3){
             seatList.add(Seat(SeatStatus.EMPTY.toString()))
         }
         else{
             val seatName = seatAlphabetMap[i%7]+row
             val seatStatus = if(flight.reservedSeats.contains(seatName)){
                 SeatStatus.UNAVAILABLE
             }else{
                 SeatStatus.AVAILABLE
             }
            seatList.add(Seat(seatStatus.toString(), seatName))
         }
     }
return seatList
 }
