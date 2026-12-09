// port-lint: source kv/error.rs
package io.github.kotlinmania.log.kv.error

import io.github.kotlinmania.rustlang.core.fmt.fmt
import io.github.kotlinmania.rustlang.core.result.Result

/**
 * An error encountered while working with structured data.
 */
public open class Error(
    public var inner: Inner,
) {
    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
        when (val matchVal = this.inner) {
            is Inner.Msg -> {
                val (msg) = matchVal
                run {
                    f.append(msg)
                    Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
                }
            }
            Inner.Fmt -> io.github.kotlinmania.rustlang.core.fmt.Error().fmt(f)
        }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        /**
         * Create an error from a message.
         */
        public fun msg(msg: String): Error = Error(inner = Inner.Msg(msg))

        public fun from(arg0: io.github.kotlinmania.rustlang.core.fmt.Error): Error = Error(inner = Inner.Fmt)
    }
}

public sealed class Inner {
    public data class Msg(
        public var value: String,
    ) : Inner()
    public data object Fmt : Inner()
}
