// port-lint: source kv/value.rs
package io.github.kotlinmania.log.kv.value

import io.github.kotlinmania.log.kv.error.Error
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.convert.num.from
import io.github.kotlinmania.rustlang.core.convert.num.tryFrom
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI128
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI16
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI32
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI64
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI8
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroIsize
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU128
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU16
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU32
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU64
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU8
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.result.Result

// Structured values.
//
// This module defines the [Value] type and supporting APIs for
// capturing and serializing them.

/**
 * A type that can be converted into a [`Value`](struct.Value.html).
 */
public interface ToValue {
    /**
     * Perform the conversion.
     */
    public fun toValue(): Value
}

/**
 * A value in a key-value.
 *
 * Values are an anonymous bag containing some structured datum.
 *
 * # Capturing values
 *
 * There are a few ways to capture a value:
 *
 * - Using the `Value.from_ *` methods.
 * - Using the `ToValue` trait.
 * - Using the standard `From` trait.
 *
 * ## Using the `Value.from_ *` methods
 *
 * `Value` offers a few constructor methods that capture values of different kinds.
 *
 * ```kotlin
 * import log.kv.Value
 *
 * val value = Value.fromDebug(42)
 * check(null == value.toI64())
 * ```
 *
 * ## Using the `ToValue` trait
 *
 * The `ToValue` trait can be used to capture values generically.
 * It's the bound used by `Source`.
 *
 * ```kotlin
 * val value = 42.toValue()
 * check(42 == value.toI64())
 * ```
 *
 * ## Using the standard `From` trait
 *
 * Standard types that implement `ToValue` also implement `From`.
 *
 * ```kotlin
 * import log.kv.Value
 *
 * val value = Value.from(42)
 * check(42 == value.toI64())
 * ```
 *
 * # Data model
 *
 * Values can hold one of a number of types:
 *
 * - **Null:** The absence of any other meaningful value. Note that
 *   `Some(Value.null())` is not the same as `None`. The former is
 *   `null` while the latter is `undefined`. This is important to be
 *   able to tell the difference between a key-value that was logged,
 *   but its value was empty (`Some(Value.null())`) and a key-value
 *   that was never logged at all (`None`).
 * - **Strings:** `String`, `char`.
 * - **Booleans:** `Boolean`.
 * - **Integers:** `UByte`-`ULong`, `Byte`-`Long`, `NonZero *`.
 * - **Floating point numbers:** `Float`-`Double`.
 * - **Errors:** `dynamic(Error +)`.
 * - **`serde`:** Any type in `serde`s data model.
 * - **`sval`:** Any type in `sval`s data model.
 *
 * # Serialization
 *
 * Values provide a number of ways to be serialized.
 *
 * For basic types the [Value.visit] method can be used to extract the
 * underlying typed value. However, this is limited in the amount of types
 * supported (see the [VisitValue] trait methods).
 *
 * For more complex types one of the following traits can be used:
 *  * `sval.Value`, requires the `kvSval` feature.
 *  * `serde.Serialize`, requires the `kvSerde` feature.
 *
 * You don't need a visitor to serialize values through `serde` or `sval`.
 *
 * A value can always be serialized using any supported framework, regardless
 * of how it was captured. If, for example, a value was captured using its
 * `Display` implementation, it will serialize through `serde` as a string. If it was
 * captured as a struct using `serde`, it will also serialize as a struct
 * through `sval`, or can be formatted using a `Debug`-compatible representation.
 */
