// port-lint: source lib.rs
package io.github.kotlinmania.log

import kotlin.concurrent.atomics.AtomicLong
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

/**
 * An interface encapsulating the operations required of a logger.
 */
public interface Log {
    /**
     * Determines if a log message with the specified metadata would be logged.
     */
    public fun enabled(metadata: Metadata): Boolean

    /**
     * Logs the [Record].
     */
    public fun log(record: Record)

    /**
     * Flushes any buffered records.
     */
    public fun flush()
}

/**
 * A dummy initial value for the global logger.
 */
internal object NopLogger : Log {
    override fun enabled(metadata: Metadata): Boolean = false

    override fun log(record: Record) {}

    override fun flush() {}
}

// The LOGGER static holds a reference to the global logger. It is protected by the STATE value.

private const val UNINITIALIZED: Long = 0
private const val INITIALIZING: Long = 1
private const val INITIALIZED: Long = 2

@OptIn(ExperimentalAtomicApi::class)
private val STATE: AtomicLong = AtomicLong(UNINITIALIZED)

@OptIn(ExperimentalAtomicApi::class)
private val LOGGER: AtomicReference<Log> = AtomicReference(NopLogger)

@OptIn(ExperimentalAtomicApi::class)
private val MAX_LOG_LEVEL_FILTER: AtomicLong = AtomicLong(0)

/**
 * Sets the global maximum log level.
 *
 * Generally, this should only be called by the active logging implementation.
 */
public fun setMaxLevel(level: LevelFilter) {
    MAX_LOG_LEVEL_FILTER.store(level.discriminant.toLong())
}

/**
 * An unsafely-racy version of [setMaxLevel].
 */
public fun setMaxLevelRacy(level: LevelFilter) {
    setMaxLevel(level)
}

/**
 * Returns the current maximum log level.
 */
public fun maxLevel(): LevelFilter {
    val raw = MAX_LOG_LEVEL_FILTER.load().toInt()
    return LevelFilter.fromUsize(raw) ?: LevelFilter.Off
}

/**
 * Sets the global logger to a global singleton [Log] instance.
 *
 * This function may only be called once during a program. Any log events that occur
 * before the call to this function completes will be ignored.
 */
public fun setLogger(logger: Log): Result<Unit> {
    val previous = STATE.compareAndExchange(UNINITIALIZED, INITIALIZING)
    return when (previous) {
        UNINITIALIZED -> {
            LOGGER.store(logger)
            STATE.store(INITIALIZED)
            Result.success(Unit)
        }

        INITIALIZING -> {
            while (STATE.load() == INITIALIZING) {
                // spin
            }
            Result.failure(SetLoggerError())
        }

        else -> {
            Result.failure(SetLoggerError())
        }
    }
}

/**
 * Sets the global logger to a boxed [Log] instance. In Kotlin, identical to [setLogger].
 */
public fun setBoxedLogger(logger: Log): Result<Unit> = setLogger(logger)

/**
 * An unsafely-racy version of [setLogger].
 */
public fun setLoggerRacy(logger: Log): Result<Unit> = setLogger(logger)

/**
 * Returns a reference to the logger.
 *
 * If a logger has not been set, a no-op implementation is returned.
 */
public fun logger(): Log = if (STATE.load() != INITIALIZED) NopLogger else LOGGER.load()

/**
 * The statically resolved maximum log level.
 *
 * This value is checked by the log macros, but not by the [Log] instance returned by
 * [logger]. Code that manually calls functions on that value should compare the
 * level against this value.
 */
public val STATIC_MAX_LEVEL: LevelFilter = LevelFilter.Trace