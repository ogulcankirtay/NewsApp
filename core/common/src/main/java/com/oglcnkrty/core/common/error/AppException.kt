package com.oglcnkrty.core.common.error

/** Failures the UI knows how to explain. The data layer maps every expected error to one of these. */
sealed class AppException(cause: Throwable? = null) : Exception(cause) {
    class NoConnection(cause: Throwable? = null) : AppException(cause)
    class InvalidCredentials : AppException()
    class MissingApiKey : AppException()
    class InvalidApiKey : AppException()
    class QuotaExceeded : AppException()
    class Server(cause: Throwable? = null) : AppException(cause)
}
