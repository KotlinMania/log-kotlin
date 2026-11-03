// port-lint: source lib.rs
package io.github.kotlinmania.log

import io.github.kotlinmania.log.kv.Source

/**
 * The "payload" of a log message.
 */
public data class Record(
    private val metadata: Metadata,
    private val args: Arguments,
    private val modulePath: String?,
    private val file: String?,
    private val line: Int?,
    private val keyValues: Source?,
) {
    public companion object {
        /**
         * Returns a new builder.
         */
        public fun builder(): RecordBuilder = RecordBuilder.new()
    }

    /**
     * The message body.
     */
    public fun args(): Arguments = args

    /**
     * Metadata about the log directive.
     */
    public fun metadata(): Metadata = metadata

    /**
     * The verbosity level of the message.
     */
    public fun level(): Level = metadata.level()

    /**
     * The name of the target of the directive.
     */
    public fun target(): String = metadata.target()

    /**
     * The module path of the message.
     */
    public fun modulePath(): String? = modulePath

    /**
     * The source file containing the message.
     */
    public fun file(): String? = file

    /**
     * The line containing the message.
     */
    public fun line(): Int? = line

    /**
     * The structured key-value pairs associated with the message.
     */
    public fun keyValues(): Source =
        keyValues ?: Source { Result.success(Unit) }

    /**
     * Create a new [RecordBuilder] based on this record.
     */
    public fun toBuilder(): RecordBuilder =
        RecordBuilder(
            record =
                Record(
                    metadata = metadata,
                    args = args,
                    modulePath = modulePath,
                    file = file,
                    line = line,
                    keyValues = keyValues,
                ),
        )
}