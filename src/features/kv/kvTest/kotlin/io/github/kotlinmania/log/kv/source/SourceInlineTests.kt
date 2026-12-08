// port-lint: tests kv/source.rs
package io.github.kotlinmania.log.kv.source

import io.github.kotlinmania.log.kv.error.Error
import io.github.kotlinmania.log.kv.key.Key
import io.github.kotlinmania.log.kv.key.toKey
import io.github.kotlinmania.log.kv.value.Token
import io.github.kotlinmania.log.kv.value.toValue
import io.github.kotlinmania.rustlang.core.result.Result

// Sources for key-values.
//
// This module defines the [Source] type and supporting APIs for
// working with collections of key-values.

public class SourceInlineTests {
    @kotlin.test.Test
    public fun sourceIsObjectSafe() {
        fun check(arg0: Source) {}
    }

    @kotlin.test.Test
    public fun visitorIsObjectSafe() {
        fun check(arg0: VisitSource) {}
    }

    @kotlin.test.Test
    public fun count() {
        CountScope.run()
    }

    @kotlin.test.Test
    public fun get() {
        val source = ((listOf(Pair("a", 1), Pair("b", 2), Pair("a", 1)) as Any?) as List<Any?>)
        check(Token.I64(1L) == source.get(Key.fromStr("a"))!!.toToken())
        check(Token.I64(2L) == source.get(Key.fromStr("b"))!!.toToken())
        check(source.get(Key.fromStr("c")) == null)
        val source1: Pair<String, Int>? = null
        check(source1.get(Key.fromStr("a")) == null)
    }
}

private object CountScope {
    public open class OnePair(
        public var key: String,
        public var value: Int,
    ) : Source {
        public override fun visit(visitor: VisitSource): Result<Unit, Error> = visitor.visitPair(this.key.toKey(), this.value.toValue())

        public companion object
    }

    internal fun run() {
        check(1 == Pair("a", 1).count())
        check(2 == ((listOf(Pair("a", 1), Pair("b", 2)) as Any?) as List<Any?>).count())
        check(0 == null.count())
        check(1 == (OnePair(key = "a", value = 1)).count())
    }
}
