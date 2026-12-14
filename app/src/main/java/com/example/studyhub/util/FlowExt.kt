package com.example.studyhub.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

fun <T, R> Flow<T>.mapTo(transform: suspend (T) -> R): Flow<R> = map { transform(it) }