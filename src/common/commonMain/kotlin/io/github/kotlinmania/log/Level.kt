package io.github.kotlinmania.log

import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Deserialize
import io.github.kotlinmania.serdecore.ser.Serialize
import io.github.kotlinmania.serdecore.ser.Serializer

internal val LOG_LEVEL_NAMES: Array<String> = arrayOf("OFF", "ERROR", "WARN", "INFO", "DEBUG", "TRACE")

internal const val LEVEL_PARSE_ERROR: String =
    "attempted to convert a string that doesn't match an existing log level"

/**
 * An enum representing the available verbosity levels of the logger.
 */
public enum class Level(
    internal val discriminant: Int,
) : Serialize {
    /**
     * The "error" level.
     *
     * Designates very serious errors.
     */
    Error(1),

    /**
     * The "warn" level.
     *
     * Designates hazardous situations.
     */
    Warn(2),

    /**
     * The "info" level.
     *
     * Designates useful information.
     */
    Info(3),

    /**
     * The "debug" level.
     *
     * Designates lower priority information.
     */
    Debug(4),

    /**
     * The "trace" level.
     *
     * Designates very low priority, often extremely verbose, information.
     */
    Trace(5),
    ;

    internal fun toUsize(): Int = discriminant

    /**
     * Converts this [Level] to the equivalent [LevelFilter].
     */
    public fun toLevelFilter(): LevelFilter = LevelFilter.fromUsize(discriminant)!!

    /**
     * Returns the string representation of the [Level].
     */
    public fun asStr(): String = LOG_LEVEL_NAMES[discriminant]

    /**
     * Get the next-highest [Level] from this one.
     *
     * If the current [Level] is at the highest level, the returned [Level] will be the same as the
     * current one.
     */
    public fun incrementSeverity(): Level = fromUsize(discriminant + 1) ?: this

    /**
     * Get the next-lowest [Level] from this one.
     *
     * If the current [Level] is at the lowest level, the returned [Level] will be the same as the
     * current one.
     */
    public fun decrementSeverity(): Level {
        val next = (discriminant - 1).coerceAtLeast(1)
        return fromUsize(next) ?: this
    }

    public override fun toString(): String = asStr()

    override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
        when (this) {
            Error -> serializer.serializeUnitVariant("Level", 0u, "ERROR")
            Warn -> serializer.serializeUnitVariant("Level", 1u, "WARN")
            Info -> serializer.serializeUnitVariant("Level", 2u, "INFO")
            Debug -> serializer.serializeUnitVariant("Level", 3u, "DEBUG")
            Trace -> serializer.serializeUnitVariant("Level", 4u, "TRACE")
        }

    public fun eq(other: LevelFilter): Boolean = discriminant == other.discriminant

    public companion object : Deserialize<Level> by LevelDeserialize {
        /**
         * Returns the most verbose logging level.
         */
        public fun max(): Level = Trace

        /**
         * Iterate through all supported logging levels.
         *
         * The order of iteration is from more severe to less severe log messages.
         *
         * # Examples
         *
         * ```kotlin
         * val levels = Level.iter()
         * assertEquals(Level.Error, levels.next())
         * assertEquals(Level.Trace, levels.asSequence().last())
         * ```
         */
        public fun iter(): Iterator<Level> = (1..5).asSequence().map { idx -> fromUsize(idx)!! }.iterator()

        internal fun fromUsize(u: Int): Level? =
            when (u) {
                1 -> Error
                2 -> Warn
                3 -> Info
                4 -> Debug
                5 -> Trace
                else -> null
            }

        public fun fromStr(level: String): Result<Level> {
            if (level.any { it.code >= 128 }) {
                return Result.failure(ParseLevelError())
            }
            for (idx in 1 until LOG_LEVEL_NAMES.size) {
                if (LOG_LEVEL_NAMES[idx].equals(level, ignoreCase = true)) {
                    return Result.success(fromUsize(idx)!!)
                }
            }
            return Result.failure(ParseLevelError())
        }
    }
}

/**
 * Compare a [Level] directly to a [LevelFilter].
 */
public operator fun Level.compareTo(other: LevelFilter): Int = discriminant.compareTo(other.discriminant)
