// port-lint: source lib.rs
package io.github.kotlinmania.log

/**
 * Metadata about a log message.
 */
public data class Metadata(
    internal val level: Level,
    internal val target: String,
) {
    public companion object {
        /**
         * Returns a new builder.
         */
        public fun builder(): MetadataBuilder = MetadataBuilder.new()
    }

    /**
     * The verbosity level of the message.
     */
    public fun level(): Level = level

    /**
     * The name of the target of the directive.
     */
    public fun target(): String = target

    public fun toBuilder(): MetadataBuilder = MetadataBuilder(metadata = this)
}

/**
 * Builder for [Metadata].
 */
public class MetadataBuilder internal constructor(
    internal val metadata: Metadata,
) {
    public companion object {
        /**
         * Construct a new [MetadataBuilder].
         *
         * The default options are:
         *
         * - level: [Level.Info]
         * - target: ""
         */
        public fun new(): MetadataBuilder =
            MetadataBuilder(
                metadata =
                    Metadata(
                        level = Level.Info,
                        target = "",
                    ),
            )
    }

    /**
     * Setter for [Metadata.level].
     */
    public fun level(arg: Level): MetadataBuilder = MetadataBuilder(metadata.copy(level = arg))

    /**
     * Setter for [Metadata.target].
     */
    public fun target(target: String): MetadataBuilder = MetadataBuilder(metadata.copy(target = target))

    /**
     * Returns a [Metadata] object.
     */
    public fun build(): Metadata = metadata
}