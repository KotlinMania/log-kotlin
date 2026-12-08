import Testing
import Log

@Suite
struct LogMetadataExportTests {
    @Test
    func metadataBuilderPreservesLevelAndTarget() {
        let defaults = Metadata.Companion.shared.builder().build()
        #expect(defaults.level() == Level.Info.shared)
        #expect(defaults.target() == "")

        let metadata = MetadataBuilder.Companion.shared.new()
            .level(arg: Level.Debug.shared)
            .target(target: "myApp")
            .build()
        #expect(metadata.level() == Level.Debug.shared)
        #expect(metadata.target() == "myApp")
    }

    @Test
    func metadataBuilderBuildPreservesFields() {
        let first = Metadata.Companion.shared.builder()
            .level(arg: Level.Warn.shared)
            .target(target: "original")
            .build()
        let second = Metadata.Companion.shared.builder()
            .level(arg: Level.Error.shared)
            .target(target: "updated")
            .build()

        #expect(second.level() == Level.Error.shared)
        #expect(second.target() == "updated")
        #expect(first.level() == Level.Warn.shared)
        #expect(first.target() == "original")
    }
}
