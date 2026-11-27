package com.example.coockly.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs a network or database call on the IO threads and wraps the outcome in a Result,
 * so an exception never reaches the ViewModel uncaught.
 * Shared by every repository.
 */
suspend fun <T> safeCall(call: suspend () -> T): Result<T> =
    withContext(Dispatchers.IO) {
        try {
            Result.success(call())
        } catch (e: CancellationException) {
            throw e // the coroutine was cancelled (e.g. the user left the screen): not an error
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
