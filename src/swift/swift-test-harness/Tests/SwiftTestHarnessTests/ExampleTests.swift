import Testing
import Log

@Suite
struct LogMetadataExportTests {
    @Test
    func metadataBuilderPreservesLevelAndTarget() {
        let defaults = Metadata.Companion.shared.builder().build()
        #expect(defaults.level() == .Info)
        #expect(defaults.target() == "")

        let metadata = MetadataBuilder.Companion.shared.new()
            .level(arg: .Debug)
            .target(target: "myApp")
            .build()
        #expect(metadata.level() == .Debug)
        #expect(metadata.target() == "myApp")
    }

    @Test
    func metadataBuilderBuildPreservesOriginalSnapshot() {
        let builder = Metadata.Companion.shared.builder()
            .level(arg: .Warn)
            .target(target: "original")
        let original = builder.build()
        let updated = builder
            .level(arg: .Error)
            .target(target: "updated")
            .build()

        #expect(updated.level() == .Error)
        #expect(updated.target() == "updated")
        #expect(original.level() == .Warn)
        #expect(original.target() == "original")
    }
}
