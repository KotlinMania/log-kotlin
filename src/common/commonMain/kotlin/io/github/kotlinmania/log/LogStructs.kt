package io.github.kotlinmania.log

import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.fmt.Arguments
import io.github.kotlinmania.rustlang.core.fmt.fmt
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.result.Result

/**
 * The "payload" of a log message.
 *
 * # Use
 *
 * `Record` structures are passed as parameters to the [`log`][method.log]
 * method of the [Log] trait. Logger implementors manipulate these
 * structures in order to display log messages. `Record`s are automatically
 * created by the [log] macro and so are not seen by log users.
 *
 * Note that the [level] and [target] accessors are equivalent to
 * `self.metadata().level()` and `self.metadata().target()` respectively.
 * These methods are provided as a convenience for users of this structure.
 *
 * # Example
 *
 * The following example shows a simple logger that displays the level,
 * module path, and message of any `Record` that is passed to it.
 *
 * ```kotlin
 * open class SimpleLogger : Log {
 *     public override fun enabled(metadata: Metadata): Boolean {
 *         return true
 *     }
 *
 *     public override fun log(record: Record) {
 *         if (!this.enabled(record.metadata())) {
 *             return
 *         }
 *         println("${record.level()}:${record.target()} -- ${record.args()}")
 *     }
 *
 *     public override fun flush() {}
 * }
 * ```
 *
 * [method.log]: trait.Log.html#tymethod.log
 * [Log]: trait.Log.html
 * [log]: macro.log.html
 * [level]: struct.Record.html#method.level
 * [target]: struct.Record.html#method.target
 */
public open class Record(
    internal var metadata: Metadata,
    internal var args: Arguments,
    internal var modulePath: MaybeStaticStr?,
    internal var file: MaybeStaticStr?,
    internal var line: UInt?,
) {
    public open fun clone(): Record = Record(metadata, args, modulePath, file, line)

    override fun toString(): String = "Record(metadata=$metadata, args=$args, modulePath=$modulePath, file=$file, line=$line)"

    /**
     * The message body.
     */
    public open fun args(): Arguments = this.args

    /**
     * Metadata about the log directive.
     */
    public open fun metadata(): Metadata = this.metadata

    /**
     * The verbosity level of the message.
     */
    public open fun level(): Level = this.metadata.level()

    /**
     * The name of the target of the directive.
     */
    public open fun target(): String = this.metadata.target()

    /**
     * The module path of the message.
     */
    public open fun modulePath(): String? = this.modulePath?.let({ s -> s.get() })

    /**
     * The module path of the message, if it is a `static` string.
     */
    public open fun modulePathStatic(): String? =
        when (val matchVal = this.modulePath) {
            is MaybeStaticStr.Static -> {
                val (s) = matchVal
                s
            }
            else -> null
        }

    /**
     * The source file containing the message.
     */
    public open fun file(): String? = this.file?.let({ s -> s.get() })

    /**
     * The source file containing the message, if it is a `static` string.
     */
    public open fun fileStatic(): String? =
        when (val matchVal = this.file) {
            is MaybeStaticStr.Static -> {
                val (s) = matchVal
                s
            }
            else -> null
        }

    /**
     * The line containing the message.
     */
    public open fun line(): UInt? = this.line

    public companion object {
        /**
         * Returns a new builder.
         */
        public fun builder(): RecordBuilder = RecordBuilder.new()
    }
}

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
 * import io.github.kotlinmania.rustlang.std.fmt.Arguments
 *
 * val record = Record.builder().args(Arguments.fromStr("Error!")).level(Level.Error).target("myApp").file("server.rs").line(144u).modulePath("server").build()
 * ```
 *
 * Alternatively, use [`MetadataBuilder`](struct.MetadataBuilder.html):
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.std.fmt.Arguments
 *
 * val errorMetadata = MetadataBuilder.new().target("myApp").level(Level.Error).build()
 * val record = Record.builder().metadata(errorMetadata).args(Arguments.fromStr("Error!")).line(433u).file("app.rs").modulePath("server").build()
 * ```
 */
