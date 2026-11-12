package io.github.kotlinmania.log

import io.github.kotlinmania.log.kv.Source
import io.github.kotlinmania.log.kv.asSource

/**
 * Builder for [`Record`](struct.Record.html).
 *
 * Typically should only be used by log library creators or for testing and "shim loggers".
 * The `RecordBuilder` can set the different parameters of `Record` object, and returns
 * the created object when `build` is called.
 *
 * # Examples
 *
 * ```kotlin
 * val record = Record.builder().args(formatArgs("Error!")).level(Level.Error).target("myApp").file("server.rs").line(144u).modulePath("server").build()
 * ```
 *
 * Alternatively, use [`MetadataBuilder`](struct.MetadataBuilder.html):
 *
 * ```kotlin
 * val errorMetadata = MetadataBuilder.new().target("myApp").level(Level.Error).build()
 * val record = Record.builder().metadata(errorMetadata).args(formatArgs("Error!")).line(433u).file("app.rs").modulePath("server").build()
 * ```
 */
public class RecordBuilder internal constructor(
    internal val record: Record,
) {
    /**
     * Set [`args`](struct.Record.html#method.args).
     */
    public fun args(args: Arguments): RecordBuilder {
        record.args = args
        return this
    }

    /**
     * Set [`metadata`](struct.Record.html#method.metadata). Construct a `Metadata` object with [`MetadataBuilder`](struct.MetadataBuilder.html).
     */
    public fun metadata(metadata: Metadata): RecordBuilder {
        record.metadata = metadata
        return this
    }

    /**
     * Set [`Metadata.level`](struct.Metadata.html#method.level).
     */
    public fun level(level: Level): RecordBuilder {
        record.metadata = record.metadata.copy(level = level)
        return this
    }

    /**
     * Set [`Metadata.target`](struct.Metadata.html#method.target)
     */
    public fun target(target: String): RecordBuilder {
        record.metadata = record.metadata.copy(target = target)
        return this
    }

    /**
     * Set [`modulePath`](struct.Record.html#method.modulePath)
     */
    public fun modulePath(path: String?): RecordBuilder {
        record.modulePath = path?.let(MaybeStaticStr::Borrowed)
        return this
    }

    /**
     * Set [`modulePath`](struct.Record.html#method.modulePath) to a `static` string
     */
    public fun modulePathStatic(path: String?): RecordBuilder {
        record.modulePath = path?.let(MaybeStaticStr::Static)
        return this
    }

    /**
     * Set [`file`](struct.Record.html#method.file)
     */
    public fun file(file: String?): RecordBuilder {
        record.file = file?.let(MaybeStaticStr::Borrowed)
        return this
    }

    /**
     * Set [`file`](struct.Record.html#method.file) to a `static` string.
     */
    public fun fileStatic(file: String?): RecordBuilder {
        record.file = file?.let(MaybeStaticStr::Static)
        return this
    }

    /**
     * Set [`line`](struct.Record.html#method.line)
     */
    public fun line(line: UInt?): RecordBuilder {
        record.line = line
        return this
    }

    /**
     * Set [`keyValues`](struct.Record.html#method.keyValues)
     */
    public fun keyValues(kvs: Source): RecordBuilder {
        record.keyValues = kvs
        return this
    }

    /**
     * Invoke the builder and return a `Record`
     */
    public fun build(): Record = record.clone()

    public companion object {
        /**
         * Construct new `RecordBuilder`.
         *
         * The default options are:
         *
         * - `args`: [formatArgs]
         * - `metadata`: [MetadataBuilder.build]
         * - `modulePath`: `null`
         * - `file`: `null`
         * - `line`: `null`
         *
         * [formatArgs]: https://doc.rust-lang.org/std/macro.format_args.html
         * [MetadataBuilder.build]: struct.MetadataBuilder.html#method.build
         */
        public fun new(): RecordBuilder =
            RecordBuilder(
                Record(
                    metadata = Metadata.builder().build(),
                    args = Arguments("", emptyList()),
                    modulePath = null,
                    file = null,
                    line = null,
                    keyValues = null.asSource<Source>(),
                ),
            )
    }
}