public open class Value(
    public var inner: Inner,
) : ToValue {
    public open fun clone(): Value = Value(inner)

    public override fun toValue(): Value = Value(inner = this.inner.clone())

    /**
     * Inspect this value using a simple visitor.
     *
     * When the `kvSerde` or `kvSval` features are enabled, you can also
     * serialize a value using its `Serialize` or `Value` implementation.
     */
    public open fun visit(visitor: VisitValue): Result<Unit, Error> = Inner.visit(this.inner, visitor)

    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
        run {
            f.append((this.inner).toString())
            Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
        }

    public open fun fmtDisplay(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
        run {
            f.append((this.inner).toString())
            Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
        }

    /**
     * Try convert this value into a `ULong`.
     */
    public open fun toU64(): ULong? = this.inner.toU64()

    /**
     * Try convert this value into a `Long`.
     */
    public open fun toI64(): Long? = this.inner.toI64()

    /**
     * Try convert this value into a `ULong`.
     */
    public open fun toU128(): U128? = this.inner.toU128()

    /**
     * Try convert this value into a `Long`.
     */
    public open fun toI128(): I128? = this.inner.toI128()

    /**
     * Try convert this value into a `Double`.
     */
    public open fun toF64(): Double? = this.inner.toF64()

    /**
     * Try convert this value into a `char`.
     */
    public open fun toChar(): Char? = this.inner.toChar()

    /**
     * Try convert this value into a `Boolean`.
     */
    public open fun toBool(): Boolean? = this.inner.toBool()

    /**
     * Try to convert this value into a borrowed string.
     */
    public open fun toBorrowedStr(): String? = this.inner.toBorrowedStr()

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        /**
         * Get a value from a type implementing `ToValue`.
         */
        public fun <T> fromAny(value: T): Value where T : ToValue = value.toValue()

        /**
         * Get a value from a type implementing `std.fmt.Debug`.
         */
        public fun <T> fromDebug(value: T): Value = Value(inner = Inner.Inner.fromDebug(value))

        /**
         * Get a value from a type implementing `std.fmt.Display`.
         */
        public fun <T> fromDisplay(value: T): Value = Value(inner = Inner.Inner.fromDisplay(value))

        /**
         * Get a value from a dynamic `std.fmt.Debug`.
         */
        public fun fromDynDebug(value: Any): Value = Value(inner = Inner.Inner.fromDynDebug(value))

        /**
         * Get a value from a dynamic `std.fmt.Display`.
         */
        public fun fromDynDisplay(value: Any): Value = Value(inner = Inner.Inner.fromDynDisplay(value))

        /**
         * Get a `null` value.
         */
        public fun nullVal(): Value = Value(inner = Inner.Inner.empty())

        /**
         * Get a value from an internal primitive.
         */
        public fun fromInner(value: Inner): Value = Value(inner = value)

        public fun from(value: String): Value = Value.fromInner(value)

        public fun from(value: Int): Value = Value.fromInner(value)

        public fun fromInt(value: Int): Value = Value.fromInner(value)

        public fun from(value: UByte): Value = Value.fromInner(value)

        public fun fromUByte(value: UByte): Value = Value.fromInner(value)

        public fun from(value: UShort): Value = Value.fromInner(value)

        public fun fromUShort(value: UShort): Value = Value.fromInner(value)

        public fun from(value: UInt): Value = Value.fromInner(value)

        public fun fromUInt(value: UInt): Value = Value.fromInner(value)

        public fun from(value: ULong): Value = Value.fromInner(value)

        public fun fromULong(value: ULong): Value = Value.fromInner(value)

        public fun from(value: U128): Value = Value.fromInner(value)

        public fun fromU128(value: U128): Value = Value.fromInner(value)

        public fun fromIntInt(value: Int): Value = Value.fromInner(value)

        public fun from(value: Byte): Value = Value.fromInner(value)

        public fun fromByte(value: Byte): Value = Value.fromInner(value)

        public fun from(value: Short): Value = Value.fromInner(value)

        public fun fromShort(value: Short): Value = Value.fromInner(value)

        public fun from(value: Long): Value = Value.fromInner(value)

        public fun fromLong(value: Long): Value = Value.fromInner(value)

        public fun from(value: I128): Value = Value.fromInner(value)

        public fun fromI128(value: I128): Value = Value.fromInner(value)

        public fun from(value: Float): Value = Value.fromInner(value)

        public fun fromFloat(value: Float): Value = Value.fromInner(value)

        public fun from(value: Double): Value = Value.fromInner(value)

        public fun fromDouble(value: Double): Value = Value.fromInner(value)

        public fun from(value: Char): Value = Value.fromInner(value)

        public fun fromChar(value: Char): Value = Value.fromInner(value)

        public fun from(value: Boolean): Value = Value.fromInner(value)

        public fun fromBoolean(value: Boolean): Value = Value.fromInner(value)

        public fun from(value: NonZeroUsize): Value = Value.from(value.get())

        public fun fromNonZeroUsize(value: NonZeroUsize): Value = Value.from(value.get())

        public fun from(value: NonZeroU8): Value = Value.from(value.get())

        public fun fromNonZeroU8(value: NonZeroU8): Value = Value.from(value.get())

        public fun from(value: NonZeroU16): Value = Value.from(value.get())

        public fun fromNonZeroU16(value: NonZeroU16): Value = Value.from(value.get())

        public fun from(value: NonZeroU32): Value = Value.from(value.get())

        public fun fromNonZeroU32(value: NonZeroU32): Value = Value.from(value.get())

        public fun from(value: NonZeroU64): Value = Value.from(value.get())

        public fun fromNonZeroU64(value: NonZeroU64): Value = Value.from(value.get())

        public fun from(value: NonZeroU128): Value = Value.from(value.get())

        public fun fromNonZeroU128(value: NonZeroU128): Value = Value.from(value.get())

        public fun from(value: NonZeroIsize): Value = Value.from(value.get())

        public fun fromNonZeroIsize(value: NonZeroIsize): Value = Value.from(value.get())

        public fun from(value: NonZeroI8): Value = Value.from(value.get())

        public fun fromNonZeroI8(value: NonZeroI8): Value = Value.from(value.get())

        public fun from(value: NonZeroI16): Value = Value.from(value.get())

        public fun fromNonZeroI16(value: NonZeroI16): Value = Value.from(value.get())

        public fun from(value: NonZeroI32): Value = Value.from(value.get())

        public fun fromNonZeroI32(value: NonZeroI32): Value = Value.from(value.get())

        public fun from(value: NonZeroI64): Value = Value.from(value.get())

        public fun fromNonZeroI64(value: NonZeroI64): Value = Value.from(value.get())

        public fun from(value: NonZeroI128): Value = Value.from(value.get())

        public fun fromNonZeroI128(value: NonZeroI128): Value = Value.from(value.get())
    }
}

