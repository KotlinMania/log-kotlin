package io.github.kotlinmania.log

import io.github.kotlinmania.log.kv.Source

/**
 * The "payload" of a log message.
 *
 * # Use
 *
 * `Record` structures are passed as parameters to the [`log`][method.log]
 * method of the [Log] interface. Logger implementors manipulate these
 * structures in order to display log messages. `Record`s are automatically
 * created by the [log] macro and so are not seen by log users.
 *
 * Note that the [level] and [target] accessors are equivalent to
 * `metadata().level()` and `metadata().target()` respectively.
 * These methods are provided as a convenience for users of this structure.
 *
 * # Example
 *
 * The following example shows a simple logger that displays the level,
 * module path, and message of any `Record` that is passed to it.
 *
 * ```kotlin
 * class SimpleLogger : Log {
 *     override fun enabled(metadata: Metadata): Boolean {
 *         return true
 *     }
 *
 *     override fun log(record: Record) {
 *         if (!this.enabled(record.metadata())) {
 *             return
 *         }
 *         println("${record.level()}:${record.target()} -- ${record.args()}")
 *     }
 *
 *     override fun flush() {}
 * }
 * ```
 *
 * [method.log]: interface.Log.html#tymethod.log
 * [Log]: interface.Log.html
 * [log]: macro.log.html
 * [level]: struct.Record.html#method.level
 * [target]: struct.Record.html#method.target
 */
public class Record internal constructor(
    internal var metadata: Metadata,
    internal var args: Arguments,
    internal var modulePath: MaybeStaticStr?,
    internal var file: MaybeStaticStr?,
    internal var line: UInt?,
    internal var keyValues: Source,
) {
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
    public fun modulePath(): String? = modulePath?.get()

    /**
     * The module path of the message, if it is a `static` string.
     */
    public fun modulePathStatic(): String? = (modulePath as? MaybeStaticStr.Static)?.value

    /**
     * The source file containing the message.
     */
    public fun file(): String? = file?.get()

    /**
     * The source file containing the message, if it is a `static` string.
     */
    public fun fileStatic(): String? = (file as? MaybeStaticStr.Static)?.value

    /**
     * The line containing the message.
     */
    public fun line(): UInt? = line

    /**
     * The structured key-value pairs associated with the message.
     */
    public fun keyValues(): Source = keyValues

    /**
     * Create a new [`RecordBuilder`](struct.RecordBuilder.html) based on this record.
     */
    public fun toBuilder(): RecordBuilder = RecordBuilder(clone())

    public fun clone(): Record =
        Record(
            metadata = metadata.clone(),
            args = args,
            modulePath = modulePath,
            file = file,
            line = line,
            keyValues = keyValues,
        )

    public companion object {
        /**
         * Returns a new builder.
         */
        public fun builder(): RecordBuilder = RecordBuilder.new()
    }
}
