// port-lint: tests kv/value.rs
package io.github.kotlinmania.log.kv.value

import io.github.kotlinmania.log.kv.error.Error
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI16
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI32
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI64
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI8
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroIsize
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

public fun Value.toToken(): Token = this.inner.toTestToken()

internal fun unsigned(): Iterator<Value> = Vec.from(listOf(Value.from(8u.toUByte()), Value.from(16u.toUShort()), Value.from(32u), Value.from(64uL), Value.from(1), Value.from(NonZeroU8.new(8u.toUByte()).unwrap()), Value.from(NonZeroU16.new(16u.toUShort()).unwrap()), Value.from(NonZeroU32.new(32u).unwrap()), Value.from(NonZeroU64.new(64uL).unwrap()), Value.from(NonZeroUsize.new(1).unwrap()))).intoIter()

internal fun signed(): Iterator<Value> = Vec.from(listOf(Value.from(-8), Value.from(-16), Value.from(-32), Value.from(-64L), Value.from(-1), Value.from(NonZeroI8.new((-8).toByte()).unwrap()), Value.from(NonZeroI16.new((-16).toShort()).unwrap()), Value.from(NonZeroI32.new(-32).unwrap()), Value.from(NonZeroI64.new(-64L).unwrap()), Value.from(NonZeroIsize.new(-1).unwrap()))).intoIter()

internal fun float(): Iterator<Value> = Vec.from(listOf(Value.from(32.32f), Value.from(64.64))).intoIter()

internal fun bool(): Iterator<Value> = Vec.from(listOf(Value.from(true), Value.from(false))).intoIter()

internal fun str(): Iterator<Value> = Vec.from(listOf(Value.from("a string"), Value.from("a loong string"))).intoIter()

internal fun char(): Iterator<Value> = Vec.from(listOf(Value.from('a'), Value.from('\u26f0'))).intoIter()

public class ValueInlineTests {
    @kotlin.test.Test
    public fun testToValueDisplay() {
        check(42uL.toValue().toString() == "42")
        check(42L.toValue().toString() == "42")
        check(42.01.toValue().toString() == "42.01")
        check(true.toValue().toString() == "true")
        check('a'.toValue().toString() == "a")
        check("a loong string".toValue().toString() == "a loong string")
        check(true.toValue().toString() == "true")
        check(Unit.toValue().toString() == "None")
        check(null.toValue().toString() == "None")
    }

    @kotlin.test.Test
    public fun testToValueStructured() {
        check(42uL.toValue().toToken() == Inner.Token.U64(42uL))
        check(42L.toValue().toToken() == Inner.Token.I64(42L))
        check(42.01.toValue().toToken() == Inner.Token.F64(42.01))
        check(true.toValue().toToken() == Inner.Token.Bool(true))
        check('a'.toValue().toToken() == Inner.Token.Char('a'))
        check("a loong string".toValue().toToken() == Inner.Token.Str("a loong string"))
        check(true.toValue().toToken() == Inner.Token.Bool(true))
        check(Unit.toValue().toToken() == Inner.Token.None)
        check(null.toValue().toToken() == Inner.Token.None)
    }

    @kotlin.test.Test
    public fun testToNumber() {
        for (v in unsigned()) {
            check(v.toU64() != null)
            check(v.toI64() != null)
        }
        for (v1 in signed()) {
            check(v1.toI64() != null)
        }
        for (v2 in unsigned().chain(signed()).chain(float())) {
            check(v2.toF64() != null)
        }
        for (v3 in bool().chain(str()).chain(char())) {
            check(v3.toU64() == null)
            check(v3.toI64() == null)
            check(v3.toF64() == null)
        }
    }

    @kotlin.test.Test
    public fun testToFloat() {
        // Only integers from i32.Min..=u32.Max can be converted into floats
        check(Value.from(Int.MIN_VALUE).toF64() != null)
        check(Value.from(UInt.MAX_VALUE).toF64() != null)
        check(Value.from((Int.MIN_VALUE.toLong()) - 1L).toF64() == null)
        check(Value.from((UInt.MAX_VALUE.toULong()) + 1uL).toF64() == null)
    }

    @kotlin.test.Test
    public fun testToCowStr() {
        for (v in str()) {
            check(v.toBorrowedStr() != null)
        }
        val shortLived = RustAllocString.from("short lived")
        val v1 = Value.from((shortLived.asStr()).asStr())
        check(v1.toBorrowedStr() != null)
        for (v2 in unsigned().chain(signed()).chain(float()).chain(bool())) {
            check(v2.toBorrowedStr() == null)
        }
    }

    @kotlin.test.Test
    public fun testToBool() {
        for (v in bool()) {
            check(v.toBool() != null)
        }
        for (v1 in unsigned()
            .chain(signed())
            .chain(float())
            .chain(str())
            .chain(char())) {
            check(v1.toBool() == null)
        }
    }

    @kotlin.test.Test
    public fun testToChar() {
        for (v in char()) {
            check(v.toChar() != null)
        }
        for (v1 in unsigned()
            .chain(signed())
            .chain(float())
            .chain(str())
            .chain(bool())) {
            check(v1.toChar() == null)
        }
    }

    @kotlin.test.Test
    public fun testVisitInteger() {
        TestVisitIntegerScope.run()
    }

    @kotlin.test.Test
    public fun testVisitBorrowedStr() {
        TestVisitBorrowedStrScope.run()
    }
}

private object TestVisitIntegerScope {
    public open class Extract(
        public var value: ULong?,
    ) : VisitValue {
        public var field0: ULong?
            get() = value
            set(v) {
                value = v
            }

        public override fun visitAny(value: Value): Result<Unit, Error> {
            error("unexpected value: $value")
        }

        public override fun visitU64(value: ULong): Result<Unit, Error> {
            this.value = value
            return Result.Ok<Unit, Error>(Unit)
        }

        public companion object
    }

    internal fun run() {
        val extract = Extract(null)
        Value.from(42uL).visit(extract).unwrap()
        check(42uL == extract.value)
    }
}

private object TestVisitBorrowedStrScope {
    public open class Extract(
        public var value: String?,
    ) : VisitValue {
        public var field0: String?
            get() = value
            set(v) {
                value = v
            }

        public override fun visitAny(value: Value): Result<Unit, Error> {
            error("unexpected value: $value")
        }

        public override fun visitBorrowedStr(value: String): Result<Unit, Error> {
            this.value = value
            return Result.Ok<Unit, Error>(Unit)
        }

        public companion object
    }

    internal fun run() {
        val extract = Extract(null)
        val shortLived = RustAllocString.from("A short-lived string")
        Value.from((shortLived.asStr()).asStr()).visit(extract).unwrap()
        check("A short-lived string" == extract.value)
    }
}
