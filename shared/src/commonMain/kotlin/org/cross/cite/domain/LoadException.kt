package org.cross.cite.domain

sealed class LoadException(cause: Throwable? = null) : Exception(cause) {
    class Network(cause: Throwable) : LoadException(cause)
    class Http(val status: Int) : LoadException()
    class InvalidData(cause: Throwable) : LoadException(cause)
}