public open class RecordBuilder(
    public var record: Record,
) {
    override fun toString(): String = "RecordBuilder(record=$record)"

    /**
     * Set [`args`](struct.Record.html#method.args).
     */
    public open fun args(args: Arguments): RecordBuilder {
        this.record.args = args
        return this
    }

    /**
     * Set [`metadata`](struct.Record.html#method.metadata). Construct a `Metadata` object with [`MetadataBuilder`](struct.MetadataBuilder.html).
     */
    public open fun metadata(metadata: Metadata): RecordBuilder {
        this.record.metadata = metadata
        return this
    }

    /**
     * Set [`Metadata.level`](struct.Metadata.html#method.level).
     */
    public open fun level(level: Level): RecordBuilder {
        this.record.metadata.level = level
        return this
    }

    /**
     * Set [`Metadata.target`](struct.Metadata.html#method.target)
     */
    public open fun target(target: String): RecordBuilder {
        this.record.metadata.target = target
        return this
    }

    /**
     * Set [`modulePath`](struct.Record.html#method.modulePath)
     */
    public open fun modulePath(path: String?): RecordBuilder {
        this.record.modulePath = path?.let({ MaybeStaticStr.Borrowed(it) })
        return this
    }

    /**
     * Set [`modulePath`](struct.Record.html#method.modulePath) to a `static` string
     */
    public open fun modulePathStatic(path: String?): RecordBuilder {
        this.record.modulePath = path?.let({ MaybeStaticStr.Static(it) })
        return this
    }

    /**
     * Set [`file`](struct.Record.html#method.file)
     */
    public open fun file(file: String?): RecordBuilder {
        this.record.file = file?.let({ MaybeStaticStr.Borrowed(it) })
        return this
    }

    /**
     * Set [`file`](struct.Record.html#method.file) to a `static` string.
     */
    public open fun fileStatic(file: String?): RecordBuilder {
        this.record.file = file?.let({ MaybeStaticStr.Static(it) })
        return this
    }

    /**
     * Set [`line`](struct.Record.html#method.line)
     */
    public open fun line(line: UInt?): RecordBuilder {
        this.record.line = line
        return this
    }

    /**
     * Invoke the builder and return a `Record`
     */
    public open fun build(): Record = this.record.clone()

    public companion object {
        /**
         * Construct new `RecordBuilder`.
         *
         * The default options are:
         *
         * - `args`: [formatArgs]
         * - `metadata`: [Metadata.builder.build]
         * - `modulePath`: `None`
         * - `file`: `None`
         * - `line`: `None`
         *
         * [formatArgs]: https://doc.rust-lang.org/std/macro.formatArgs.html
         * [Metadata.builder.build]: struct.MetadataBuilder.html#method.build
         */
        public fun new(): RecordBuilder = RecordBuilder(record = Record(args = Arguments.fromStr(""), metadata = Metadata.builder().build(), modulePath = null, file = null, line = null))

        public fun default(): RecordBuilder = RecordBuilder.new()
    }
}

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
 * Users should use the `logEnabled` macro in their code to avoid
 * constructing expensive log messages.
 *
 * # Examples
 *
 * ```kotlin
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
 * ```
 */
public open class Metadata(
    internal var level: Level,
    internal var target: String,
) {
    public open fun clone(): Metadata = Metadata(level, target)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Metadata) return false
        if (this.level != other.level) return false
        if (this.target != other.target) return false
        return true
    }

    override fun hashCode(): Int {
        var result = this.level.hashCode()
        result = 31 * result + this.target.hashCode()
        return result
    }

    override fun toString(): String = "Metadata(level=$level, target=$target)"

    /**
     * The verbosity level of the message.
     */
    public open fun level(): Level = this.level

    /**
     * The name of the target of the directive.
     */
    public open fun target(): String = this.target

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
public open class MetadataBuilder(
    public var metadata: Metadata,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is MetadataBuilder) return false
        if (this.metadata != other.metadata) return false
        return true
    }

    override fun hashCode(): Int = this.metadata.hashCode()

    override fun toString(): String = "MetadataBuilder(metadata=$metadata)"

    /**
     * Setter for [`level`](struct.Metadata.html#method.level).
     */
    public open fun level(arg: Level): MetadataBuilder {
        this.metadata.level = arg
        return this
    }

    /**
     * Setter for [`target`](struct.Metadata.html#method.target).
     */
    public open fun target(target: String): MetadataBuilder {
        this.metadata.target = target
        return this
    }

    /**
     * Returns a `Metadata` object.
     */
    public open fun build(): Metadata = this.metadata.clone()

    public companion object {
        /**
         * Construct a new `MetadataBuilder`.
         *
         * The default options are:
         *
         * - `level`: `Level.Info`
         * - `target`: `""`
         */
        public fun new(): MetadataBuilder = MetadataBuilder(metadata = Metadata(level = Level.Info, target = ""))

        public fun default(): MetadataBuilder = MetadataBuilder.new()
    }
}

