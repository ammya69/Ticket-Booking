package com.example.ticketbooking.Activities.SearchResult

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.ticketbooking.Activities.StatusTopBarColour
import com.example.ticketbooking.ViewModel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SearchResultActivity : AppCompatActivity() {
    private val viewModel: MainViewModel by viewModels()
    private var from: String = ""
    private var to: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        from = intent.getStringExtra("from") ?: ""
        to = intent.getStringExtra("to") ?: ""

        setContent {
            StatusTopBarColour()

            ItemListScreen(
                from = from,
                to = to,
                viewModel = viewModel,
                onBackClick = {finish()}
            )
        }

    }

}