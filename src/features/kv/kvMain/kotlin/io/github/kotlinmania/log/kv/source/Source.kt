// port-lint: source kv/source.rs
package io.github.kotlinmania.log.kv.source

import io.github.kotlinmania.log.kv.error.Error
import io.github.kotlinmania.log.kv.key.Key
import io.github.kotlinmania.log.kv.key.ToKey
import io.github.kotlinmania.log.kv.value.ToValue
import io.github.kotlinmania.log.kv.value.Value
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.fmt.DebugList
import io.github.kotlinmania.rustlang.core.fmt.DebugMap
import io.github.kotlinmania.rustlang.core.fmt.DebugSet
import io.github.kotlinmania.rustlang.core.fmt.DebugTuple
import io.github.kotlinmania.rustlang.core.result.Result

// Sources for key-values.
//
// This module defines the [Source] type and supporting APIs for
// working with collections of key-values.

/**
 * A source of key-values.
 *
 * The source may be a single pair, a set of pairs, or a filter over a set of pairs.
 * Use the [`VisitSource`](trait.VisitSource.html) trait to inspect the structured data
 * in a source.
 *
 * A source is like an iterator over its key-values, except with a push-based API
 * instead of a pull-based one.
 *
 * # Examples
 *
 * Enumerating the key-values in a source:
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.core.result.Result
 * import log.kv
 * import log.kv.Error
 * import log.kv.Key
 * import log.kv.Source
 * import log.kv.Value
 * import log.kv.VisitSource
 *
 * // A `VisitSource` that prints all key-values
 * // VisitSources are fed the key-value pairs of each key-values
 * open class Printer : VisitSource {
 *     public open fun visitPair(key: Key, value: Value): Result<Unit, Error> {
 *         println("$key: $value")
 *         return Result.Ok<Unit, Error>(Unit)
 *     }
 * }
 * // A source with 3 key-values
 * // Common collection types implement the `Source` trait
 * val source = listOf(Pair("a", 1), Pair("b", 2), Pair("c", 3))
 * // Pass an instance of the `VisitSource` to a `Source` to visit it
 * when (val tryResult = source.visit(Printer())) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue()) }
 * return Result.Ok<Unit, Error>(Unit)
 * ```
 */
public interface Source {
    /**
     * Visit key-values.
     *
     * A source doesn't have to guarantee any ordering or uniqueness of key-values.
     * If the given visitor returns an error then the source may early-return with it,
     * even if there are more key-values.
     *
     * # Implementation notes
     *
     * A source should yield the same key-values to a subsequent visitor unless
     * that visitor itself fails.
     */
    public fun visit(visitor: VisitSource): Result<Unit, Error>

    /**
     * Get the value for a given key.
     *
     * If the key appears multiple times in the source then which key is returned
     * is implementation specific.
     *
     * # Implementation notes
     *
     * A source that can provide a more efficient implementation of this method
     * should override it.
     */
    public fun get(key: Key): Value? = getDefault(this, key)

    /**
     * Count the number of key-values that can be visited.
     *
     * # Implementation notes
     *
     * A source that knows the number of key-values upfront may provide a more
     * efficient implementation.
     *
     * A subsequent call to `visit` should yield the same number of key-values.
     */
    public fun count(): Int = countDefault(this)
}

/**
 * The default implementation of `Source.get`
 */
internal fun getDefault(source: Source, key: Key): Value? {
    open class Get(
        public var key: Key,
        public var found: Value?,
    ) : VisitSource {
        public override fun visitPair(key1: Key, value: Value): Result<Unit, Error> {
            if (this.key == key1) {
                this.found = value
            }
            return Result.Ok<Unit, Error>(Unit)
        }
    }
    val get = Get(key = key, found = null)
    source.visit(get)
    return get.found
}

/**
 * The default implementation of `Source.count`.
 */
internal fun countDefault(source: Source): Int {
    open class Count(
        public var value: Int,
    ) : VisitSource {
        public var field0: Int
            get() = value
            set(v) {
                value = v
            }

        public override fun visitPair(key: Key, value: Value): Result<Unit, Error> {
            this.value += 1
            return Result.Ok<Unit, Error>(Unit)
        }
    }
    val count = Count(0)
    source.visit(count)
    return count.value
}

public fun <K, V> Pair<K, V>.visit(visitor: VisitSource): Result<Unit, Error> where K : ToKey, V : ToValue = visitor.visitPair(this.first.toKey(), this.second.toValue())

public fun <K, V> Pair<K, V>.get(key: Key): Value? where K : ToKey, V : ToValue =
    if (this.first.toKey() == key) {
        this.second.toValue()
    } else {
        null
    }

public fun <K, V> Pair<K, V>.count(): Int where K : ToKey, V : ToValue = 1

public fun <S> List<S>.visit(visitor: VisitSource): Result<Unit, Error> where S : Source {
    for (source in this) {
        when (val tryResult = source.visit(visitor)) {
            is Result.Ok -> tryResult.okValue()
            is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue())
        }
    }
    return Result.Ok<Unit, Error>(Unit)
}

public fun <S> List<S>.get(key: Key): Value? where S : Source {
    for (source in this) {
        when (val matchVal = source.get(key.clone())) {
            null -> {}
            else -> {
                val found = matchVal
                return found
            }
        }
    }
    return null
}

public fun <S> List<S>.count(): Int where S : Source = this.map({ it.count() }).sum()

public fun <S> List<S>.visitFromSArrayn(visitor: VisitSource, n: Int = 0): Result<Unit, Error> where S : Source = ((this as Any?) as List<Any?>).visit(visitor)

public fun <S> List<S>.getFromSArrayn(key: Key, n: Int = 0): Value? where S : Source = ((this as Any?) as List<Any?>).get(key)

public fun <S> List<S>.countFromSArrayn(n: Int = 0): Int where S : Source = ((this as Any?) as List<Any?>).count()

public fun <S> S?.visit(visitor: VisitSource): Result<Unit, Error> where S : Source {
    if (this != null) {
        val source = this!!
        when (val tryResult = source.visit(visitor)) {
            is Result.Ok -> tryResult.okValue()
            is Result.Err -> return Result.Err<Unit, Error>(tryResult.errValue())
        }
    }
    return Result.Ok<Unit, Error>(Unit)
}

public fun <S> S?.get(key: Key): Value? where S : Source = this?.let({ s -> s.get(key) })

public fun <S> S?.count(): Int where S : Source = (this?.let({ it.count() }) ?: 0)

/**
 * A visitor for the key-value pairs in a [`Source`](trait.Source.html).
 */
public interface VisitSource {
    /**
     * Visit a key-value pair.
     */
    public fun visitPair(key: Key, value: Value): Result<Unit, Error>
}

public fun DebugMap.visitPair(key: Key, value: Value): Result<Unit, Error> {
    this.entry(key, value)
    return Result.Ok<Unit, Error>(Unit)
}

public fun DebugList.visitPair(key: Key, value: Value): Result<Unit, Error> {
    this.entry(Pair(key, value))
    return Result.Ok<Unit, Error>(Unit)
}

public fun DebugSet.visitPair(key: Key, value: Value): Result<Unit, Error> {
    this.entry(Pair(key, value))
    return Result.Ok<Unit, Error>(Unit)
}

public fun DebugTuple.visitPair(key: Key, value: Value): Result<Unit, Error> {
    this.field(key)
    this.field(value)
    return Result.Ok<Unit, Error>(Unit)
}
