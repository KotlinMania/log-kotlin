package io.github.kotlinmania.log

import io.github.kotlinmania.rustlang.core.char.methods.eqIgnoreAsciiCase
import io.github.kotlinmania.rustlang.core.cmp.Ordering.Equal
import io.github.kotlinmania.rustlang.core.cmp.Ordering.Greater
import io.github.kotlinmania.rustlang.core.cmp.Ordering.Less
import io.github.kotlinmania.rustlang.core.fmt.fmt
import io.github.kotlinmania.rustlang.core.mem.kmCompareValues
import io.github.kotlinmania.rustlang.core.num.saturatingSub
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.sync.atomic.Ordering

/**
 * An enum representing the available verbosity levels of the logger.
 *
 * Typical usage includes: checking if a certain `Level` is enabled with
 * [`logEnabled`](macro.logEnabled.html), specifying the `Level` of
 * [`log`](macro.log.html), and comparing a `Level` directly to a
 * [`LevelFilter`](enum.LevelFilter.html).
 */
public sealed class Level(
    public val value: Int,
) {
    // This way these line up with the discriminants for LevelFilter below
    // This works because Rust treats field-less enums the same way as C does:
    // https://doc.rust-lang.org/reference/items/enumerations.html#custom-discriminant-values-for-field-less-enumerations

    /**
     * The "error" level.
     *
     * Designates very serious errors.
     */
    public data object Error : Level(1)
    /**
     * The "warn" level.
     *
     * Designates hazardous situations.
     */
    public data object Warn : Level(Error.value + 1)
    /**
     * The "info" level.
     *
     * Designates useful information.
     */
    public data object Info : Level(Warn.value + 1)
    /**
     * The "debug" level.
     *
     * Designates lower priority information.
     */
    public data object Debug : Level(Info.value + 1)
    /**
     * The "trace" level.
     *
     * Designates very low priority, often extremely verbose, information.
     */
    public data object Trace : Level(Debug.value + 1)

    public fun rustEquals(other: Level): Boolean = this == other

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value.toUByte()

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value

    public fun toUInt(): UInt = value.toUInt()

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()

    public open fun eq(other: LevelFilter): Boolean = this.toInt() == other.toInt()

    public open fun partialCmp(other: LevelFilter): io.github.kotlinmania.rustlang.core.cmp.Ordering? = kmCompareValues((this.toInt()), (other.toInt())).let { cmpSign -> when { cmpSign < 0 -> io.github.kotlinmania.rustlang.core.cmp.Ordering.Less; cmpSign > 0 -> io.github.kotlinmania.rustlang.core.cmp.Ordering.Greater; else -> io.github.kotlinmania.rustlang.core.cmp.Ordering.Equal } }

    public open fun fmt(fmt: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { fmt.append(this.asStr()); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    /**
     * Converts the `Level` to the equivalent `LevelFilter`.
     */
    public open fun toLevelFilter(): LevelFilter = LevelFilter.fromUsize(this.toInt())!!

    /**
     * Returns the string representation of the `Level`.
     *
     * This returns the same string as the `fmt.Display` implementation.
     */
    public open fun asStr(): String = LOG_LEVEL_NAMES[this.toInt()]

    /**
     * Get the next-highest `Level` from this one.
     *
     * If the current `Level` is at the highest level, the returned `Level` will be the same as the
     * current one.
     *
     * # Examples
     *
     * ```kotlin
     * val level = Level.Info
     * check(Level.Debug == level.incrementSeverity())
     * check(Level.Trace == level.incrementSeverity().incrementSeverity())
     * check(Level.Trace == level.incrementSeverity().incrementSeverity().incrementSeverity())
     * // max level
     * ```
     */
    public open fun incrementSeverity(): Level {
        val current = this.toInt()
        return run { val optRecv0 = Level.fromUsize(current + 1); val optDefault0 = this; optRecv0 ?: optDefault0 }
    }

    /**
     * Get the next-lowest `Level` from this one.
     *
     * If the current `Level` is at the lowest level, the returned `Level` will be the same as the
     * current one.
     *
     * # Examples
     *
     * ```kotlin
     * val level = Level.Info
     * check(Level.Warn == level.decrementSeverity())
     * check(Level.Error == level.decrementSeverity().decrementSeverity())
     * check(Level.Error == level.decrementSeverity().decrementSeverity().decrementSeverity())
     * // min level
     * ```
     */
    public open fun decrementSeverity(): Level {
        val current = this.toInt()
        return run { val optRecv1 = Level.fromUsize(current.saturatingSub(1)); val optDefault1 = this; optRecv1 ?: optDefault1 }
    }

    public open operator fun compareTo(other: LevelFilter): Int = when (this.partialCmp(other)) { io.github.kotlinmania.rustlang.core.cmp.Ordering.Less -> -1; io.github.kotlinmania.rustlang.core.cmp.Ordering.Greater -> 1; else -> 0 }

    final override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    final override fun equals(other: Any?): Boolean =
        when (other) {
            is LevelFilter -> this.eq(other)
            else -> super.equals(other)
        }

    public companion object {
        public fun fromStr(level: String): Result<Level, ParseLevelError> {
            // iterate from 1, excluding "OFF"
            for (idx in 1 until LOG_LEVEL_NAMES.size) {
                if (LOG_LEVEL_NAMES[idx].eqIgnoreAsciiCase(level)) {
                    return Result.Ok<Level, ParseLevelError>(Level.fromUsize(idx)!!)
                }
            }
            return Result.Err<Level, ParseLevelError>(ParseLevelError(Unit))
        }

        public fun fromUsize(u: Int): Level? =
            when (u) {
                1 -> Level.Error
                2 -> Level.Warn
                3 -> Level.Info
                4 -> Level.Debug
                5 -> Level.Trace
                else -> null
            }

        /**
         * Returns the most verbose logging level.
         */
        public fun max(): Level = Level.Trace

        /**
         * Iterate through all supported logging levels.
         *
         * The order of iteration is from more severe to less severe log messages.
         *
         * # Examples
         *
         * ```kotlin
         * var levels = Level.iter()
         * check(Level.Error == if (levels.hasNext()) levels.next() else null)
         * check(Level.Trace == levels.last())
         * ```
         */
        public fun iter(): Iterator<Level> = (1 until 6).map({ i -> Level.fromUsize(i)!! }).iterator()
    }
}

/**
 * An enum representing the available verbosity level filters of the logger.
 *
 * A `LevelFilter` may be compared directly to a [Level]. Use this type
 * to get and set the maximum log level with [maxLevel] and [setMaxLevel].
 *
 * [Level]: enum.Level.html
 * [maxLevel]: fn.maxLevel.html
 * [setMaxLevel]: fn.setMaxLevel.html
 */
public sealed class LevelFilter {
    /**
     * A level lower than all log levels.
     */
    public data object Off : LevelFilter()
    /**
     * Corresponds to the `Error` log level.
     */
    public data object Error : LevelFilter()
    /**
     * Corresponds to the `Warn` log level.
     */
    public data object Warn : LevelFilter()
    /**
     * Corresponds to the `Info` log level.
     */
    public data object Info : LevelFilter()
    /**
     * Corresponds to the `Debug` log level.
     */
    public data object Debug : LevelFilter()
    /**
     * Corresponds to the `Trace` log level.
     */
    public data object Trace : LevelFilter()

    public fun rustEquals(other: LevelFilter): Boolean = this == other

    private fun kmDiscriminant(): Int =
        when (this) {
        Off -> 0
        Error -> 1
        Warn -> 2
        Info -> 3
        Debug -> 4
        Trace -> 5
        }

    public fun toByte(): Byte = kmDiscriminant().toByte()

    public fun toUByte(): UByte = kmDiscriminant().toUByte()

    public fun toShort(): Short = kmDiscriminant().toShort()

    public fun toUShort(): UShort = kmDiscriminant().toUShort()

    public fun toInt(): Int = kmDiscriminant()

    public fun toUInt(): UInt = kmDiscriminant().toUInt()

    public fun toLong(): Long = kmDiscriminant().toLong()

    public fun toULong(): ULong = kmDiscriminant().toULong()

    public open fun eq(other: Level): Boolean = other.eq(this)

    public open fun partialCmp(other: Level): io.github.kotlinmania.rustlang.core.cmp.Ordering? = kmCompareValues((this.toInt()), (other.toInt())).let { cmpSign -> when { cmpSign < 0 -> io.github.kotlinmania.rustlang.core.cmp.Ordering.Less; cmpSign > 0 -> io.github.kotlinmania.rustlang.core.cmp.Ordering.Greater; else -> io.github.kotlinmania.rustlang.core.cmp.Ordering.Equal } }

    public open fun fmt(fmt: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { fmt.append(this.asStr()); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    /**
     * Converts `self` to the equivalent `Level`.
     *
     * Returns `None` if `self` is `LevelFilter.Off`.
     */
    public open fun toLevel(): Level? = Level.fromUsize(this.toInt())

    /**
     * Returns the string representation of the `LevelFilter`.
     *
     * This returns the same string as the `fmt.Display` implementation.
     */
    public open fun asStr(): String = LOG_LEVEL_NAMES[this.toInt()]

    /**
     * Get the next-highest `LevelFilter` from this one.
     *
     * If the current `LevelFilter` is at the highest level, the returned `LevelFilter` will be the
     * same as the current one.
     *
     * # Examples
     *
     * ```kotlin
     * val levelFilter = LevelFilter.Info
     * check(LevelFilter.Debug == levelFilter.incrementSeverity())
     * check(LevelFilter.Trace == levelFilter.incrementSeverity().incrementSeverity())
     * check(LevelFilter.Trace == levelFilter.incrementSeverity().incrementSeverity().incrementSeverity())
     * // max level
     * ```
     */
    public open fun incrementSeverity(): LevelFilter {
        val current = this.toInt()
        return run { val optRecv2 = LevelFilter.fromUsize(current + 1); val optDefault2 = this; optRecv2 ?: optDefault2 }
    }

    /**
     * Get the next-lowest `LevelFilter` from this one.
     *
     * If the current `LevelFilter` is at the lowest level, the returned `LevelFilter` will be the
     * same as the current one.
     *
     * # Examples
     *
     * ```kotlin
     * val levelFilter = LevelFilter.Info
     * check(LevelFilter.Warn == levelFilter.decrementSeverity())
     * check(LevelFilter.Error == levelFilter.decrementSeverity().decrementSeverity())
     * check(LevelFilter.Off == levelFilter.decrementSeverity().decrementSeverity().decrementSeverity())
     * check(LevelFilter.Off == levelFilter.decrementSeverity().decrementSeverity().decrementSeverity().decrementSeverity())
     * // min level
     * ```
     */
    public open fun decrementSeverity(): LevelFilter {
        val current = this.toInt()
        return run { val optRecv3 = LevelFilter.fromUsize(current.saturatingSub(1)); val optDefault3 = this; optRecv3 ?: optDefault3 }
    }

    public open operator fun compareTo(other: Level): Int = when (this.partialCmp(other)) { io.github.kotlinmania.rustlang.core.cmp.Ordering.Less -> -1; io.github.kotlinmania.rustlang.core.cmp.Ordering.Greater -> 1; else -> 0 }

    final override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    final override fun equals(other: Any?): Boolean =
        when (other) {
            is Level -> this.eq(other)
            else -> super.equals(other)
        }

    public companion object {
        public fun fromStr(level: String): Result<LevelFilter, ParseLevelError> {
            // iterate from 0, including "OFF"
            for (idx in 0 until LOG_LEVEL_NAMES.size) {
                if (LOG_LEVEL_NAMES[idx].eqIgnoreAsciiCase(level)) {
                    return Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.fromUsize(idx)!!)
                }
            }
            return Result.Err<LevelFilter, ParseLevelError>(ParseLevelError(Unit))
        }

        public fun fromUsize(u: Int): LevelFilter? =
            when (u) {
                0 -> LevelFilter.Off
                1 -> LevelFilter.Error
                2 -> LevelFilter.Warn
                3 -> LevelFilter.Info
                4 -> LevelFilter.Debug
                5 -> LevelFilter.Trace
                else -> null
            }

        /**
         * Returns the most verbose logging level filter.
         */
        public fun max(): LevelFilter = LevelFilter.Trace

        /**
         * Iterate through all supported filtering levels.
         *
         * The order of iteration is from less to more verbose filtering.
         *
         * # Examples
         *
         * ```kotlin
         * var levels = LevelFilter.iter()
         * check(LevelFilter.Off == if (levels.hasNext()) levels.next() else null)
         * check(LevelFilter.Trace == levels.last())
         * ```
         */
        public fun iter(): Iterator<LevelFilter> = (0 until 6).map({ i -> LevelFilter.fromUsize(i)!! }).iterator()
    }
}

public sealed class MaybeStaticStr {
    public data class Static(public var value: String) : MaybeStaticStr()
    public data class Borrowed(public var value: String) : MaybeStaticStr()

    public fun rustEquals(other: MaybeStaticStr): Boolean = this == other

    public open fun get(): String =
        when (this) {
            is MaybeStaticStr.Static -> {
                val (s) = this
                s
            }
            is MaybeStaticStr.Borrowed -> {
                val (s1) = this
                s1
            }
        }
}

/**
 * A trait encapsulating the operations required of a logger.
 */
public interface Log {
    /**
     * Determines if a log message with the specified metadata would be
     * logged.
     *
     * This is used by the `logEnabled` macro to allow callers to avoid
     * expensive computation of log message arguments if the message would be
     * discarded anyway.
     *
     * # For implementors
     *
     * This method isn't called automatically by the `log` macros.
     * It's up to an implementation of the `Log` trait to call `enabled` in its own
     * `log` method implementation to guarantee that filtering is applied.
     */
    public fun enabled(metadata: Metadata): Boolean

    /**
     * Logs the `Record`.
     *
     * # For implementors
     *
     * Note that `enabled` is *not* necessarily called before this method.
     * Implementations of `log` should perform all necessary filtering
     * internally.
     */
    public fun log(record: Record)

    /**
     * Flushes any buffered records.
     *
     * # For implementors
     *
     * This method isn't called automatically by the `log` macros.
     * It can be called manually on shut-down to ensure any in-flight records are flushed.
     */
    public fun flush()
}
