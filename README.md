# Ticket Booking App

A modern Android ticket booking application built with Jetpack Compose and Firebase integration.

## Features

### Authentication
- **Sign In Page**: Modern UI with phone number and password fields
- **Sign Up Page**: Registration form with name, email, phone, and password
- **Google Sign-In**: One-tap Google authentication
- **WhatsApp Integration**: Direct WhatsApp messaging for authentication support
- **Guest Mode**: Continue without registration

### Navigation
- **Bottom Navigation**: Updated with authentication icons
- **WhatsApp Support**: Direct access to WhatsApp support from bottom navigation
- **Smooth Transitions**: Seamless navigation between screens

### Core Features
- Flight search and booking
- Seat selection
- Ticket details
- Passenger management
- Date picker functionality

### SMS Notifications
- **Ticket Download SMS**: Automatic SMS notification when tickets are downloaded
- **Booking Confirmation SMS**: SMS confirmation for flight bookings
- **Permission Handling**: Automatic SMS permission requests

### Firebase Integration
- **User Registration Storage**: All user data stored in Firebase Firestore
- **Ticket Data Storage**: Complete ticket information saved to Firebase
- **User Profile Management**: View and manage user profile data
- **Real-time Data Sync**: Automatic synchronization with Firebase
- **Data Security**: Secure data storage with Firebase security rules

## New Authentication Features

### Sign In Page
- Phone number input with validation
- Password field with show/hide functionality
- **Google Sign-In button** with Google icon
- "Forgot Password" option with WhatsApp integration
- "Continue as Guest" option
- "Sign In with WhatsApp" button
- Navigation to Sign Up page

### Sign Up Page
- Full name input
- Email input with validation
- Phone number input
- Password and confirm password fields
- **Google Sign-Up button** with Google icon
- "Continue as Guest" option
- "Sign Up with WhatsApp" button
- Navigation to Sign In page

### Google Sign-In Integration
- **One-tap authentication** using Google Sign-In API
- **Automatic user data storage** (name, email)
- **Seamless integration** with existing authentication flow
- **User preferences management** for Google accounts
- **Cross-platform compatibility**

### WhatsApp Integration
- Direct WhatsApp messaging for authentication support
- Pre-filled messages for different scenarios:
  - Sign in requests
  - Sign up requests
  - Password reset requests
  - General support requests
- Bottom navigation WhatsApp icon for quick access

### SMS Integration
- **Automatic SMS sending** when tickets are downloaded
- **Booking confirmation SMS** for successful bookings
- **Permission handling** for SMS functionality
- **User phone number storage** for notifications
- **Formatted SMS messages** with ticket details

### Firebase Data Storage
- **User Registration**: Complete user data stored in Firestore
- **Ticket Information**: All ticket details saved to Firebase
- **User Profile**: Comprehensive user profile management
- **Data Retrieval**: Fast and efficient data access
- **Real-time Updates**: Automatic data synchronization

### Bottom Navigation Updates
- **Home**: Main dashboard
- **Cart**: Shopping cart (coming soon)
- **Favourite**: Saved flights (coming soon)
- **Profile**: User profile and account management
- **WhatsApp**: Direct support access

## Technical Implementation

### Activities Created
- `SignInActivity`: Handles user sign in with Google and Firebase integration
- `SignUpActivity`: Handles user registration with Firebase storage
- `UserProfileActivity`: User profile management and data display
- Updated `SplashActivity`: Now navigates to Sign In page
- Updated `TicketDetailActivity`: SMS and Firebase functionality for ticket downloads

### Utility Classes
- `GoogleSignInHelper`: Manages Google Sign-In functionality
- `SmsHelper`: Handles SMS sending and permission management
- `UserPreferences`: Manages user data storage and retrieval
- `FirebaseHelper`: Complete Firebase Firestore integration

### Data Models
- `UserData`: User registration and profile information
- `TicketData`: Complete ticket and booking information

### Icons Added
- `ic_whatsapp.xml`: WhatsApp icon for authentication
- `ic_user.xml`: User icon for authentication
- `ic_google.xml`: Google icon for Google Sign-In

### Permissions
- Internet access for WhatsApp, Google, and Firebase integration
- Network state access
- **SMS permission** for ticket notifications
- **Phone state permission** for device information

### Dependencies Added
- Google Play Services Auth for Google Sign-In
- Firebase Firestore for data storage
- SMS functionality for notifications
- User preferences management

## Firebase Database Structure

