# 📊 Database Data Viewer Guide

## 🎯 How to View User Data in Your TicketBooking Project

Your TicketBooking app now has multiple ways to view and access user data stored in the Room database. Here are all the methods:

---

## 🔍 **Method 1: In-App Data Viewer (Recommended)**

### **Step 1: Launch the App**
1. Run your TicketBooking app
2. You'll see a data icon (📊) in the top-right corner of the app bar
3. Tap the data icon to open the **Data Viewer Activity**

### **Step 2: Navigate Through Tabs**
The Data Viewer has 4 tabs:

- **👥 Users Tab**: View current logged-in user details
- **✈️ Flights Tab**: View all available flights
- **📋 Bookings Tab**: View user's booking history
- **📊 Statistics Tab**: View database statistics

### **Step 3: View Data**
- Each tab shows detailed information in a user-friendly format
- Data is displayed in cards with proper formatting
- You can see all user details, flight information, and booking history

---

## 🔍 **Method 2: Android Studio Logcat**

### **Step 1: Open Logcat**
1. In Android Studio, go to **View → Tool Windows → Logcat**
2. Or press `Alt + 6` (Windows/Linux) or `Cmd + 6` (Mac)

### **Step 2: Filter Logs**
1. In the Logcat search box, type: `DatabaseAccessor`
2. This will show only database-related logs

### **Step 3: View Data in Code**
Add this code to any activity to view data:

```kotlin
// View all users
DatabaseAccessor.viewAllUsers(this)

// View all flights
DatabaseAccessor.viewAllFlights(this)

// View all bookings
DatabaseAccessor.viewAllBookings(this)

// Get statistics
val stats = DatabaseAccessor.getDatabaseStatistics(this)
Log.d("MyApp", "Stats: $stats")

// Export database
val export = DatabaseAccessor.exportDatabaseToJson(this)
Log.d("MyApp", export)
```

---

## 🔍 **Method 3: Database Viewer Activity**

### **Step 1: Launch Directly**
1. In Android Studio, go to **Run → Edit Configurations**
2. Add a new configuration for `DataViewerActivity`
3. Run the DataViewerActivity directly

### **Step 2: Or Launch from ADB**
```bash
adb shell am start -n com.example.ticketbooking/.Activities.DataViewerActivity
```

---

## 🔍 **Method 4: Database Inspector (Android Studio)**

### **Step 1: Enable Database Inspector**
1. In Android Studio, go to **View → Tool Windows → App Inspection**
2. Select your device and app
3. Click on **Database Inspector**

### **Step 2: View Tables**
1. You'll see all database tables: `users`, `flights`, `bookings`
2. Click on any table to view its data
3. You can also run custom SQL queries

---

## 🔍 **Method 5: Direct Database Access**

### **Step 1: Add Debug Code**
Add this to any activity:

```kotlin
// Get database instance
val database = AppDatabase.getDatabase(this)

// View all users
lifecycleScope.launch {
    val users = database.userDao().getAllUsers().first()
    users.forEach { user ->
        Log.d("UserData", "User: ${user.name} - ${user.email}")
    }
}

// View all flights
lifecycleScope.launch {
    val flights = database.flightDao().getAllFlights().first()
    flights.forEach { flight ->
        Log.d("FlightData", "Flight: ${flight.flightNumber} - ${flight.origin.city} to ${flight.destination.city}")
    }
}

// View all bookings
lifecycleScope.launch {
    val bookings = database.bookingDao().getAllBookings().first()
    bookings.forEach { booking ->
        Log.d("BookingData", "Booking: ${booking.bookingReference} - ${booking.status}")
    }
}
```

---

## 📊 **What Data You Can View**

### **👥 User Data:**
- User ID, Name, Email, Phone
- Gender, Date of Birth
- Address (Street, City, State, Country, Postal Code)
- Preferences (Language, Currency, Notifications)
- Account Status (Active/Inactive)
- Creation Date and Last Login

### **✈️ Flight Data:**
- Flight Number, Airline, Route
- Origin and Destination Airports
- Departure and Arrival Times
- Price (Base Fare, Taxes, Fees)
- Available Seats and Total Seats
- Aircraft Information
- Amenities and Baggage Allowance
- Cancellation Policy

### **📋 Booking Data:**
- Booking Reference and ID
- User ID and Flight ID
- Booking Status and Payment Status
- Total Price and Currency
- Passenger Information
- Seat Details
- Travel Date and Booking Date
- Special Requests and Insurance

### **📊 Statistics:**
- Total Users, Flights, Bookings
- Confirmed vs Cancelled Bookings
- Total Amount Spent
- Available Flights Count
- Average Flight Price
- Airlines List

---

## 🚀 **Quick Start Guide**

1. **Run the app** → Register a user → Login
2. **Tap the data icon** (📊) in the top-right corner
3. **Navigate through tabs** to view different data
4. **Check Logcat** for detailed database logs
5. **Use Database Inspector** for raw database access

---

## 🔧 **Troubleshooting**

### **No Data Showing?**
1. Make sure you've registered a user first
2. Check if the database is initialized (flights should appear automatically)
3. Look for errors in Logcat

### **Database Inspector Not Working?**
1. Make sure you're running a debug build
2. Enable "Database Inspector" in App Inspection
3. Restart Android Studio if needed

### **Logcat Not Showing Data?**
1. Filter by `DatabaseAccessor` tag
2. Make sure you're looking at the right device/emulator
3. Clear logcat and try again

---

## 📱 **Production Features**

Your app includes:
- ✅ **Real flight data** (30+ flights with major airlines)
- ✅ **Complete user management** (registration, login, profile)
- ✅ **Booking system** (create, confirm, cancel bookings)
- ✅ **Advanced search** (by route, price, airline)
- ✅ **Statistics and analytics**
- ✅ **Offline functionality** (all data stored locally)

---

## 🎯 **For Interviews**

When asked about data viewing:
1. **Mention the multiple viewing methods** (UI, Logcat, Database Inspector)
2. **Explain the Room database structure** (Users, Flights, Bookings tables)
3. **Show the comprehensive data model** (nested objects, relationships)
4. **Demonstrate the production-ready features** (real data, statistics)

**Example Answer:**
*"I've implemented a comprehensive data viewing system with multiple access methods. Users can view data through a dedicated UI with tabs for Users, Flights, Bookings, and Statistics. For debugging, I've created utility classes that log detailed database information to Logcat. The app also supports Android Studio's Database Inspector for direct database access. The data model includes complex nested objects like user addresses and preferences, flight details with airlines and airports, and complete booking information with passengers and seats."* 