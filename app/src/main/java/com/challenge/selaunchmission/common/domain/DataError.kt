package com.challenge.selaunchmission.common.domain

enum class DataError: Error {
    NO_INTERNET,
    SERVER_ERROR,
    PARSING,
    UNAUTHORIZED,
    FORBIDDEN,
    UNKNOWN_ERROR,
    NO_DATA,
}