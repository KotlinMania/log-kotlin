package io.github.kotlinmania.log

import io.github.kotlinmania.log.kv.Key
import io.github.kotlinmania.log.kv.Source
import io.github.kotlinmania.log.kv.Value
import io.github.kotlinmania.log.kv.VisitSource
import io.github.kotlinmania.log.kv.asSource
import io.github.kotlinmania.log.kv.count
import io.github.kotlinmania.log.kv.toValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame

class BuilderSemanticsTest {
    @Test
    fun metadataSettersMutateAndReturnSameBuilder() {
        val builder = MetadataBuilder.new()

        assertSame(builder, builder.level(Level.Debug))
        assertEquals(Level.Debug, builder.build().level())
        assertEquals("", builder.build().target())

        assertSame(builder, builder.target("myApp"))
        assertEquals(Level.Debug, builder.build().level())
        assertEquals("myApp", builder.build().target())
    }

    @Test
    fun recordSettersMutateAndReturnSameBuilder() {
        val builder = RecordBuilder.new()
        val args = Arguments("hello", emptyList())
        val metadata =
            Metadata
                .builder()
                .level(Level.Warn)
                .target("original")
                .build()
        val source = (Key.fromStr("a") to 1.toValue()).asSource()

        assertSame(builder, builder.args(args))

        assertSame(builder, builder.metadata(metadata))
        assertEquals(Level.Warn, builder.build().level())
        assertEquals("original", builder.build().target())

        assertSame(builder, builder.level(Level.Error))
        assertEquals(Level.Error, builder.build().level())
        assertEquals("original", builder.build().target())

        assertSame(builder, builder.target("myApp"))
        assertEquals(Level.Error, builder.build().level())
        assertEquals("myApp", builder.build().target())

        assertSame(builder, builder.modulePath("borrowed"))
        assertEquals("borrowed", builder.build().modulePath())
        assertNull(builder.build().modulePathStatic())

        assertSame(builder, builder.modulePathStatic("static"))
        assertEquals("static", builder.build().modulePath())
        assertEquals("static", builder.build().modulePathStatic())

        assertSame(builder, builder.file("borrowed.kt"))
        assertEquals("borrowed.kt", builder.build().file())
        assertNull(builder.build().fileStatic())

        assertSame(builder, builder.fileStatic("static.kt"))
        assertEquals("static.kt", builder.build().file())
        assertEquals("static.kt", builder.build().fileStatic())

        assertSame(builder, builder.line(30u))
        assertEquals(30u, builder.build().line())

        assertSame(builder, builder.keyValues(source))
        assertSame(source, builder.build().keyValues())
    }

    @Test
    fun discreteSetterCallsDoNotNeedRebinding() {
        val metadataBuilder = Metadata.builder()
        metadataBuilder.level(Level.Debug)
        metadataBuilder.target("myApp")
        val metadata = metadataBuilder.build()
        assertEquals(Level.Debug, metadata.level())
        assertEquals("myApp", metadata.target())

        val builder = Record.builder()
        val args = Arguments("hello", emptyList())
        val source = (Key.fromStr("a") to 1.toValue()).asSource()
        builder.args(args)
        builder.metadata(metadata)
        builder.modulePathStatic("server")
        builder.fileStatic("server.kt")
        builder.line(30u)
        builder.keyValues(source)
        val record = builder.build()

        assertEquals(Level.Debug, record.level())
        assertEquals("myApp", record.target())
        assertEquals("server", record.modulePathStatic())
        assertEquals("server.kt", record.fileStatic())
        assertEquals(30u, record.line())
        assertSame(source, record.keyValues())
    }

    @Test
    fun metadataBuildClonesSnapshot() {
        val builder = Metadata.builder().level(Level.Debug).target("before")
        val before = builder.build()
        val sameValues = builder.build()
        assertNotSame(before, sameValues)
        assertEquals(before, sameValues)

        builder.level(Level.Error)
        builder.target("after")
        val after = builder.build()
        assertEquals(Level.Debug, before.level())
        assertEquals("before", before.target())
        assertEquals(Level.Error, after.level())
        assertEquals("after", after.target())
    }

