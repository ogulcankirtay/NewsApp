package com.oglcnkrty.core.data.datasource

import com.oglcnkrty.core.common.error.AppException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

/** Runs a request and turns transport and parsing failures into an [AppException]. */
internal suspend fun <T> remoteCall(block: suspend () -> T): T = try {
    block()
} catch (e: IOException) {
    throw AppException.NoConnection(e)
} catch (e: SerializationException) {
    throw AppException.Server(e)
}
