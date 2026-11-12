package io.github.kotlinmania.log

/**
 * Caller location metadata.
 */
public data class Location(
    public val file: String?,
    public val line: UInt?,
) {
    public companion object {
        public fun caller(): Location = Location(file = null, line = null)
    }
}
