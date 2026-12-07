package io.github.kotlinmania.log

import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Deserialize
import io.github.kotlinmania.serdecore.ser.Serialize
import io.github.kotlinmania.serdecore.ser.Serializer

/**
 * An enum representing the available verbosity level filters of the logger.
 *
 * A [LevelFilter] may be compared directly to a [Level]. Use this type
 * to get and set the maximum log level with [maxLevel] and [setMaxLevel].
 */
public enum class LevelFilter(
    internal val discriminant: Int,
) : Serialize {
    /**
     * A level lower than all log levels.
     */
    Off(0),

    /**
     * Corresponds to the [Level.Error] log level.
     */
    Error(1),

    /**
     * Corresponds to the [Level.Warn] log level.
     */
    Warn(2),

    /**
     * Corresponds to the [Level.Info] log level.
     */
    Info(3),

    /**
     * Corresponds to the [Level.Debug] log level.
     */
    Debug(4),

    /**
     * Corresponds to the [Level.Trace] log level.
     */
    Trace(5),
    ;

    /**
     * Converts `this` to the equivalent [Level].
     *
     * Returns `null` if `this` is [LevelFilter.Off].
     */
    public fun toLevel(): Level? = Level.fromUsize(discriminant)

    /**
     * Returns the string representation of the [LevelFilter].
     *
     * This returns the same string as the [toString] implementation.
     */
    public fun asStr(): String = LOG_LEVEL_NAMES[discriminant]

    /**
     * Get the next-highest [LevelFilter] from this one.
     *
     * If the current [LevelFilter] is at the highest level, the returned [LevelFilter] will be the
     * same as the current one.
     */
    public fun incrementSeverity(): LevelFilter = fromUsize(discriminant + 1) ?: this

    /**
     * Get the next-lowest [LevelFilter] from this one.
     *
     * If the current [LevelFilter] is at the lowest level, the returned [LevelFilter] will be the
     * same as the current one.
     */
    public fun decrementSeverity(): LevelFilter {
        val next = (discriminant - 1).coerceAtLeast(0)
        return fromUsize(next) ?: this
    }

    public override fun toString(): String = asStr()

    override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
        when (this) {
            Off -> serializer.serializeUnitVariant("LevelFilter", 0u, "OFF")
            Error -> serializer.serializeUnitVariant("LevelFilter", 1u, "ERROR")
            Warn -> serializer.serializeUnitVariant("LevelFilter", 2u, "WARN")
            Info -> serializer.serializeUnitVariant("LevelFilter", 3u, "INFO")
            Debug -> serializer.serializeUnitVariant("LevelFilter", 4u, "DEBUG")
            Trace -> serializer.serializeUnitVariant("LevelFilter", 5u, "TRACE")
        }

    public fun eq(other: Level): Boolean = other.eq(this)

    public companion object : Deserialize<LevelFilter> by LevelFilterDeserialize {
        /**
         * Returns the most verbose logging level filter.
         */
        public fun max(): LevelFilter = Trace

        /**
         * Iterate through all supported filtering levels.
         *
         * The order of iteration is from less to more verbose filtering.
         *
         * # Examples
         *
         * ```kotlin
         * val levels = LevelFilter.iter()
         * assertEquals(LevelFilter.Off, levels.next())
         * assertEquals(LevelFilter.Trace, levels.asSequence().last())
         * ```
         */
        public fun iter(): Iterator<LevelFilter> = (0..5).asSequence().map { idx -> fromUsize(idx)!! }.iterator()

        internal fun fromUsize(u: Int): LevelFilter? =
            when (u) {
                0 -> Off
                1 -> Error
                2 -> Warn
                3 -> Info
                4 -> Debug
                5 -> Trace
                else -> null
            }

        public fun fromStr(level: String): Result<LevelFilter> {
            if (level.any { it.code >= 128 }) {
                return Result.failure(ParseLevelError())
            }
            for (idx in 0 until LOG_LEVEL_NAMES.size) {
                if (LOG_LEVEL_NAMES[idx].equals(level, ignoreCase = true)) {
                    return Result.success(fromUsize(idx)!!)
                }
            }
            return Result.failure(ParseLevelError())
        }
    }
}

/**
 * Compare a [LevelFilter] directly to a [Level].
 */
public operator fun LevelFilter.compareTo(other: Level): Int = discriminant.compareTo(other.discriminant)
