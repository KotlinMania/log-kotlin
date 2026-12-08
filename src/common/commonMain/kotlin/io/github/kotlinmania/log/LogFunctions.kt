package io.github.kotlinmania.log

import io.github.kotlinmania.rustlang.alloc.boxed.Box
import io.github.kotlinmania.rustlang.alloc.boxed.new
import io.github.kotlinmania.rustlang.core.intrinsics.kmSpinLoopHint
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.transmuteWithLayouts
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.sync.atomic.Ordering

/**
 * Sets the global maximum log level.
 *
 * Generally, this should only be called by the active logging implementation.
 *
 * Note that `Trace` is the maximum level, because it provides the maximum amount of detail in the emitted logs.
 */
public fun setMaxLevel(level: LevelFilter) {
    MAX_LOG_LEVEL_FILTER.store(level.toInt(), Ordering.Relaxed)
}

/**
 * A thread-unchecked version of [setMaxLevel].
 *
 * This function is available on all platforms, even those that do not have
 * support for atomics that is needed by [setMaxLevel].
 *
 * In almost all cases, [setMaxLevel] should be preferred.
 *
 * # Safety
 *
 * This function is only safe to call when it cannot race with any other
 * calls to `setMaxLevel` or `setMaxLevelRacy`.
 *
 * This can be upheld by (for example) making sure that **there are no other
 * threads**, and (on embedded) that **interrupts are disabled**.
 *
 * It is safe to use all other logging functions while this function runs
 * (including all logging macros).
 *
 * [setMaxLevel]: fn.setMaxLevel.html
 */
public fun setMaxLevelRacy(level: LevelFilter) {
    // `MAX_LOG_LEVEL_FILTER` uses a `Cell` as the underlying primitive when a
    // platform doesn't support `targetHasAtomic = "ptr"`, so even though this looks the same
    // as `setMaxLevel` it may have different safety properties.
    MAX_LOG_LEVEL_FILTER.store(level.toInt(), Ordering.Relaxed)
}

/**
 * Returns the current maximum log level.
 *
 * The [log], [error], [warn], [info], [debug], and [trace] macros check
 * this value and discard any message logged at a higher level. The maximum
 * log level is set by the [setMaxLevel] function.
 *
 * [log]: macro.log.html
 * [error]: macro.error.html
 * [warn]: macro.warn.html
 * [info]: macro.info.html
 * [debug]: macro.debug.html
 * [trace]: macro.trace.html
 * [setMaxLevel]: fn.setMaxLevel.html
 */
public fun maxLevel(): LevelFilter {
    // Since `LevelFilter` is `repr(Int)`,
    // this reinterpret is sound if and only if `MAX_LOG_LEVEL_FILTER`
    // is set to a Int that is a valid discriminant for `LevelFilter`.
    // Since `MAX_LOG_LEVEL_FILTER` is private, the only time it's set
    // is by `setMaxLevel` above, i.e. by casting a `LevelFilter` to `Int`.
    // So any Int stored in `MAX_LOG_LEVEL_FILTER` is a valid discriminant.
    return transmuteWithLayouts<Int, LevelFilter>(MAX_LOG_LEVEL_FILTER.load(Ordering.Relaxed), UnresolvedTypeLayout<Int>(), UnresolvedTypeLayout<LevelFilter>())
}

/**
 * Sets the global logger to a `Holder<Log>`.
 *
 * This is a simple convenience wrapper over `setLogger`, which takes a
 * `Holder<Log>` rather than a `Log`. See the documentation for
 * [setLogger] for more details.
 *
 * Requires the `std` feature.
 *
 * # Errors
 *
 * An error is returned if a logger has already been set.
 *
 * [setLogger]: fn.setLogger.html
 */
public fun setBoxedLogger(logger: Log): Result<Unit, SetLoggerError> = setLoggerInner({ Box.leak(Box.new(logger)) })

