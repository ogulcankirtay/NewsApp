package com.oglcnkrty.core.common.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.oglcnkrty.core.common.R
import com.oglcnkrty.core.common.error.AppException

@StringRes
fun AppException.messageRes(): Int = when (this) {
    is AppException.NoConnection -> R.string.error_no_connection
    is AppException.InvalidCredentials -> R.string.error_invalid_credentials
    is AppException.MissingApiKey -> R.string.error_missing_api_key
    is AppException.InvalidApiKey -> R.string.error_invalid_api_key
    is AppException.QuotaExceeded -> R.string.error_quota_exceeded
    is AppException.Server -> R.string.error_server
}

@DrawableRes
fun AppException.iconRes(): Int = when (this) {
    is AppException.NoConnection -> R.drawable.ic_cloud_off
    else -> R.drawable.ic_error
}
