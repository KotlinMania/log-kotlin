package io.github.kotlinmania.log

internal sealed class MaybeStaticStr {
    data class Static(
        val value: String,
    ) : MaybeStaticStr()

    data class Borrowed(
        val value: String,
    ) : MaybeStaticStr()

    fun get(): String =
        when (this) {
            is Static -> value
            is Borrowed -> value
        }
}
