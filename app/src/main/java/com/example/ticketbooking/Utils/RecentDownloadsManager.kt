package com.example.ticketbooking.Utils

data class DownloadedTicket(
    val ticketId: String,
    val flightName: String,
    val from: String,
    val to: String,
    val date: String,
    val seat: String
)

object RecentDownloadsManager {
    private val recentDownloads = mutableListOf<DownloadedTicket>()

    fun addTicket(ticket: DownloadedTicket) {
        recentDownloads.add(0, ticket) // Add to the top
        if (recentDownloads.size > 10) {
            recentDownloads.removeLast()
        }
    }

    fun getRecentDownloads(): List<DownloadedTicket> = recentDownloads
} 