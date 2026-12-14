package com.example.studyhub.data.remote.api

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        val token = try {
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                runBlocking { user.getIdToken(false).await().token }
            } else {
                null
            }
        } catch (e: IllegalStateException) {
            // Firebase not initialized (e.g. in unit tests) — send request without token
            null
        } catch (e: Exception) {
            null
        }

        val newRequest = if (token != null) {
            request.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            request
        }

        return chain.proceed(newRequest)
    }
}