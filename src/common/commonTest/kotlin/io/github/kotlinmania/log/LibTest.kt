// port-lint: tests lib.rs
package io.github.kotlinmania.log

import io.github.kotlinmania.log.kv.Key
import io.github.kotlinmania.log.kv.Value
import io.github.kotlinmania.log.kv.VisitSource
import io.github.kotlinmania.log.kv.asSource
import io.github.kotlinmania.log.kv.get
import io.github.kotlinmania.log.kv.toValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LibTest {
    @Test
    fun testLevelFilterFromStr() {
        val cases =
            listOf(
                "off" to LevelFilter.Off,
                "error" to LevelFilter.Error,
                "warn" to LevelFilter.Warn,
                "info" to LevelFilter.Info,
                "debug" to LevelFilter.Debug,
                "trace" to LevelFilter.Trace,
                "OFF" to LevelFilter.Off,
                "ERROR" to LevelFilter.Error,
                "WARN" to LevelFilter.Warn,
                "INFO" to LevelFilter.Info,
                "DEBUG" to LevelFilter.Debug,
                "TRACE" to LevelFilter.Trace,
            )
        for ((input, expected) in cases) {
            assertEquals(expected, LevelFilter.fromStr(input).getOrThrow())
        }
        val error = LevelFilter.fromStr("asdf").exceptionOrNull()
        assertIs<ParseLevelError>(error)
        assertEquals(ParseLevelError(), error)
    }

    @Test
    fun testLevelFromStr() {
        val offError = Level.fromStr("OFF").exceptionOrNull()
        assertIs<ParseLevelError>(offError)
        assertEquals(ParseLevelError(), offError)
        val cases =
            listOf(
                "error" to Level.Error,
                "warn" to Level.Warn,
                "info" to Level.Info,
                "debug" to Level.Debug,
                "trace" to Level.Trace,
                "ERROR" to Level.Error,
                "WARN" to Level.Warn,
                "INFO" to Level.Info,
                "DEBUG" to Level.Debug,
                "TRACE" to Level.Trace,
            )
        for ((input, expected) in cases) {
            assertEquals(expected, Level.fromStr(input).getOrThrow())
        }
        val error = Level.fromStr("asdf").exceptionOrNull()
        assertIs<ParseLevelError>(error)
        assertEquals(ParseLevelError(), error)
    }

    @Test
    fun testLevelAsStr() {
        val cases =
            listOf(
                Level.Error to "ERROR",
                Level.Warn to "WARN",
                Level.Info to "INFO",
                Level.Debug to "DEBUG",
                Level.Trace to "TRACE",
            )
        for ((input, expected) in cases) {
            assertEquals(expected, input.asStr())
        }
    }

    @Test
    fun testLevelShow() {
        assertEquals("INFO", Level.Info.toString())
        assertEquals("ERROR", Level.Error.toString())
    }

    @Test
    fun testLevelFilterShow() {
        assertEquals("OFF", LevelFilter.Off.toString())
        assertEquals("ERROR", LevelFilter.Error.toString())
    }

    @Test
    fun testCrossCmp() {
        assertTrue(Level.Debug > LevelFilter.Error)
        assertTrue(LevelFilter.Warn < Level.Trace)
        assertTrue(LevelFilter.Off < Level.Error)
    }

    @Test
    fun testCrossEq() {
        assertTrue(Level.Error.eq(LevelFilter.Error))
        assertFalse(LevelFilter.Off.eq(Level.Error))
        assertTrue(Level.Trace.eq(LevelFilter.Trace))
    }

    @Test
    fun testToLevel() {
        assertEquals(Level.Error, LevelFilter.Error.toLevel())
        assertNull(LevelFilter.Off.toLevel())
        assertEquals(Level.Debug, LevelFilter.Debug.toLevel())
    }

    @Test
    fun testToLevelFilter() {
        assertEquals(LevelFilter.Error, Level.Error.toLevelFilter())
        assertEquals(LevelFilter.Trace, Level.Trace.toLevelFilter())
    }

    @Test
    fun testLevelFilterAsStr() {
        val cases =
            listOf(
                LevelFilter.Off to "OFF",
                LevelFilter.Error to "ERROR",
                LevelFilter.Warn to "WARN",
                LevelFilter.Info to "INFO",
                LevelFilter.Debug to "DEBUG",
                LevelFilter.Trace to "TRACE",
            )
        for ((input, expected) in cases) {
            assertEquals(expected, input.asStr())
        }
    }

    @Test
    fun testLevelUp() {
        val info = Level.Info
        val up = info.incrementSeverity()
        assertEquals(Level.Debug, up)

        val trace = Level.Trace
        // Trace is already the highest level; incrementing yields the same value.
        assertEquals(trace, trace.incrementSeverity())
    }

    @Test
    fun testLevelFilterUp() {
        val info = LevelFilter.Info
        val up = info.incrementSeverity()
        assertEquals(LevelFilter.Debug, up)

        val trace = LevelFilter.Trace
        // Trace is already the highest filter; incrementing yields the same value.
        assertEquals(trace, trace.incrementSeverity())
    }

    @Test
    fun testLevelDown() {
        val info = Level.Info
        val down = info.decrementSeverity()
        assertEquals(Level.Warn, down)

        val error = Level.Error
        // Error is already the lowest [Level]; decrementing yields the same value.
        assertEquals(error, error.decrementSeverity())
    }

    @Test
    fun testLevelFilterDown() {
        val info = LevelFilter.Info
        val down = info.decrementSeverity()
        assertEquals(LevelFilter.Warn, down)

        val error = LevelFilter.Error
        val errorDown = error.decrementSeverity()
        assertEquals(LevelFilter.Off, errorDown)
        // Off is already the lowest filter; decrementing again is a no-op.
        assertEquals(errorDown, errorDown.decrementSeverity())
    }

    // testStaticMaxLevelDebug requires the unported compiler feature-selection configuration.
    // testStaticMaxLevelRelease requires the unported release override and feature-selection configuration.

    @Test
    fun testStaticMaxLevelDefault() {
        assertEquals(LevelFilter.Trace, STATIC_MAX_LEVEL)
    }

    @Test
    fun testErrorTrait() {
        val e = SetLoggerError()
        assertEquals(
            "attempted to set a logger after the logging system was already initialized",
            e.toString(),
        )
    }

    @Test
    fun testMetadataBuilder() {
        val target = "myApp"
        val metadataTest =
            MetadataBuilder
                .new()
                .level(Level.Debug)
                .target(target)
                .build()
        assertEquals(Level.Debug, metadataTest.level())
        assertEquals("myApp", metadataTest.target())
    }

    @Test
    fun testMetadataConvenienceBuilder() {
        val target = "myApp"
        val metadataTest =
            Metadata
                .builder()
                .level(Level.Debug)
                .target(target)
                .build()
        assertEquals(Level.Debug, metadataTest.level())
        assertEquals("myApp", metadataTest.target())
    }

    @Test
    fun testRecordBuilder() {
        val target = "myApp"
        val metadata = MetadataBuilder.new().target(target).build()
        val fmtArgs = Arguments("hello", emptyList())
        val recordTest =
            RecordBuilder
                .new()
                .args(fmtArgs)
                .metadata(metadata)
                .modulePath("foo")
                .file("bar")
                .line(30u)
                .build()
        assertEquals("myApp", recordTest.metadata().target())
        assertEquals("foo", recordTest.modulePath())
        assertEquals("bar", recordTest.file())
        assertEquals(30u, recordTest.line())
    }

    @Test
    fun testRecordConvenienceBuilder() {
        val target = "myApp"
        val metadata = Metadata.builder().target(target).build()
        val fmtArgs = Arguments("hello", emptyList())
        val recordTest =
            Record
                .builder()
                .args(fmtArgs)
                .metadata(metadata)
                .modulePath("foo")
                .file("bar")
                .line(30u)
                .build()
        assertEquals("myApp", recordTest.target())
        assertEquals("foo", recordTest.modulePath())
        assertEquals("bar", recordTest.file())
        assertEquals(30u, recordTest.line())
    }

    @Test
    fun testRecordCompleteBuilder() {
        val target = "myApp"
        val recordTest =
            Record
                .builder()
                .modulePath("foo")
                .file("bar")
                .line(30u)
                .target(target)
                .level(Level.Error)
                .build()
        assertEquals("myApp", recordTest.target())
        assertEquals(Level.Error, recordTest.level())
        assertEquals("foo", recordTest.modulePath())
        assertEquals("bar", recordTest.file())
        assertEquals(30u, recordTest.line())
    }

    @Test
    fun testParseLevelErrorMessage() {
        val e = ParseLevelError()
        assertEquals(
            "attempted to convert a string that doesn't match an existing log level",
            e.message,
        )
        assertEquals(
            "attempted to convert a string that doesn't match an existing log level",
            e.toString(),
        )
        val error = Level.fromStr("notalevel").exceptionOrNull()
        assertIs<ParseLevelError>(error)
        assertEquals(ParseLevelError(), error)
    }
}

