package com.example.tripy.domain.model

sealed interface LoadResult {
    data object Success : LoadResult
    data class Failure(val error: DataError) : LoadResult
}
