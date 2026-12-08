package io.github.kotlinmania.log

import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicUsize
import io.github.kotlinmania.rustlang.core.sync.atomic.new

// The LOGGER static holds a pointer to the global logger. It is protected by
// the STATE static which determines whether LOGGER has been initialized yet.
public var LOGGER: Log = NopLogger()

public val STATE: AtomicUsize = AtomicUsize.new(0)

// There are three different states that we care about: the logger's
// uninitialized, the logger's initializing (setLogger's been called but
// LOGGER hasn't actually been set yet), or the logger's active.
public val UNINITIALIZED: Int = 0

public val INITIALIZING: Int = 1

public val INITIALIZED: Int = 2

public val MAX_LOG_LEVEL_FILTER: AtomicUsize = AtomicUsize.new(0)

public val LOG_LEVEL_NAMES: List<String> = listOf("OFF", "ERROR", "WARN", "INFO", "DEBUG", "TRACE")

public val SET_LOGGER_ERROR: String = "attempted to set a logger after the logging system was already initialized"

public val LEVEL_PARSE_ERROR: String = "attempted to convert a string that doesn't match an existing log level"

/**
 * The statically resolved maximum log level.
 *
 * See the crate level documentation for information on how to configure this.
 *
 * This value is checked by the log macros, but not by the `Log`ger returned by
 * the [logger] function. Code that manually calls functions on that value
 * should compare the level against this value.
 *
 * [logger]: fn.logger.html
 */
public val STATIC_MAX_LEVEL: LevelFilter =
    when {
        false == false && false -> LevelFilter.Off
        false == false && false -> LevelFilter.Error
        false == false && false -> LevelFilter.Warn
        false == false && false -> LevelFilter.Info
        false == false && false -> LevelFilter.Debug
        false == false && false -> LevelFilter.Trace
        false -> LevelFilter.Off
        false -> LevelFilter.Error
        false -> LevelFilter.Warn
        false -> LevelFilter.Info
        false -> LevelFilter.Debug
        else -> LevelFilter.Trace
    }
