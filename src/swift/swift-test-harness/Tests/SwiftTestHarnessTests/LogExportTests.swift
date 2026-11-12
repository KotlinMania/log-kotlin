import Testing
import Log

@Suite
struct LogExportTests {
    @Test
    func levelNamesAndFilterConversions() {
        let cases: [(Level, String)] = [
            (.Error, "ERROR"),
            (.Warn, "WARN"),
            (.Info, "INFO"),
            (.Debug, "DEBUG"),
            (.Trace, "TRACE"),
        ]
        for (level, expected) in cases {
            #expect(level.asStr() == expected)
            #expect(level.toString() == expected)
            let filter = level.toLevelFilter()
            #expect(filter.asStr() == expected)
            #expect(filter.toLevel() == level)
        }
        #expect(LevelFilter.Off.asStr() == "OFF")
        #expect(LevelFilter.Off.toLevel() == nil)
    }

    @Test
    func severityTransitionsClampAtBounds() {
        #expect(Level.Info.incrementSeverity() == .Debug)
        #expect(Level.Trace.incrementSeverity() == .Trace)
        #expect(Level.Info.decrementSeverity() == .Warn)
        #expect(Level.Error.decrementSeverity() == .Error)
        #expect(LevelFilter.Info.incrementSeverity() == .Debug)
        #expect(LevelFilter.Trace.incrementSeverity() == .Trace)
        #expect(LevelFilter.Info.decrementSeverity() == .Warn)
        #expect(LevelFilter.Error.decrementSeverity() == .Off)
        #expect(LevelFilter.Off.decrementSeverity() == .Off)
    }

    @Test
    func recordBuilderPreservesPayloadAndLocations() {
        let metadata = Metadata.Companion.shared.builder()
            .level(arg: .Debug)
            .target(target: "myApp")
            .build()
        let record = RecordBuilder.Companion.shared.new()
            .args(args: Arguments(format: "hello", args: []))
            .metadata(metadata: metadata)
            .modulePath(path: "foo")
            .file(file: "bar")
            .line(line: 30)
            .build()

        #expect(record.args().format == "hello")
        #expect(record.args().toString() == "hello")
        #expect(record.level() == .Debug)
        #expect(record.target() == "myApp")
        #expect(record.metadata().target() == "myApp")
        #expect(record.modulePath() == "foo")
        #expect(record.file() == "bar")
        #expect(record.line() == 30)
    }

    @Test
    func recordToBuilderPreservesOriginalAndClearsLocations() {
        let original = Record.Companion.shared.builder()
            .level(level: .Error)
            .target(target: "myApp")
            .modulePathStatic(path: "foo")
            .fileStatic(file: "bar")
            .line(line: 30)
            .build()
        let updated = original.toBuilder()
            .level(level: .Warn)
            .target(target: "updated")
            .modulePath(path: nil)
            .file(file: nil)
            .line(line: nil)
            .build()

        #expect(updated.level() == .Warn)
        #expect(updated.target() == "updated")
        #expect(updated.modulePath() == nil)
        #expect(updated.file() == nil)
        #expect(updated.line() == nil)
        #expect(original.level() == .Error)
        #expect(original.target() == "myApp")
        #expect(original.modulePath() == "foo")
        #expect(original.file() == "bar")
        #expect(original.line() == 30)
    }
}