    @Test
    fun recordBuildClonesSnapshot() {
        val beforeArgs = Arguments("before", emptyList())
        val afterArgs = Arguments("after", emptyList())
        val beforeSource = (Key.fromStr("a") to 1.toValue()).asSource()
        val afterSource = (Key.fromStr("b") to 2.toValue()).asSource()
        val builder =
            Record
                .builder()
                .args(beforeArgs)
                .level(Level.Debug)
                .target("before")
                .modulePathStatic("beforeModule")
                .fileStatic("before.kt")
                .line(30u)
                .keyValues(beforeSource)
        val before = builder.build()
        val sameValues = builder.build()
        assertNotSame(before, sameValues)

        assertEquals(Level.Debug, sameValues.level())
        assertEquals("before", sameValues.target())
        assertEquals("beforeModule", sameValues.modulePathStatic())
        assertEquals("before.kt", sameValues.fileStatic())
        assertEquals(30u, sameValues.line())
        assertSame(beforeSource, sameValues.keyValues())

        builder.args(afterArgs)
        builder.level(Level.Error)
        builder.target("after")
        builder.modulePath("afterModule")
        builder.file("after.kt")
        builder.line(UInt.MAX_VALUE)
        builder.keyValues(afterSource)
        val after = builder.build()

        assertEquals(Level.Debug, before.level())
        assertEquals("before", before.target())
        assertEquals("beforeModule", before.modulePathStatic())
        assertEquals("before.kt", before.fileStatic())
        assertEquals(30u, before.line())
        assertSame(beforeSource, before.keyValues())

        assertEquals(Level.Error, after.level())
        assertEquals("after", after.target())
        assertEquals("afterModule", after.modulePath())
        assertNull(after.modulePathStatic())
        assertEquals("after.kt", after.file())
        assertNull(after.fileStatic())
        assertEquals(UInt.MAX_VALUE, after.line())
        assertSame(afterSource, after.keyValues())
    }

    @Test
    fun toBuilderPreservesMetadataLocationsSourceAndTheOriginalRecord() {
        val args = Arguments("hello", emptyList())
        val source = (Key.fromStr("a") to 1.toValue()).asSource()
        val original =
            Record
                .builder()
                .args(args)
                .level(Level.Warn)
                .target("myApp")
                .modulePathStatic("server")
                .fileStatic("server.kt")
                .line(UInt.MAX_VALUE)
                .keyValues(source)
                .build()
        val builder = original.toBuilder()
        val copied = builder.build()
        assertNotSame(original, copied)

        assertEquals(Level.Warn, copied.level())
        assertEquals("myApp", copied.target())
        assertEquals("server", copied.modulePath())
        assertEquals("server", copied.modulePathStatic())
        assertEquals("server.kt", copied.file())
        assertEquals("server.kt", copied.fileStatic())
        assertEquals(UInt.MAX_VALUE, copied.line())
        assertSame(source, copied.keyValues())

        builder.level(Level.Error)
        builder.target("changed")
        builder.modulePath("server")
        builder.file(null)
        builder.line(null)
        val changed = builder.build()
        assertEquals(Level.Error, changed.level())
        assertEquals("changed", changed.target())
        assertEquals("server", changed.modulePath())
        assertNull(changed.modulePathStatic())
        assertNull(changed.file())
        assertNull(changed.fileStatic())
        assertNull(changed.line())

        assertSame(source, changed.keyValues())
        assertEquals(Level.Warn, original.level())
        assertEquals("myApp", original.target())
        assertEquals("server", original.modulePathStatic())
        assertEquals("server.kt", original.fileStatic())
        assertEquals(UInt.MAX_VALUE, original.line())
        assertSame(source, original.keyValues())
    }

    @Test
    fun identicalTextRetainsBorrowedOrStaticOrigin() {
        val builder = Record.builder().modulePathStatic("same").fileStatic("same.kt")
        val staticRecord = builder.build()
        assertEquals("same", staticRecord.modulePath())
        assertEquals("same", staticRecord.modulePathStatic())
        assertEquals("same.kt", staticRecord.file())
        assertEquals("same.kt", staticRecord.fileStatic())

        builder.modulePath("same")
        builder.file("same.kt")
        val borrowedRecord = builder.build()
        assertEquals("same", borrowedRecord.modulePath())
        assertNull(borrowedRecord.modulePathStatic())
        assertEquals("same.kt", borrowedRecord.file())
        assertNull(borrowedRecord.fileStatic())

        builder.modulePathStatic("same")
        builder.fileStatic("same.kt")
        val restored = builder.build()
        assertEquals("same", restored.modulePathStatic())
        assertEquals("same.kt", restored.fileStatic())
        assertNull(borrowedRecord.modulePathStatic())
        assertNull(borrowedRecord.fileStatic())
        assertEquals("same", staticRecord.modulePathStatic())
        assertEquals("same.kt", staticRecord.fileStatic())
    }

