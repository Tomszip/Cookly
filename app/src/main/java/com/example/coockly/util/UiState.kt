package com.example.coockly.util

import androidx.annotation.StringRes

/**
 * Every possible state of a screen that loads data.
 * The ViewModel exposes one of these and the View draws it.
 * "sealed": these are the only options, so a when() over them needs no else branch.
 */
sealed class UiState<out T> {

    /** Request in progress: the View shows a progress indicator. */
    data object Loading : UiState<Nothing>()

    /** Request finished OK: the View shows the data. */
    data class Success<out T>(val data: T) : UiState<T>()

    /** Request worked but found nothing: the View shows the message, without a retry button. */
    data class Empty(@param:StringRes val messageRes: Int) : UiState<Nothing>()

    /** Request failed: the View shows this message (a string resource id) and a retry button. */
    data class Error(@param:StringRes val messageRes: Int) : UiState<Nothing>()
}