/**
 * A dummy initial value for LOGGER.
 */
public open class NopLogger : Log {
    public override fun enabled(metadata: Metadata): Boolean = false

    public override fun log(record: Record) {}

    public override fun flush() {}

    public companion object {
        public fun typeLayout(): TypeLayout<NopLogger> =
            object : TypeLayout<NopLogger> {
                override val alignBytes: Long = 1L
                override val sizeBytes: Long = 0L
                override fun readNative(addr: Long): NopLogger =
                    NopLogger()
                override fun writeNative(addr: Long, value: NopLogger) {
                }
                override fun readBytes(buf: ByteArray, offset: Int): NopLogger =
                    NopLogger()
                override fun writeBytes(buf: ByteArray, offset: Int, value: NopLogger) {
                }
            }
    }
}

/**
 * The type returned by [setLogger] if [setLogger] has already been called.
 *
 * [setLogger]: fn.setLogger.html
 */
public open class SetLoggerError(
    public var value: Unit,
) {
    public var field0: Unit
        get() = value
        set(v) {
            value = v
        }

    public open fun fmt(fmt: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { fmt.append(SET_LOGGER_ERROR); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public fun typeLayout(): TypeLayout<SetLoggerError> =
            object : TypeLayout<SetLoggerError> {
                override val alignBytes: Long = 1L
                override val sizeBytes: Long = 0L
                override fun readNative(addr: Long): SetLoggerError =
                    SetLoggerError(
                        (PrimitiveLayouts.UNIT).readNative(addr),
                    )
                override fun writeNative(addr: Long, value: SetLoggerError) {
                    (PrimitiveLayouts.UNIT).writeNative(addr, value.value)
                }
                override fun readBytes(buf: ByteArray, offset: Int): SetLoggerError =
                    SetLoggerError(
                        (PrimitiveLayouts.UNIT).readBytes(buf, offset),
                    )
                override fun writeBytes(buf: ByteArray, offset: Int, value: SetLoggerError) {
                    (PrimitiveLayouts.UNIT).writeBytes(buf, offset, value.value)
                }
            }
    }
}

/**
 * The type returned by [fromStr] when the string doesn't match any of the log levels.
 *
 * [fromStr]: https://doc.rust-lang.org/std/str/trait.FromStr.html#tymethod.fromStr
 */
public open class ParseLevelError(
    public var value: Unit,
) {
    public var field0: Unit
        get() = value
        set(v) {
            value = v
        }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ParseLevelError) return false
        if (this.value != other.value) return false
        return true
    }

    override fun hashCode(): Int = this.value.hashCode()

    public open fun fmt(fmt: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { fmt.append(LEVEL_PARSE_ERROR); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public fun typeLayout(): TypeLayout<ParseLevelError> =
            object : TypeLayout<ParseLevelError> {
                override val alignBytes: Long = 1L
                override val sizeBytes: Long = 0L
                override fun readNative(addr: Long): ParseLevelError =
                    ParseLevelError(
                        (PrimitiveLayouts.UNIT).readNative(addr),
                    )
                override fun writeNative(addr: Long, value: ParseLevelError) {
                    (PrimitiveLayouts.UNIT).writeNative(addr, value.value)
                }
                override fun readBytes(buf: ByteArray, offset: Int): ParseLevelError =
                    ParseLevelError(
                        (PrimitiveLayouts.UNIT).readBytes(buf, offset),
                    )
                override fun writeBytes(buf: ByteArray, offset: Int, value: ParseLevelError) {
                    (PrimitiveLayouts.UNIT).writeBytes(buf, offset, value.value)
                }
            }
    }
}