public fun String.toValue(): Value = Value.from(this)

public fun Unit.toValue(): Value = Value.fromInner(Unit)

public fun <T> T?.toValue(): Value where T : ToValue =
    when (val matchVal = this!!) {
        null -> Value.fromInner(Unit)
        else -> {
            val value = matchVal
            value.toValue()
        }
    }

public fun Int.toValue(): Value = Value.from(this)

public fun UByte.toValue(): Value = Value.from(this)

public fun UShort.toValue(): Value = Value.from(this)

public fun UInt.toValue(): Value = Value.from(this)

public fun ULong.toValue(): Value = Value.from(this)

public fun U128.toValue(): Value = Value.from(this)

public fun Byte.toValue(): Value = Value.from(this)

public fun Short.toValue(): Value = Value.from(this)

public fun Long.toValue(): Value = Value.from(this)

public fun I128.toValue(): Value = Value.from(this)

public fun Float.toValue(): Value = Value.from(this)

public fun Double.toValue(): Value = Value.from(this)

public fun Char.toValueChar(): Value = Value.from(this)

public fun Boolean.toValue(): Value = Value.from(this)

public fun NonZeroUsize.toValue(): Value = Value.from(this.get())

public fun NonZeroU8.toValue(): Value = Value.from(this.get())

public fun NonZeroU16.toValue(): Value = Value.from(this.get())

public fun NonZeroU32.toValue(): Value = Value.from(this.get())

public fun NonZeroU64.toValue(): Value = Value.from(this.get())

