package com.example.ticketbooking.Activities.DashBoard

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ticketbooking.Activities.Profile.UserProfileActivity
import com.example.ticketbooking.Activities.Offers.OffersActivity
import com.example.ticketbooking.R

data class BottomMenuItem(
    val label:String,
    val icon:Painter
)

@Composable
fun prepareBottomMenu():List<BottomMenuItem>{
    return listOf(
        BottomMenuItem(label = "Home", icon = painterResource(R.drawable.bottom_btn1)),
        BottomMenuItem(label = "Recent Downloads", icon = painterResource(R.drawable.bottom_btn3)),
        BottomMenuItem(label = "Notifications", icon = painterResource(R.drawable.bottom_btn2)),
        BottomMenuItem(label = "Profile", icon = painterResource(R.drawable.ic_user))
    )
}

@Composable
@Preview
fun MyBottomBar() {
    val bottomMenuItemList = prepareBottomMenu()
    val context = LocalContext.current
    var selectedItem by remember { mutableStateOf("Home") }

    BottomAppBar(
        containerColor = colorResource(R.color.darkPurple),
        tonalElevation = 3.dp
    ) {
        NavigationBar(
            containerColor = colorResource(R.color.darkPurple)
        ) {
            bottomMenuItemList.forEach { bottomMenuItem ->
                NavigationBarItem(
                    selected = (selectedItem == bottomMenuItem.label),
                    onClick = {
                        selectedItem = bottomMenuItem.label
                        when (bottomMenuItem.label) {
                            "Home" -> {
                                Toast.makeText(context, "You are at home page", Toast.LENGTH_SHORT).show()
                            }
                            "Recent Downloads" -> {
                                val intent = Intent(context, com.example.ticketbooking.Activities.RecentDownloadsActivity::class.java)
                                context.startActivity(intent)
                            }
                            "Notifications" -> {
                                val intent = Intent(context, OffersActivity::class.java)
                                context.startActivity(intent)
                            }
                            "Profile" -> {
                                val intent = Intent(context, UserProfileActivity::class.java)
                                context.startActivity(intent)
                            }
                            else -> {
                                Toast.makeText(context, bottomMenuItem.label, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    icon = {
                        Icon(
                            painter = bottomMenuItem.icon,
                            contentDescription = null,
                            tint = colorResource(R.color.orange),
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .size(24.dp)
                        )
                    }
                )
            }
        }
    }
}