class LibKeyValuesTest {
    @Test
    fun testRecordKeyValuesBuilder() {
        var seenPairs = 0
        val visitor =
            object : VisitSource {
                override fun visitPair(
                    key: Key,
                    value: Value,
                ): Result<Unit> {
                    seenPairs += 1
                    return Result.success(Unit)
                }
            }

        val source =
            listOf(
                (Key.fromStr("a") to 1.toValue()).asSource(),
                (Key.fromStr("b") to 2.toValue()).asSource(),
            ).asSource()

        val recordTest =
            Record
                .builder()
                .keyValues(source)
                .build()

        recordTest.keyValues().visit(visitor).getOrThrow()
        assertEquals(2, seenPairs)
    }

    @Test
    fun testRecordKeyValuesGetCoerce() {
        val source =
            listOf(
                (Key.fromStr("a") to "1".toValue()).asSource(),
                (Key.fromStr("b") to "2".toValue()).asSource(),
            ).asSource()
        val record =
            Record
                .builder()
                .keyValues(source)
                .build()

        val got = assertNotNull(record.keyValues().get(Key.fromStr("b")), "missing key")
        val borrowed = assertNotNull(got.toBorrowedStr(), "invalid value")
        assertEquals("2", borrowed)
    }

    // testForeignImpl requires the unported reference, Box and Arc Log implementations, including unsized types.
}
