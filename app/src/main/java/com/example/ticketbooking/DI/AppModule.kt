package com.example.ticketbooking.DI

import android.content.Context
import androidx.room.Room
import com.example.ticketbooking.Data.Database.AppDatabase
import com.example.ticketbooking.Data.Database.BookingDao
import com.example.ticketbooking.Data.Database.FlightDao
import com.example.ticketbooking.Data.Database.UserDao
import com.example.ticketbooking.Repository.MainRepository
import com.example.ticketbooking.Utils.DataManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "ticket_booking_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    fun provideFlightDao(database: AppDatabase): FlightDao {
        return database.flightDao()
    }

    @Provides
    fun provideBookingDao(database: AppDatabase): BookingDao {
        return database.bookingDao()
    }
    
    @Provides
    @Singleton
    fun provideDataManager(@ApplicationContext context: Context): DataManager {
        return DataManager(context)
    }

    @Provides
    @Singleton
    fun provideMainRepository(@ApplicationContext context: Context): MainRepository {
        return MainRepository(context)
    }
}