/**
 * Sets the global logger to a `Log`.
 *
 * This function may only be called once in the scope of a program. Any log
 * events that occur before the call to `setLogger` completes will be ignored.
 *
 * This function does not typically need to be called manually. Logger
 * implementations should provide an initialization method that installs the
 * logger internally.
 *
 * # Availability
 *
 * This method is available even when the `std` feature is disabled. However,
 * it is currently unavailable on `thumbv6` targets, which lack support for
 * some atomic operations which are used by this function. Even on those
 * targets, [setLoggerRacy] will be available.
 *
 * # Errors
 *
 * An error is returned if a logger has already been set.
 *
 * # Examples
 *
 * ```kotlin
 * import log.error
 * import log.info
 * import log.warn
 *
 * open class MyLogger : Log {
 *     public override fun enabled(metadata: Metadata): Boolean {
 *         return metadata.level() <= Level.Info
 *     }
 *
 *     public override fun log(record: Record) {
 *         if (this.enabled(record.metadata())) {
 *             println("${record.level()} - ${record.args()}")
 *         }
 *     }
 *
 *     public override fun flush() {}
 * }
 * var MY_LOGGER: MyLogger = MyLogger()
 * Log.setLogger(MY_LOGGER).unwrap()
 * Log.setMaxLevel(LevelFilter.Info)
 * info("hello log")
 * warn("warning")
 * error("oops")
 * ```
 *
 * [setLoggerRacy]: fn.setLoggerRacy.html
 */
public fun setLogger(logger: Log): Result<Unit, SetLoggerError> = setLoggerInner({ logger })

internal fun setLoggerInner(makeLogger: () -> Log): Result<Unit, SetLoggerError> =
    run {
        val matchVal = STATE.compareExchange(UNINITIALIZED, INITIALIZING, Ordering.Acquire, Ordering.Relaxed)
        when {
            matchVal is Result.Ok && matchVal.okValue() == UNINITIALIZED -> {
                run {
                    LOGGER = makeLogger()
                }
                STATE.store(INITIALIZED, Ordering.Release)
                Result.Ok<Unit, SetLoggerError>(Unit)
            }
            matchVal is Result.Err && matchVal.errValue() == INITIALIZING -> {
                val Initializing = matchVal.errValue()
                while (STATE.load(Ordering.Relaxed) == INITIALIZING) {
                    kmSpinLoopHint()
                }
                Result.Err<Unit, SetLoggerError>(SetLoggerError(Unit))
            }
            else -> Result.Err<Unit, SetLoggerError>(SetLoggerError(Unit))
        }
    }

/**
 * A thread-unchecked version of [setLogger].
 *
 * This function is available on all platforms, even those that do not have
 * support for atomics that is needed by [setLogger].
 *
 * In almost all cases, [setLogger] should be preferred.
 *
 * # Safety
 *
 * This function is only safe to call when it cannot race with any other
 * calls to `setLogger` or `setLoggerRacy`.
 *
 * This can be upheld by (for example) making sure that **there are no other
 * threads**, and (on embedded) that **interrupts are disabled**.
 *
 * It is safe to use other logging functions while this function runs
 * (including all logging macros).
 *
 * [setLogger]: fn.setLogger.html
 */
public fun setLoggerRacy(logger: Log): Result<Unit, SetLoggerError> =
    when (STATE.load(Ordering.Acquire)) {
        UNINITIALIZED -> {
            LOGGER = logger
            STATE.store(INITIALIZED, Ordering.Release)
            Result.Ok<Unit, SetLoggerError>(Unit)
        }
        INITIALIZING -> {
            // This is just plain UB, since we were racing another initialization function
            error("set_logger_racy must not be used with other initialization functions")
        }
        else -> Result.Err<Unit, SetLoggerError>(SetLoggerError(Unit))
    }

/**
 * Returns a reference to the logger.
 *
 * If a logger has not been set, a no-op implementation is returned.
 */
public fun logger(): Log {
    // Acquire memory ordering guarantees that current thread would see any
    // memory writes that happened before store of the value
    // into `STATE` with memory ordering `Release` or stronger.
    //
    // Since the value `INITIALIZED` is written only after `LOGGER` was
    // initialized, observing it after `Acquire` load here makes both
    // write to the `LOGGER` static and initialization of the logger
    // internal state synchronized with current thread.
    return if (STATE.load(Ordering.Acquire) != INITIALIZED) {
        val NOP: NopLogger = NopLogger()
        NOP
    } else {
        LOGGER
    }
}
