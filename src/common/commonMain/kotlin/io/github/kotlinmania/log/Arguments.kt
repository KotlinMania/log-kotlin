// port-lint: source lib.rs
package io.github.kotlinmania.log

/**
 * A lightweight stand-in for formatting arguments.
 */
public data class Arguments(
    public val format: String,
    public val args: List<Any?>,
) {
    public override fun toString(): String {
        if (args.isEmpty()) return format
        return buildString {
            append(format)
            append(" ")
            append(args.joinToString(prefix = "[", postfix = "]") { it.toString() })
        }
    }
}