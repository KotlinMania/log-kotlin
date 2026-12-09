// port-lint: source kv/key.rs
package io.github.kotlinmania.log.kv.key

import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.fmt.fmt
import io.github.kotlinmania.rustlang.core.result.Result

// Structured keys.

/**
 * A type that can be converted into a [`Key`](struct.Key.html).
 */
public interface ToKey {
    /**
     * Perform the conversion.
     */
    public fun toKey(): Key
}

public fun String.toKey(): Key = Key.fromStr(this)

// These impls must only be based on the asStr() representation of the key
// If a new field (such as an optional index) is added to the key they must not affect comparison

/**
 * A key in a key-value.
 */
public open class Key(
    // NOTE: This may become `Cow<String>`
    public var key: String,
) : ToKey,
        AsRef<String> {
    public open fun clone(): Key = Key(key)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Key) return false
        if (this.key != other.key) return false
        return true
    }

    override fun hashCode(): Int = this.key.hashCode()

    public override fun toKey(): Key = Key(key = this.key)

    /**
     * Get a borrowed string from this key.
     *
     * The scope of the returned string is bound to the borrow of `self` rather
     * than to `k`.
     */
    public open fun asStr(): String = this.key

    /**
     * Try get a borrowed string for the scope `k` from this key.
     *
     * If the key is a borrow of a longer lived string, this method will return `Some`.
     * If the key is internally buffered, this method will return `None`.
     */
    public open fun toBorrowedStr(): String? {
        // NOTE: If the internals of `Key` support buffering this
        // won't be unconditionally `Some` anymore. We want to keep
        // this option open
        return this.key
    }

    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            f.append(this.key)
            Result.Ok<Unit, Error>(Unit)
        }

    public override fun asRef(): String = this.asStr()

    public open fun borrow(): String = this.asStr()

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        // Part of the public API now.

        /**
         * Get a key from a borrowed string.
         */
        public fun fromStr(key: String): Key = Key(key = key)

        public fun from(s: String): Key = Key.fromStr(s)
    }
}