public fun NonZeroU128.toValue(): Value = Value.from(this.get())

public fun NonZeroIsize.toValue(): Value = Value.from(this.get())

public fun NonZeroI8.toValue(): Value = Value.from(this.get())

public fun NonZeroI16.toValue(): Value = Value.from(this.get())

public fun NonZeroI32.toValue(): Value = Value.from(this.get())

public fun NonZeroI64.toValue(): Value = Value.from(this.get())

public fun NonZeroI128.toValue(): Value = Value.from(this.get())

/**
 * A visitor for a [Value].
 *
 * Also see [`Value`s documentation on serialization]. Value visitors are a simple alternative
 * to a more fully-featured serialization framework like `serde` or `sval`. A value visitor
 * can differentiate primitive types through methods like [VisitValue.visitBool] and
 * [VisitValue.visitStr], but more complex types like maps and sequences
 * will fallthrough to [VisitValue.visitAny].
 *
 * If you're trying to serialize a value to a format like JSON, you can use either `serde`
 * or `sval` directly with the value. You don't need a visitor.
 *
 * [`Value`s documentation on serialization]: Value#serialization
 */
public interface VisitValue {
    /**
     * Visit a `Value`.
     *
     * This is the only required method on `VisitValue` and acts as a fallback for any
     * more specific methods that aren't overridden.
     * The `Value` may be formatted using its `fmt.Debug` or `fmt.Display` implementation,
     * or serialized using its `sval.Value` or `serde.Serialize` implementation.
     */
    public fun visitAny(value: Value): Result<Unit, Error>

    /**
     * Visit an empty value.
     */
    public fun visitNull(): Result<Unit, Error> = this.visitAny(Value.Null())

    /**
     * Visit an unsigned integer.
     */
    public fun visitU64(value: ULong): Result<Unit, Error> = this.visitAny(Value.from(value))

    /**
     * Visit a signed integer.
     */
    public fun visitI64(value: Long): Result<Unit, Error> = this.visitAny(Value.from(value))

    /**
     * Visit a big unsigned integer.
     */
    public fun visitU128(value: U128): Result<Unit, Error> = this.visitAny(Value.from((value)))

    /**
     * Visit a big signed integer.
     */
    public fun visitI128(value: I128): Result<Unit, Error> = this.visitAny(Value.from((value)))

    /**
     * Visit a floating point.
     */
    public fun visitF64(value: Double): Result<Unit, Error> = this.visitAny(Value.from(value))

    /**
     * Visit a boolean.
     */
    public fun visitBool(value: Boolean): Result<Unit, Error> = this.visitAny(Value.from(value))

    /**
     * Visit a string.
     */
    public fun visitStr(value: String): Result<Unit, Error> = this.visitAny(value)

    /**
     * Visit a string.
     */
    public fun visitBorrowedStr(value: String): Result<Unit, Error> = this.visitStr(value)

    /**
     * Visit a Unicode character.
     */
    public fun visitChar(value: Char): Result<Unit, Error> {
        val b = MutableList(4) { 0 }
        return this.visitStr(value.encodeUtf8(b))
    }
}

