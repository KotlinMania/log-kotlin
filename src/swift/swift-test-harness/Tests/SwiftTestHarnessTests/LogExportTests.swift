import Testing
import Log
import RustLang

@Suite
struct LogExportTests {
    @Test
    func levelNamesAndFilterConversions() {
        let cases: [(Level, String)] = [
            (Level.Error.shared, "ERROR"),
            (Level.Warn.shared, "WARN"),
            (Level.Info.shared, "INFO"),
            (Level.Debug.shared, "DEBUG"),
            (Level.Trace.shared, "TRACE"),
        ]
        for (level, expected) in cases {
            #expect(level.asStr() == expected)
            let filter = level.toLevelFilter()
            #expect(filter.asStr() == expected)
            #expect(filter.toLevel() == level)
        }
        #expect(LevelFilter.Off.shared.asStr() == "OFF")
        #expect(LevelFilter.Off.shared.toLevel() == nil)
    }

    @Test
    func severityTransitionsClampAtBounds() {
        #expect(Level.Info.shared.incrementSeverity() == Level.Debug.shared)
        #expect(Level.Trace.shared.incrementSeverity() == Level.Trace.shared)
        #expect(Level.Info.shared.decrementSeverity() == Level.Warn.shared)
        #expect(Level.Error.shared.decrementSeverity() == Level.Error.shared)
        #expect(LevelFilter.Info.shared.incrementSeverity() == LevelFilter.Debug.shared)
        #expect(LevelFilter.Trace.shared.incrementSeverity() == LevelFilter.Trace.shared)
        #expect(LevelFilter.Info.shared.decrementSeverity() == LevelFilter.Warn.shared)
        #expect(LevelFilter.Error.shared.decrementSeverity() == LevelFilter.Off.shared)
        #expect(LevelFilter.Off.shared.decrementSeverity() == LevelFilter.Off.shared)
    }

    @Test
    func recordBuilderPreservesPayloadAndLocations() {
        let metadata = Metadata.Companion.shared.builder()
            .level(arg: Level.Debug.shared)
            .target(target: "myApp")
            .build()
        let record = RecordBuilder.Companion.shared.new()
            .args(args: ExportedKotlinPackages.io.github.kotlinmania.rustlang.core.fmt.Arguments.Companion.shared.fromStr(s: "hello"))
            .metadata(metadata: metadata)
            .modulePath(path: "foo")
            .file(file: "bar")
            .line(line: 30)
            .build()

        #expect(record.args().asStaticallyKnownStr() == "hello")
        #expect(record.args().toString() == "hello")
        #expect(record.level() == Level.Debug.shared)
        #expect(record.target() == "myApp")
        #expect(record.metadata().target() == "myApp")
        #expect(record.modulePath() == "foo")
        #expect(record.file() == "bar")
        #expect(record.line() == 30)
    }

    @Test
    func recordBuilderClearsLocationsWhenSetToNil() {
        let original = Record.Companion.shared.builder()
            .level(level: Level.Error.shared)
            .target(target: "myApp")
            .modulePathStatic(path: "foo")
            .fileStatic(file: "bar")
            .line(line: 30)
            .build()
        let cleared = Record.Companion.shared.builder()
            .level(level: Level.Warn.shared)
            .target(target: "updated")
            .modulePath(path: nil)
            .file(file: nil)
            .line(line: nil)
            .build()

        #expect(cleared.level() == Level.Warn.shared)
        #expect(cleared.target() == "updated")
        #expect(cleared.modulePath() == nil)
        #expect(cleared.file() == nil)
        #expect(cleared.line() == nil)
        #expect(original.level() == Level.Error.shared)
        #expect(original.target() == "myApp")
        #expect(original.modulePath() == "foo")
        #expect(original.file() == "bar")
        #expect(original.line() == 30)
    }
}
