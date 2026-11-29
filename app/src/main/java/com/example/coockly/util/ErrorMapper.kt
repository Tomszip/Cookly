package com.example.coockly.util

import android.database.SQLException
import androidx.annotation.StringRes
import com.example.coockly.R
import com.google.gson.JsonParseException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Translates a technical exception into a message the user understands.
 * Order matters: SocketTimeoutException is also an IOException, so it goes first.
 */
@StringRes
fun Throwable.toErrorMessage(): Int = when (this) {
    is HttpException -> R.string.error_http                 // server answered 4xx / 5xx
    is SocketTimeoutException -> R.string.error_timeout     // server too slow
    is IOException -> R.string.error_no_connection          // no internet / DNS failure
    is JsonParseException -> R.string.error_bad_data        // JSON with an unexpected format
    is NoSuchElementException -> R.string.error_not_found   // the meal id doesn't exist
    is SQLException -> R.string.error_database              // local database (notebook) failure
    else -> R.string.error_unknown
}
