// port-lint: tests kv/key.rs
package io.github.kotlinmania.log.kv.key

// Structured keys.

public class KeyInlineTests {
    @kotlin.test.Test
    public fun keyFromString() {
        check("a key" == Key.fromStr("a key").asStr())
    }

    @kotlin.test.Test
    public fun keyToBorrowed() {
        check("a key" == Key.fromStr("a key").toBorrowedStr()!!)
    }
}
