// port-lint: source lib.rs
@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.log

import kotlin.native.HiddenFromObjC

internal const val SET_LOGGER_ERROR: String =
    "attempted to set a logger after the logging system was already initialized"

/**
 * The type returned by [Level.fromStr] and [LevelFilter.fromStr] when the string doesn't match any of the log levels.
 *
 * Hidden from Swift Export: extending `kotlin.Exception` drags the
 * `Throwable.stackTrace`/`Array<Any?>` bridge into the generated Swift module
 * and that bridge fails `-Werror`. Kotlin callers continue to receive a real
 * `Exception` subclass via `Result.failure(...)`.
 */
@HiddenFromObjC
public class ParseLevelError : Exception(LEVEL_PARSE_ERROR)

/**
 * The type returned by [setLogger] if a logger has already been set.
 *
 * Hidden from Swift Export for the same reason as [ParseLevelError].
 */
@HiddenFromObjC
public class SetLoggerError : Exception(SET_LOGGER_ERROR)