### Users Collection
```json
{
  "userId": "user_1234567890_abc12345",
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "registrationDate": "2024-01-15T10:30:00Z",
  "isGoogleUser": false,
  "googleAccountId": "",
  "lastLoginDate": "2024-01-15T15:45:00Z",
  "isActive": true,
  "profileImageUrl": "",
  "preferences": {}
}
```

### Tickets Collection
```json
{
  "ticketId": "ticket_1234567890_xyz67890",
  "userId": "user_1234567890_abc12345",
  "flightDetails": {
    "airline": "Air India",
    "from": "Mumbai",
    "to": "Delhi",
    "date": "2024-02-15",
    "time": "10:30 AM",
    "seat": "12A"
  },
  "bookingDate": "2024-01-15T10:30:00Z",
  "downloadDate": "2024-01-15T11:00:00Z",
  "status": "downloaded",
  "price": 15000.0,
  "seatNumber": "12A",
  "passengerCount": 1
}
```

## Usage

1. **Launch App**: Opens to splash screen
2. **Get Started**: Navigates to Sign In page
3. **Authentication Options**:
   - Sign in with credentials (saves to Firebase)
   - **Sign in with Google** (one-tap, saves to Firebase)
   - Sign up for new account (saves to Firebase)
   - **Sign up with Google** (one-tap, saves to Firebase)
   - Continue as guest
   - Use WhatsApp for support
4. **Bottom Navigation**: Access different features including profile management
5. **Ticket Download**: Automatic SMS notification and Firebase storage
6. **Profile Management**: View and manage user data from Firebase

## Google Sign-In Details

The app integrates Google Sign-In for seamless authentication:

1. **One-tap Sign-In**: Users can sign in with their Google account
2. **Automatic Data Storage**: User information is automatically saved to Firebase
3. **Cross-platform**: Works across different devices
4. **Secure**: Uses Google's secure authentication system
5. **User-friendly**: No need to remember additional passwords

## SMS Integration Details

The app sends SMS notifications in several scenarios:

1. **Ticket Download**: When user downloads a ticket
2. **Booking Confirmation**: When flight booking is successful
3. **Automatic Formatting**: Pre-formatted messages with ticket details
4. **Permission Handling**: Automatic permission requests
5. **Error Handling**: Graceful handling of SMS failures

### SMS Message Format
```
🎫 Ticket Download Notification

Your ticket has been successfully downloaded!

Flight: [Airline]
From: [Origin]
To: [Destination]
Date: [Date]
Time: [Time]
Price: $[Price]
Seat: [Seat]
Ticket ID: [ID]

Thank you for using our Ticket Booking App!

Safe travels! ✈️
```

## Firebase Integration Details

The app uses Firebase Firestore for comprehensive data storage:

1. **User Registration**: Complete user profiles stored in Firestore
2. **Ticket Management**: All ticket data saved with timestamps
3. **Real-time Sync**: Automatic data synchronization
4. **Data Security**: Firebase security rules for data protection
5. **Scalable**: Handles large amounts of user and ticket data

### Firebase Features
- **User Authentication**: Email/password and Google Sign-In
- **Data Storage**: Firestore for user and ticket data
- **Real-time Updates**: Live data synchronization
- **Offline Support**: Works without internet connection
- **Security Rules**: Custom security rules for data protection

## Development Notes

- Built with Jetpack Compose
- Uses Material Design 3 components
- Implements modern Android architecture patterns
- Responsive design for different screen sizes
- Dark theme with custom color scheme
- **Google Sign-In API integration**
- **SMS functionality with permission handling**
- **User preferences management**
- **Firebase Firestore integration**
- **Error handling and user feedback**

## Setup Requirements

1. **Google Sign-In Setup**:
   - Add your app to Google Cloud Console
   - Configure OAuth 2.0 credentials
   - Add SHA-1 fingerprint to Firebase project

2. **Firebase Setup**:
   - Create Firebase project
   - Add Android app to Firebase project
   - Download google-services.json
   - Configure Firestore database
   - Set up security rules

3. **SMS Permissions**:
   - App automatically requests SMS permissions
   - Users can grant/deny permissions
   - Graceful fallback for permission denied

4. **User Data Storage**:
   - User information stored in Firebase Firestore
   - Local preferences for quick access
   - Secure storage of authentication state
   - Cross-session data persistence

## Firebase Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users can read and write their own data
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Users can read and write their own tickets
    match /tickets/{ticketId} {
      allow read, write: if request.auth != null && 
        resource.data.userId == request.auth.uid;
    }
  }
}
``` 