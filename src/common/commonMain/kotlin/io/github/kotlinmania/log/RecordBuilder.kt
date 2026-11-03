// port-lint: source lib.rs
package io.github.kotlinmania.log

import io.github.kotlinmania.log.kv.Source

/**
 * Builder for [Record].
 */
public class RecordBuilder internal constructor(
    internal val record: Record,
) {
    public companion object {
        /**
         * Construct new [RecordBuilder].
         */
        public fun new(): RecordBuilder =
            RecordBuilder(
                record =
                    Record(
                        args = Arguments("", emptyList()),
                        metadata = Metadata.builder().build(),
                        modulePath = null,
                        file = null,
                        line = null,
                        keyValues = null,
                    ),
            )
    }

    /**
     * Set args.
     */
    public fun args(args: Arguments): RecordBuilder = RecordBuilder(record.copy(args = args))

    /**
     * Set metadata.
     */
    public fun metadata(metadata: Metadata): RecordBuilder = RecordBuilder(record.copy(metadata = metadata))

    /**
     * Set level.
     */
    public fun level(level: Level): RecordBuilder =
        RecordBuilder(
            record.copy(
                metadata =
                    record
                        .metadata()
                        .toBuilder()
                        .level(level)
                        .build(),
            ),
        )

    /**
     * Set target.
     */
    public fun target(target: String): RecordBuilder =
        RecordBuilder(
            record.copy(
                metadata =
                    record
                        .metadata()
                        .toBuilder()
                        .target(target)
                        .build(),
            ),
        )

    /**
     * Set modulePath.
     */
    public fun modulePath(path: String?): RecordBuilder = RecordBuilder(record.copy(modulePath = path))

    /**
     * Set modulePath to a static string.
     */
    public fun modulePathStatic(path: String?): RecordBuilder = modulePath(path)

    /**
     * Set file.
     */
    public fun file(file: String?): RecordBuilder = RecordBuilder(record.copy(file = file))

    /**
     * Set file to a static string.
     */
    public fun fileStatic(file: String?): RecordBuilder = file(file)

    /**
     * Set line.
     */
    public fun line(line: Int?): RecordBuilder = RecordBuilder(record.copy(line = line))

    /**
     * Set keyValues.
     */
    public fun keyValues(kvs: Source?): RecordBuilder = RecordBuilder(record.copy(keyValues = kvs))

    /**
     * Invoke the builder and return a [Record].
     */
    public fun build(): Record = record
}