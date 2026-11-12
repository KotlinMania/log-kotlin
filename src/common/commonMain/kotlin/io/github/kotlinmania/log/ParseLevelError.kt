package io.github.kotlinmania.log

internal const val SET_LOGGER_ERROR: String =
    "attempted to set a logger after the logging system was already initialized"

/**
 * The type returned by [Level.fromStr] and [LevelFilter.fromStr] when the string doesn't match any of the log levels.
 */
public class ParseLevelError internal constructor() : Exception(LEVEL_PARSE_ERROR) {
    override fun equals(other: Any?): Boolean = other is ParseLevelError

    override fun hashCode(): Int = 0

    override fun toString(): String = LEVEL_PARSE_ERROR
}

/**
 * The type returned by [setLogger] if [setLogger] has already been called.
 */
public class SetLoggerError internal constructor() : Exception(SET_LOGGER_ERROR) {
    override fun toString(): String = SET_LOGGER_ERROR
}
