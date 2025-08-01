package com.example.ticketbooking.Activities.DashBoard

import android.content.Intent
import android.os.Bundle
import android.widget.Space
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat.startActivity
import com.example.ticketbooking.Activities.GradientButton
import com.example.ticketbooking.Activities.SearchResult.SearchResultActivity
import com.example.ticketbooking.Activities.StatusTopBarColour
import com.example.ticketbooking.Domain.LocationModel
import com.example.ticketbooking.R
import com.example.ticketbooking.ViewModel.MainViewModel
import com.example.ticketbooking.Activities.DashBoard.DataPickerScreen
import com.example.ticketbooking.Activities.DashBoard.DropDownList
import com.example.ticketbooking.Activities.DashBoard.MyBottomBar
import com.example.ticketbooking.Activities.DashBoard.PassengerCounter
import com.example.ticketbooking.Activities.DashBoard.TopBar
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DashboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MainScreen()
        }
    }
}

@Composable
@Preview
fun MainScreen() {
    val locations = remember { mutableStateListOf<LocationModel>() }
    val viewModel: MainViewModel = hiltViewModel()
    var showLocationLoading by remember { mutableStateOf(true) }
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    var classes by remember { mutableStateOf("") }
    var adultPassenger by remember { mutableStateOf("") }
    var childPassenger by remember { mutableStateOf("") }
    val context = LocalContext.current



    StatusTopBarColour()
    LaunchedEffect(Unit) {
        viewModel.loadLocations().observeForever { result: List<LocationModel> ->
            locations.clear()
            locations.addAll(result)
            showLocationLoading = false
            android.util.Log.d("Firebase", "UI Debug: Loaded ${result.size} locations")
            result.forEach { location: LocationModel ->
                android.util.Log.d("Firebase", "UI Debug: Location - ${location.Name}")
            }
        }
    }

    Scaffold(
        bottomBar = { MyBottomBar() }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(color = colorResource(R.color.darkPurple2))
                .padding(paddingValues = paddingValues)
        ) {
            item { TopBar() }
            item {
               Column(
                   modifier = Modifier
                       .padding(32.dp)
                       .background(
                           colorResource(R.color.darkPurple),
                           shape = RoundedCornerShape(20.dp)
                       )
                       .fillMaxWidth()
                       .padding(vertical = 16.dp, horizontal = 24.dp)
               ) {

                   // from selection
                   YellowTitle("From")
                   val locationNames: List<String> = locations.map { it.Name }
                   DropDownList(
                       items = locationNames,
                       loadingIcon = painterResource(R.drawable.from_ic),
                       hint = "Select origin",
                       showLocationLoading = showLocationLoading
                   ) { selectedItem ->
                       from = selectedItem
                   }
                   Spacer(modifier = Modifier.height(16.dp))

                   YellowTitle("To")
                   // from to

                   DropDownList(
                       items = locationNames,
                       loadingIcon = painterResource(R.drawable.from_ic),
                       hint = "Select Destination",
                       showLocationLoading = showLocationLoading
                   ) { selectedItem ->
                       to = selectedItem
                   }

                   // passenger Counter
                   Spacer(modifier = Modifier.height(16.dp))
                   YellowTitle("Passengers")

                   Row(modifier = Modifier.fillMaxWidth()) {
                       Box(modifier = Modifier.weight(1f)) {
                           PassengerCounter(
                               title = "Adult",
                               onItemSelected = { adultPassenger = it }
                           )
                       }

                       Spacer(modifier = Modifier.width(16.dp))

                       Box(modifier = Modifier.weight(1f)) {
                           PassengerCounter(
                               title = "Child",
                               onItemSelected = { childPassenger = it }
                           )
                       }
                   }

                   Spacer(modifier = Modifier.height(16.dp))
                   Row(
                       modifier = Modifier.fillMaxWidth()
                   ) {
                       YellowTitle(
                           text = "Departure date",
                           modifier = Modifier
                               .weight(1f)
                               .wrapContentWidth(Alignment.Start)
                       )
                         Spacer(modifier = Modifier.width(20.dp))
                   YellowTitle(
                       text = "Return date",
                       modifier = Modifier
                           .weight(1f)
                           .wrapContentWidth(Alignment.End)
                   )
                   }


                   // calendar Picker
                   DataPickerScreen(Modifier.weight(1f))

                   Spacer(modifier = Modifier.height(16.dp))

                   // classes selection
                   YellowTitle("Class")
                   val classItems = listOf("Business Class", "First Class", "Economy Class", "Premium Economy")

                   DropDownList(
                       items = classItems,
                       loadingIcon = painterResource(R.drawable.seat_black_ic),
                       hint = "Select Class",
                       showLocationLoading = showLocationLoading
                   ) { selectedItem ->
                       classes = selectedItem
                   }

                   Spacer(modifier = Modifier.height(16.dp))

                   //Search Button
                   GradientButton(
                       onClick = {
                           val intent = Intent(context, SearchResultActivity::class.java).apply {
                               putExtra("from", from)
                               putExtra("to", to)
                               putExtra("classes", classes)
                               putExtra("numPassenger", (adultPassenger.toIntOrNull() ?: 0) + (childPassenger.toIntOrNull() ?: 0))
                           }
                           startActivity(context, intent, null)
                       },
                       text = "Search"
                   )

               }
            }
        }
    }
}

@Composable
fun YellowTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontWeight = FontWeight.SemiBold,
        color = colorResource(R.color.orange),
        modifier = modifier
    )
}

