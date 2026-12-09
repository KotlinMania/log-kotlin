// port-lint: tests serde.rs
package io.github.kotlinmania.log.serde

import io.github.kotlinmania.log.Level
import io.github.kotlinmania.log.LevelFilter
import io.github.kotlinmania.serde.de.Error
import io.github.kotlinmania.serdetest.Token
import io.github.kotlinmania.serdetest.assertDeTokens
import io.github.kotlinmania.serdetest.assertDeTokensError
import io.github.kotlinmania.serdetest.assertTokens

internal fun levelToken(variant: String): Token = Token.UnitVariant(name = "Level", variant = variant)

internal fun levelBytesTokens(variant: List<UByte>): List<Token> = listOf(Token.Enum(name = "Level"), Token.Bytes(variant), Token.Unit)

internal fun levelVariantTokens(variant: UInt): List<Token> = listOf(Token.Enum(name = "Level"), Token.U32(variant), Token.Unit)

internal fun levelFilterToken(variant: String): Token = Token.UnitVariant(name = "LevelFilter", variant = variant)

internal fun levelFilterBytesTokens(variant: List<UByte>): List<Token> = listOf(Token.Enum(name = "LevelFilter"), Token.Bytes(variant), Token.Unit)

internal fun levelFilterVariantTokens(variant: UInt): List<Token> = listOf(Token.Enum(name = "LevelFilter"), Token.U32(variant), Token.Unit)

public class SerdeInlineTests {
    @kotlin.test.Test
    public fun testLevelSerDe() {
        val cases =
            listOf(
                Pair(Level.Error, listOf(levelToken("ERROR"))),
                Pair(Level.Warn, listOf(levelToken("WARN"))),
                Pair(Level.Info, listOf(levelToken("INFO"))),
                Pair(Level.Debug, listOf(levelToken("DEBUG"))),
                Pair(Level.Trace, listOf(levelToken("TRACE"))),
            )
        for ((s, expected) in cases) {
            assertTokens(s, expected)
        }
    }

    @kotlin.test.Test
    public fun testLevelCaseInsensitive() {
        val cases =
            listOf(
                Pair(Level.Error, listOf(levelToken("error"))),
                Pair(Level.Warn, listOf(levelToken("warn"))),
                Pair(Level.Info, listOf(levelToken("info"))),
                Pair(Level.Debug, listOf(levelToken("debug"))),
                Pair(Level.Trace, listOf(levelToken("trace"))),
            )
        for ((s, expected) in cases) {
            assertDeTokens(s, expected)
        }
    }

    @kotlin.test.Test
    public fun testLevelDeBytes() {
        val cases =
            listOf(
                Pair(Level.Error, levelBytesTokens("ERROR".encodeToByteArray().map { it.toUByte() })),
                Pair(Level.Warn, levelBytesTokens("WARN".encodeToByteArray().map { it.toUByte() })),
                Pair(Level.Info, levelBytesTokens("INFO".encodeToByteArray().map { it.toUByte() })),
                Pair(Level.Debug, levelBytesTokens("DEBUG".encodeToByteArray().map { it.toUByte() })),
                Pair(Level.Trace, levelBytesTokens("TRACE".encodeToByteArray().map { it.toUByte() })),
            )
        for ((value, tokens) in cases) {
            assertDeTokens(value, tokens)
        }
    }

    @kotlin.test.Test
    public fun testLevelDeVariantIndex() {
        val cases =
            listOf(
                Pair(Level.Error, levelVariantTokens(0)),
                Pair(Level.Warn, levelVariantTokens(1)),
                Pair(Level.Info, levelVariantTokens(2)),
                Pair(Level.Debug, levelVariantTokens(3)),
                Pair(Level.Trace, levelVariantTokens(4)),
            )
        for ((value, tokens) in cases) {
            assertDeTokens(value, tokens)
        }
    }

    @kotlin.test.Test
    public fun testLevelDeError() {
        val msg = "unknown variant `errorx`, expected one of `ERROR`, `WARN`, `INFO`, `DEBUG`, `TRACE`"
        assertDeTokensError<Level>(listOf(levelToken("errorx")), msg)
    }

    @kotlin.test.Test
    public fun testLevelFilterSerDe() {
        val cases =
            listOf(
                Pair(LevelFilter.Off, listOf(levelFilterToken("OFF"))),
                Pair(LevelFilter.Error, listOf(levelFilterToken("ERROR"))),
                Pair(LevelFilter.Warn, listOf(levelFilterToken("WARN"))),
                Pair(LevelFilter.Info, listOf(levelFilterToken("INFO"))),
                Pair(LevelFilter.Debug, listOf(levelFilterToken("DEBUG"))),
                Pair(LevelFilter.Trace, listOf(levelFilterToken("TRACE"))),
            )
        for ((s, expected) in cases) {
            assertTokens(s, expected)
        }
    }

    @kotlin.test.Test
    public fun testLevelFilterCaseInsensitive() {
        val cases =
            listOf(
                Pair(LevelFilter.Off, listOf(levelFilterToken("off"))),
                Pair(LevelFilter.Error, listOf(levelFilterToken("error"))),
                Pair(LevelFilter.Warn, listOf(levelFilterToken("warn"))),
                Pair(LevelFilter.Info, listOf(levelFilterToken("info"))),
                Pair(LevelFilter.Debug, listOf(levelFilterToken("debug"))),
                Pair(LevelFilter.Trace, listOf(levelFilterToken("trace"))),
            )
        for ((s, expected) in cases) {
            assertDeTokens(s, expected)
        }
    }

    @kotlin.test.Test
    public fun testLevelFilterDeBytes() {
        val cases =
            listOf(
                Pair(LevelFilter.Off, levelFilterBytesTokens("OFF".encodeToByteArray().map { it.toUByte() })),
                Pair(LevelFilter.Error, levelFilterBytesTokens("ERROR".encodeToByteArray().map { it.toUByte() })),
                Pair(LevelFilter.Warn, levelFilterBytesTokens("WARN".encodeToByteArray().map { it.toUByte() })),
                Pair(LevelFilter.Info, levelFilterBytesTokens("INFO".encodeToByteArray().map { it.toUByte() })),
                Pair(LevelFilter.Debug, levelFilterBytesTokens("DEBUG".encodeToByteArray().map { it.toUByte() })),
                Pair(LevelFilter.Trace, levelFilterBytesTokens("TRACE".encodeToByteArray().map { it.toUByte() })),
            )
        for ((value, tokens) in cases) {
            assertDeTokens(value, tokens)
        }
    }

    @kotlin.test.Test
    public fun testLevelFilterDeVariantIndex() {
        val cases =
            listOf(
                Pair(LevelFilter.Off, levelFilterVariantTokens(0)),
                Pair(LevelFilter.Error, levelFilterVariantTokens(1)),
                Pair(LevelFilter.Warn, levelFilterVariantTokens(2)),
                Pair(LevelFilter.Info, levelFilterVariantTokens(3)),
                Pair(LevelFilter.Debug, levelFilterVariantTokens(4)),
                Pair(LevelFilter.Trace, levelFilterVariantTokens(5)),
            )
        for ((value, tokens) in cases) {
            assertDeTokens(value, tokens)
        }
    }

    @kotlin.test.Test
    public fun testLevelFilterDeError() {
        val msg = "unknown variant `errorx`, expected one of `OFF`, `ERROR`, `WARN`, `INFO`, `DEBUG`, `TRACE`"
        assertDeTokensError<LevelFilter>(listOf(levelFilterToken("errorx")), msg)
    }
}