    @Test
    fun bothLocationSetterPathsClearTheValueAndItsOrigin() {
        val builder = Record.builder().modulePathStatic("server").fileStatic("server.kt")
        assertSame(builder, builder.modulePath(null))
        assertSame(builder, builder.file(null))
        val clearedBorrowed = builder.build()
        assertNull(clearedBorrowed.modulePath())
        assertNull(clearedBorrowed.modulePathStatic())
        assertNull(clearedBorrowed.file())
        assertNull(clearedBorrowed.fileStatic())

        builder.modulePath("server")
        builder.file("server.kt")
        assertSame(builder, builder.modulePathStatic(null))
        assertSame(builder, builder.fileStatic(null))
        val clearedStatic = builder.build()
        assertNull(clearedStatic.modulePath())
        assertNull(clearedStatic.modulePathStatic())
        assertNull(clearedStatic.file())
        assertNull(clearedStatic.fileStatic())
    }

    @Test
    fun linePreservesTheEntireUnsignedDomainAndAbsence() {
        val builder = Record.builder()
        val values = listOf(null, 0u, 30u, Int.MAX_VALUE.toUInt() + 1u, UInt.MAX_VALUE)
        for (line in values) {
            assertSame(builder, builder.line(line))
            assertEquals(line, builder.build().line())
        }
        assertSame(builder, builder.line(null))
        assertNull(builder.build().line())
    }

    @Test
    fun recordSnapshotsRetainTheSourceWithoutEnumeration() {
        var visits = 0
        val source =
            object : Source {
                override fun visit(visitor: VisitSource): Result<Unit> {
                    visits += 1
                    return visitor.visitPair(Key.fromStr("a"), 1.toValue())
                }
            }
        val builder = Record.builder()
        builder.keyValues(source)
        val first = builder.build()
        val second = builder.build()
        val copied = first.toBuilder().build()
        assertEquals(0, visits)
        assertSame(source, first.keyValues())
        assertSame(source, second.keyValues())
        assertSame(source, copied.keyValues())
        assertEquals(0, visits)

        val keys = mutableListOf<String>()
        val visitor =
            object : VisitSource {
                override fun visitPair(key: Key, value: Value): Result<Unit> {
                    keys.add(key.asStr())
                    assertEquals(1L, value.toI64())
                    return Result.success(Unit)
                }
            }
        copied.keyValues().visit(visitor).getOrThrow()
        assertEquals(1, visits)
        assertEquals(listOf("a"), keys)
    }

    @Test
    fun buildersKeepTheirOriginalDefaults() {
        val metadata = Metadata.builder().build()
        assertEquals(Level.Info, metadata.level())
        assertEquals("", metadata.target())

        val record = Record.builder().build()
        assertEquals(Level.Info, record.level())
        assertEquals("", record.target())
        assertNull(record.modulePath())
        assertNull(record.modulePathStatic())
        assertNull(record.file())
        assertNull(record.fileStatic())
        assertNull(record.line())
        assertEquals(0, record.keyValues().count())
    }
}

class LevelAssociatedFunctionsTest {
    @Test
    fun levelIteratorUsesTheOriginalFirstAndLastValues() {
        val levels = Level.iter()
        assertEquals(Level.Error, levels.next())
        assertEquals(Level.Trace, levels.asSequence().last())
    }

    @Test
    fun levelFilterIteratorUsesTheOriginalFirstAndLastValues() {
        val levels = LevelFilter.iter()
        assertEquals(LevelFilter.Off, levels.next())
        assertEquals(LevelFilter.Trace, levels.asSequence().last())
    }

    @Test
    fun associatedMaximumLevelsAreTrace() {
        assertEquals(Level.Trace, Level.max())
        assertEquals(LevelFilter.Trace, LevelFilter.max())
    }
}

class LevelAsciiParsingTest {
    @Test
    fun parsingUsesAsciiCaseFoldingOnly() {
        // The original FromStr implementations compare with eq_ignore_ascii_case.
        for (input in listOf("İNFO", "ınfo", "iNfO\u0000", " info", "info ")) {
            assertEquals(true, Level.fromStr(input).isFailure)
            assertEquals(true, LevelFilter.fromStr(input).isFailure)
        }
        assertEquals(Level.Info, Level.fromStr("iNfO").getOrThrow())
        assertEquals(LevelFilter.Info, LevelFilter.fromStr("iNfO").getOrThrow())
    }
}