public sealed class Inner {
    public data object None : Inner()
    public data class Bool(
        public var value: Boolean,
    ) : Inner()
    public data class Str(
        public var value: String,
    ) : Inner()
    public data class Char(
        public var value: kotlin.Char,
    ) : Inner()
    public data class I64(
        public var value: Long,
    ) : Inner()
    public data class U64(
        public var value: ULong,
    ) : Inner()
    public data class F64(
        public var value: Double,
    ) : Inner()
    public data class I128(
        public var value: I128,
    ) : Inner()
    public data class U128(
        public var value: U128,
    ) : Inner()
    public data class Debug(
        public var value: Any,
    ) : Inner()
    public data class Display(
        public var value: Any,
    ) : Inner()

    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
        when (this) {
            Inner.None -> run {
                f.append((null).toString())
                Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
            }
            is Inner.Bool -> {
                val (v) = this
                run {
                    f.append((v).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.Str -> {
                val (v1) = this
                run {
                    f.append(v1)
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.Char -> {
                val (v2) = this
                run {
                    f.append((v2).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.I64 -> {
                val (v3) = this
                run {
                    f.append((v3).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.U64 -> {
                val (v4) = this
                run {
                    f.append((v4).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.F64 -> {
                val (v5) = this
                run {
                    f.append((v5).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.I128 -> {
                val (v6) = this
                run {
                    f.append((v6).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.U128 -> {
                val (v7) = this
                run {
                    f.append((v7).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.Debug -> {
                val (v8) = this
                run {
                    f.append((v8).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.Display -> {
                val (v9) = this
                run {
                    f.append((v9).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
        }

    public open fun fmtDisplay(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
        when (this) {
            Inner.None -> run {
                f.append((null).toString())
                Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
            }
            is Inner.Bool -> {
                val (v) = this
                run {
                    f.append((v).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.Str -> {
                val (v1) = this
                run {
                    f.append(v1)
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.Char -> {
                val (v2) = this
                run {
                    f.append((v2).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.I64 -> {
                val (v3) = this
                run {
                    f.append((v3).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.U64 -> {
                val (v4) = this
                run {
                    f.append((v4).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.F64 -> {
                val (v5) = this
                run {
                    f.append((v5).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.I128 -> {
                val (v6) = this
                run {
                    f.append((v6).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.U128 -> {
                val (v7) = this
                run {
                    f.append((v7).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.Debug -> {
                val (v8) = this
                run {
                    f.append((v8).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            is Inner.Display -> {
                val (v9) = this
                run {
                    f.append((v9).toString())
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
        }

    public open fun toBool(): Boolean? =
        when (this) {
            is Inner.Bool -> {
                val (v) = this
                v
            }
            else -> null
        }

    public open fun toChar(): kotlin.Char? =
        when (this) {
            is Inner.Char -> {
                val (v) = this
                v
            }
            else -> null
        }

    public open fun toF64(): Double? {
        return when (this) {
            is Inner.F64 -> {
                val (v) = this
                v
            }
            is Inner.I64 -> {
                val (v1) = this
                val v2: Int = (Int.tryFrom(v1).ok() ?: return null)
                v2.tryInto().ok()
            }
            is Inner.U64 -> {
                val (v3) = this
                val v4: UInt = (UInt.tryFrom(v3).ok() ?: return null)
                v4.tryInto().ok()
            }
            is Inner.I128 -> {
                val (v5) = this
                val v6: Int = (Int.tryFrom(v5).ok() ?: return null)
                v6.tryInto().ok()
            }
            is Inner.U128 -> {
                val (v7) = this
                val v8: UInt = (UInt.tryFrom(v7).ok() ?: return null)
                v8.tryInto().ok()
            }
            else -> null
        }
    }

    public open fun toI64(): Long? =
        when (this) {
            is Inner.I64 -> {
                val (v) = this
                v
            }
            is Inner.U64 -> {
                val (v1) = this
                Long.tryFrom(v1).ok()
            }
            is Inner.I128 -> {
                val (v2) = this
                Long.tryFrom(v2).ok()
            }
            is Inner.U128 -> {
                val (v3) = this
                Long.tryFrom(v3).ok()
            }
            else -> null
        }

    public open fun toU64(): ULong? =
        when (this) {
            is Inner.U64 -> {
                val (v) = this
                v
            }
            is Inner.I64 -> {
                val (v1) = this
                ULong.tryFrom(v1).ok()
            }
            is Inner.I128 -> {
                val (v2) = this
                ULong.tryFrom(v2).ok()
            }
            is Inner.U128 -> {
                val (v3) = this
                ULong.tryFrom(v3).ok()
            }
            else -> null
        }

    public open fun toU128(): U128? =
        when (this) {
            is Inner.U128 -> {
                val (v) = this
                v
            }
            is Inner.I64 -> {
                val (v1) = this
                U128.tryFrom(v1).ok()
            }
            is Inner.U64 -> {
                val (v2) = this
                Result.Ok<U128, kotlin.Nothing>(U128.from(v2)).ok()
            }
            is Inner.I128 -> {
                val (v3) = this
                U128.tryFrom(v3).ok()
            }
            else -> null
        }

    public open fun toI128(): I128? =
        when (this) {
            is Inner.I128 -> {
                val (v) = this
                v
            }
            is Inner.I64 -> {
                val (v1) = this
                Result.Ok<I128, kotlin.Nothing>(I128.from(v1)).ok()
            }
            is Inner.U64 -> {
                val (v2) = this
                Result.Ok<I128, kotlin.Nothing>(I128.from(v2)).ok()
            }
            is Inner.U128 -> {
                val (v3) = this
                I128.tryFrom(v3).ok()
            }
            else -> null
        }

    public open fun toBorrowedStr(): String? =
        when (this) {
            is Inner.Str -> {
                val (v) = this
                v
            }
            else -> null
        }

    final override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public fun from(arg0: Unit): Inner = Inner.None

        public fun from(v: Boolean): Inner = Inner.Bool(v)

        public fun from(v: kotlin.Char): Inner = Inner.Char(v)

        public fun from(v: Float): Inner = Inner.F64(v.toDouble())

        public fun from(v: Double): Inner = Inner.F64(v)

        public fun from(v: Byte): Inner = Inner.I64(v.toLong())

        public fun from(v: Short): Inner = Inner.I64(v.toLong())

        public fun from(v: Int): Inner = Inner.I64(v.toLong())

        public fun from(v: Long): Inner = Inner.I64(v)

        public fun fromInt(v: Int): Inner = Inner.I64(v.toLong())

        public fun from(v: UByte): Inner = Inner.U64(v.toULong())

        public fun from(v: UShort): Inner = Inner.U64(v.toULong())

        public fun from(v: UInt): Inner = Inner.U64(v.toULong())

        public fun from(v: ULong): Inner = Inner.U64(v)

        public fun fromIntInt(v: Int): Inner = Inner.U64(v.toULong())

        public fun from(v: I128): Inner = Inner.I128(v)

        public fun from(v: U128): Inner = Inner.U128(v)

        public fun from(v: String): Inner = Inner.Str(v)

        public fun <T> fromDebug(value: T): Inner = Inner.Debug(value)

        public fun <T> fromDisplay(value: T): Inner = Inner.Display(value)

        public fun fromDynDebug(value: Any): Inner = Inner.Debug(value)

        public fun fromDynDisplay(value: Any): Inner = Inner.Display(value)

        public fun empty(): Inner = Inner.None
    }
}

public fun visit(inner: Inner, visitor: VisitValue): Result<Unit, Error> =
    when (inner) {
        Inner.None -> visitor.visitNull()
        is Inner.Bool -> {
            val (v) = inner
            visitor.visitBool(v)
        }
        is Inner.Str -> {
            val (v1) = inner
            visitor.visitBorrowedStr(v1)
        }
        is Inner.Char -> {
            val (v2) = inner
            visitor.visitChar(v2)
        }
        is Inner.I64 -> {
            val (v3) = inner
            visitor.visitI64(v3)
        }
        is Inner.U64 -> {
            val (v4) = inner
            visitor.visitU64(v4)
        }
        is Inner.F64 -> {
            val (v5) = inner
            visitor.visitF64(v5)
        }
        is Inner.I128 -> {
            val (v6) = inner
            visitor.visitI128(v6)
        }
        is Inner.U128 -> {
            val (v7) = inner
            visitor.visitU128(v7)
        }
        is Inner.Debug -> {
            val (v8) = inner
            visitor.visitAny(Value.fromDynDebug(v8))
        }
        is Inner.Display -> {
            val (v9) = inner
            visitor.visitAny(Value.fromDynDisplay(v9))
        }
    }
