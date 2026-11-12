package io.github.kotlinmania.log

/**
 * Metadata about a log message.
 *
 * # Use
 *
 * `Metadata` structs are created when users of the library use
 * logging macros.
 *
 * They are consumed by implementations of the `Log` trait in the
 * `enabled` method.
 *
 * `Record`s use `Metadata` to determine the log message's severity
 * and target.
 *
 * Users should use the [logEnabled] macro in their code to avoid
 * constructing expensive log messages.
 *
 * # Examples
 *
 * ```kotlin
 * class MyLogger : Log {
 *     override fun enabled(metadata: Metadata): Boolean {
 *         return metadata.level() <= Level.Info
 *     }
 *
 *     override fun log(record: Record) {
 *         if (this.enabled(record.metadata())) {
 *             println("${record.level()} - ${record.args()}")
 *         }
 *     }
 *
 *     override fun flush() {}
 * }
 * ```
 */
@ConsistentCopyVisibility
public data class Metadata internal constructor(
    internal val level: Level,
    internal val target: String,
) {
    /**
     * The verbosity level of the message.
     */
    public fun level(): Level = level

    /**
     * The name of the target of the directive.
     */
    public fun target(): String = target

    public fun clone(): Metadata = copy()

    public companion object {
        /**
         * Returns a new builder.
         */
        public fun builder(): MetadataBuilder = MetadataBuilder.new()
    }
}

/**
 * Builder for [`Metadata`](struct.Metadata.html).
 *
 * Typically should only be used by log library creators or for testing and "shim loggers".
 * The `MetadataBuilder` can set the different parameters of a `Metadata` object, and returns
 * the created object when `build` is called.
 *
 * # Example
 *
 * ```kotlin
 * val target = "myApp"
 * val metadata = MetadataBuilder.new().level(Level.Debug).target(target).build()
 * ```
 */
public class MetadataBuilder internal constructor(
    internal var metadata: Metadata,
) {
    /**
     * Setter for [`level`](struct.Metadata.html#method.level).
     */
    public fun level(arg: Level): MetadataBuilder {
        metadata = metadata.copy(level = arg)
        return this
    }

    /**
     * Setter for [`target`](struct.Metadata.html#method.target).
     */
    public fun target(target: String): MetadataBuilder {
        metadata = metadata.copy(target = target)
        return this
    }

    /**
     * Returns a `Metadata` object.
     */
    public fun build(): Metadata = metadata.clone()

    public companion object {
        /**
         * Construct a new `MetadataBuilder`.
         *
         * The default options are:
         *
         * - `level`: `Level.Info`
         * - `target`: `""`
         */
        public fun new(): MetadataBuilder = MetadataBuilder(Metadata(Level.Info, ""))
    }
}
