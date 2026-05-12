package com.example.jalsanchaytracker.di

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(@ApplicationContext context: Context): FirebaseAuth {
        if (FirebaseApp.getApps(context).isEmpty()) {
            val options = FirebaseOptions.Builder()
                .setApiKey("XXXXXXXXXXXXXXXXXX")
                .setApplicationId("XXXXXXXXXXXXXXXXXX")
                .setProjectId("XXXXXXXXXXXXXXXXXX")
                .setStorageBucket("XXXXXXXXXXXXXXXXXX")
                .build()
            FirebaseApp.initializeApp(context, options)
        }
        return FirebaseAuth.getInstance()
    }
}

