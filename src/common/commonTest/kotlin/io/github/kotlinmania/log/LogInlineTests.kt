package io.github.kotlinmania.log

import io.github.kotlinmania.rustlang.core.fmt.Arguments
import io.github.kotlinmania.rustlang.core.result.Result

// A lightweight logging facade.
//
// The `log` crate provides a single logging API that abstracts over the
// actual logging implementation. Libraries can use the logging API provided
// by this crate, and the consumer of those libraries can choose the logging
// implementation that is most suitable for its use case.
//
// If no logging implementation is selected, the facade falls back to a "noop"
// implementation that ignores all log messages. The overhead in this case
// is very small - just an integer load, comparison and jump.
//
// A log request consists of a _target_, a _level_, and a _body_. A target is a
// string which defaults to the module path of the location of the log request,
// though that default may be overridden. Logger implementations typically use
// the target to filter requests based on some user configuration.
//
// # Usage
//
// The basic use of the log crate is through the five logging macros: [error],
// [warn], [info], [debug] and [trace]
// where `error` represents the highest-priority log messages
// and `trace` the lowest. The log messages are filtered by configuring
// the log level to exclude messages with a lower priority.
// Each of these macros accept format strings similarly to [println].
//
// [error]: ./macro.error.html
// [warn]: ./macro.warn.html
// [info]: ./macro.info.html
// [debug]: ./macro.debug.html
// [trace]: ./macro.trace.html
// [println]: https://doc.rust-lang.org/stable/std/macro.println.html
//
// Avoid writing expressions with side-effects in log statements. They may not be evaluated.
//
// ## In libraries
//
// Libraries should link only to the `log` crate, and use the provided
// macros to log whatever information will be useful to downstream consumers.
//
// ### Examples
//
// ```kotlin
// import io.github.kotlinmania.rustlang.core.result.Result
// import log.info
// import log.warn
//
// fun shaveTheYak(yak: Yak) {
//     info(target, "yakEvents", "Commencing yak shaving for {yak:?}")
//     while (true) {
//         run {
//             val matchVal = findARazor()
//             when (matchVal) { is Result.Ok -> {
//                 val razor = matchVal.okValue()
//                 info("Razor located: {razor}")
//                 yak.shave(razor)
//                 break
//             }; is Result.Err -> {
//                 val err = matchVal.errValue()
//                 warn("Unable to locate a razor: {err}, retrying")
//             } }
//         }
//     }
// }
// ```
//
// ## In executables
//
// Executables should choose a logging implementation and initialize it early in the
// runtime of the program. Logging implementations will typically include a
// function to do this. Any log messages generated before
// the implementation is initialized will be ignored.
//
// The executable itself may use the `log` crate to log as well.
//
// ### Warning
//
// The logging system may only be initialized once.
//
// ## Structured logging
//
// If you enable the `kv` feature you can associate structured values
// with your log records. If we take the example from before, we can include
// some additional context besides what's in the formatted message:
//
// ```kotlin
// import io.github.kotlinmania.rustlang.core.result.Result
// import log.info
// import log.warn
//
// fun shaveTheYak(yak: Yak) {
//     info(target, "yakEvents", yak, serde, "Commencing yak shaving")
//     while (true) {
//         run {
//             val matchVal = findARazor()
//             when (matchVal) { is Result.Ok -> {
//                 val razor = matchVal.okValue()
//                 info(razor, "Razor located")
//                 yak.shave(razor)
//                 break
//             }; is Result.Err -> {
//                 val e = matchVal.errValue()
//                 warn(e, err, "Unable to locate a razor, retrying")
//             } }
//         }
//     }
// }
// ```
//
// See the [kv] module documentation for more details.
//
// # Available logging implementations
//
// In order to produce log output executables have to use
// a logger implementation compatible with the facade.
// There are many available implementations to choose from,
// here are some of the most popular ones:
//
// * Simple minimal loggers:
//     * [envLogger]
//     * [colog]
//     * [simpleLogger]
//     * [simplelog]
//     * [prettyEnvLogger]
//     * [stderrlog]
//     * [flexiLogger]
//     * [callLogger]
//     * [std-logger]
//     * [structured-logger]
//     * [clangLog]
//     * [ftail]
// * Complex configurable frameworks:
//     * [log4rs]
//     * [logforth]
//     * [fern]
//     * [spdlog-rs]
// * Adaptors for other facilities:
//     * [syslog]
//     * [slog-stdlog]
//     * [systemd-journal-logger]
//     * [androidLog]
//     * [winDbgLogger]
//     * [dbLogger]
//     * [log-to-defmt]
//     * [logcontrol-log]
// * For WebAssembly binaries:
//     * [consoleLog]
// * For dynamic libraries:
//     * You may need to construct an FFI-safe wrapper over `log` to initialize in your libraries
// * Utilities:
//     * [logErr]
//     * [log-reload]
//     * [alterableLogger]
//
// # Implementing a Logger
//
// Loggers implement the [Log] trait. Here's a very basic example that simply
// logs all messages at the [`Error`][levelLink], [`Warn`][levelLink] or
// [`Info`][levelLink] levels to stdout:
//
// ```kotlin
// open class SimpleLogger : Log {
//     public override fun enabled(metadata: Metadata): Boolean {
//         return metadata.level() <= Level.Info
//     }
//
//     public override fun log(record: Record) {
//         if (this.enabled(record.metadata())) {
//             println("${record.level()} - ${record.args()}")
//         }
//     }
//
//     public override fun flush() {}
// }
// ```
//
// Loggers are installed by calling the [setLogger] function. The maximum
// log level also needs to be adjusted via the [setMaxLevel] function. The
// logging facade uses this as an optimization to improve performance of log
// messages at levels that are disabled. It's important to set it, as it
// defaults to [`Off`][filterLink], so no log messages will ever be captured!
// In the case of our example logger, we'll want to set the maximum log level
// to [`Info`][filterLink], since we ignore any [`Debug`][levelLink] or
// [`Trace`][levelLink] level log messages. A logging implementation should
// provide a function that wraps a call to [setLogger] and
// [setMaxLevel], handling initialization of the logger:
//
// ```kotlin
// import io.github.kotlinmania.rustlang.core.result.Result
//
// val LOGGER: SimpleLogger = SimpleLogger
// fun init(): Result<Unit, SetLoggerError> {
//     return Log.setLogger(LOGGER).map({ Log.setMaxLevel(LevelFilter.Info) })
// }
// ```
//
// Implementations that adjust their configurations at runtime should take care
// to adjust the maximum log level as well.
//
// # Use with `std`
//
// `setLogger` requires you to provide a `Log`, which can be hard to
// obtain if your logger depends on some runtime configuration. The
// `setBoxedLogger` function is available with the `std` Cargo feature. It is
// identical to `setLogger` except that it takes a `Holder<Log>` rather than a
// `Log`:
//
// ```kotlin
// import io.github.kotlinmania.rustlang.core.result.Result
//
// fun init(): Result<Unit, SetLoggerError> {
//     return Log.setBoxedLogger(SimpleLogger).map({ Log.setMaxLevel(LevelFilter.Info) })
// }
// ```
//
// # Compile time filters
//
// Log levels can be statically disabled at compile time by enabling one of these Cargo features:
//
// * `maxLevelOff`
// * `maxLevelError`
// * `maxLevelWarn`
// * `maxLevelInfo`
// * `maxLevelDebug`
// * `maxLevelTrace`
//
// Log invocations at disabled levels will be skipped and will not even be present in the
// resulting binary. These features control the value of the `STATIC_MAX_LEVEL` constant. The
// logging macros check this value before logging a message. By default, no levels are disabled.
//
// It is possible to override this level for release builds only with the following features:
//
// * `releaseMaxLevelOff`
// * `releaseMaxLevelError`
// * `releaseMaxLevelWarn`
// * `releaseMaxLevelInfo`
// * `releaseMaxLevelDebug`
// * `releaseMaxLevelTrace`
//
// Libraries should avoid using the max level features because they're global and can't be changed
// once they're set.
//
// For example, a crate can disable trace level logs in debug builds and trace, debug, and info
// level logs in release builds with the following configuration:
//
// ```toml
// [dependencies]
// log = { version = "0.4", features = ["maxLevelDebug", "releaseMaxLevelWarn"] }
// ```
// # Crate Feature Flags
//
// The following crate feature flags are available in addition to the filters. They are
// configured in your `Cargo.toml`.
//
// * `std` allows use of `std` crate instead of the default `core`. Enables using `std.error` and
//   `setBoxedLogger` functionality.
// * `serde` enables support for serialization and deserialization of `Level` and `LevelFilter`.
//
// ```toml
// [dependencies]
// log = { version = "0.4", features = ["std", "serde"] }
// ```
//
// # Version compatibility
//
// The 0.3 and 0.4 versions of the `log` crate are almost entirely compatible. Log messages
// made using `log` 0.3 will forward transparently to a logger implementation using `log` 0.4. Log
// messages made using `log` 0.4 will forward to a logger implementation using `log` 0.3, but the
// module path and file name information associated with the message will unfortunately be lost.
//
// [Log]: trait.Log.html
// [levelLink]: enum.Level.html
// [filterLink]: enum.LevelFilter.html
// [setLogger]: fn.setLogger.html
// [setMaxLevel]: fn.setMaxLevel.html
// [trySetLoggerRaw]: fn.trySetLoggerRaw.html
// [shutdownLoggerRaw]: fn.shutdownLoggerRaw.html
// [envLogger]: https://docs.rs/envLogger/ * /envLogger/
// [colog]: https://docs.rs/colog/ * /colog/
// [simpleLogger]: https://github.com/borntyping/rust-simpleLogger
// [simplelog]: https://github.com/drakulix/simplelog.rs
// [prettyEnvLogger]: https://docs.rs/prettyEnvLogger/ * /prettyEnvLogger/
// [stderrlog]: https://docs.rs/stderrlog/ * /stderrlog/
// [flexiLogger]: https://docs.rs/flexiLogger/ * /flexiLogger/
// [callLogger]: https://docs.rs/callLogger/ * /callLogger/
// [std-logger]: https://docs.rs/std-logger/ * /stdLogger/
// [syslog]: https://docs.rs/syslog/ * /syslog/
// [slog-stdlog]: https://docs.rs/slog-stdlog/ * /slogStdlog/
// [log4rs]: https://docs.rs/log4rs/ * /log4rs/
// [logforth]: https://docs.rs/logforth/ * /logforth/
// [fern]: https://docs.rs/fern/ * /fern/
// [spdlog-rs]: https://docs.rs/spdlog-rs/ * /spdlog/
// [systemd-journal-logger]: https://docs.rs/systemd-journal-logger/ * /systemdJournalLogger/
// [androidLog]: https://docs.rs/androidLog/ * /androidLog/
// [winDbgLogger]: https://docs.rs/winDbgLogger/ * /winDbgLogger/
// [dbLogger]: https://docs.rs/dbLogger/ * /dbLogger/
// [log-to-defmt]: https://docs.rs/log-to-defmt/ * /logToDefmt/
// [consoleLog]: https://docs.rs/consoleLog/ * /consoleLog/
// [structured-logger]: https://docs.rs/structured-logger/latest/structuredLogger/
// [logcontrol-log]: https://docs.rs/logcontrol-log/ * /logcontrolLog/
// [logErr]: https://docs.rs/logErr/ * /logErr/
// [log-reload]: https://docs.rs/log-reload/ * /logReload/
// [alterableLogger]: https://docs.rs/alterableLogger/ * /alterableLogger
// [clangLog]: https://docs.rs/clangLog/latest/clangLog
// [ftail]: https://docs.rs/ftail/latest/ftail

public class LogInlineTests {
    @kotlin.test.Test
    public fun testLevelfilterFromStr() {
        val tests =
            listOf(
                Pair("off", Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.Off)),
                Pair("error", Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.Error)),
                Pair("warn", Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.Warn)),
                Pair("info", Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.Info)),
                Pair("debug", Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.Debug)),
                Pair("trace", Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.Trace)),
                Pair("OFF", Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.Off)),
                Pair("ERROR", Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.Error)),
                Pair("WARN", Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.Warn)),
                Pair("INFO", Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.Info)),
                Pair("DEBUG", Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.Debug)),
                Pair("TRACE", Result.Ok<LevelFilter, ParseLevelError>(LevelFilter.Trace)),
                Pair("asdf", Result.Err<LevelFilter, ParseLevelError>(ParseLevelError(Unit))),
            )
        for ((s, expected) in tests) {
            check((expected).rustEquals(LevelFilter.fromStr(s)))
        }
    }

    @kotlin.test.Test
    public fun testLevelFromStr() {
        val tests =
            listOf(
                Pair("OFF", Result.Err<Level, ParseLevelError>(ParseLevelError(Unit))),
                Pair("error", Result.Ok<Level, ParseLevelError>(Level.Error)),
                Pair("warn", Result.Ok<Level, ParseLevelError>(Level.Warn)),
                Pair("info", Result.Ok<Level, ParseLevelError>(Level.Info)),
                Pair("debug", Result.Ok<Level, ParseLevelError>(Level.Debug)),
                Pair("trace", Result.Ok<Level, ParseLevelError>(Level.Trace)),
                Pair("ERROR", Result.Ok<Level, ParseLevelError>(Level.Error)),
                Pair("WARN", Result.Ok<Level, ParseLevelError>(Level.Warn)),
                Pair("INFO", Result.Ok<Level, ParseLevelError>(Level.Info)),
                Pair("DEBUG", Result.Ok<Level, ParseLevelError>(Level.Debug)),
                Pair("TRACE", Result.Ok<Level, ParseLevelError>(Level.Trace)),
                Pair("asdf", Result.Err<Level, ParseLevelError>(ParseLevelError(Unit))),
            )
        for ((s, expected) in tests) {
            check((expected).rustEquals(Level.fromStr(s)))
        }
    }

    @kotlin.test.Test
    public fun testLevelAsStr() {
        val tests = listOf(Pair(Level.Error, "ERROR"), Pair(Level.Warn, "WARN"), Pair(Level.Info, "INFO"), Pair(Level.Debug, "DEBUG"), Pair(Level.Trace, "TRACE"))
        for ((input, expected) in tests) {
            check(expected == input.asStr())
        }
    }

    @kotlin.test.Test
    public fun testLevelShow() {
        check("INFO" == Level.Info.toString())
        check("ERROR" == Level.Error.toString())
    }

    @kotlin.test.Test
    public fun testLevelfilterShow() {
        check("OFF" == LevelFilter.Off.toString())
        check("ERROR" == LevelFilter.Error.toString())
    }

    @kotlin.test.Test
    public fun testCrossCmp() {
        check(Level.Debug > LevelFilter.Error)
        check(LevelFilter.Warn < Level.Trace)
        check(LevelFilter.Off < Level.Error)
    }

    @kotlin.test.Test
    public fun testCrossEq() {
        check(Level.Error == LevelFilter.Error)
        check(LevelFilter.Off != Level.Error)
        check(Level.Trace == LevelFilter.Trace)
    }

    @kotlin.test.Test
    public fun testToLevel() {
        check(Level.Error == LevelFilter.Error.toLevel())
        check(null == LevelFilter.Off.toLevel())
        check(Level.Debug == LevelFilter.Debug.toLevel())
    }

    @kotlin.test.Test
    public fun testToLevelFilter() {
        check(LevelFilter.Error == Level.Error.toLevelFilter())
        check(LevelFilter.Trace == Level.Trace.toLevelFilter())
    }

    @kotlin.test.Test
    public fun testLevelFilterAsStr() {
        val tests =
            listOf(
                Pair(LevelFilter.Off, "OFF"),
                Pair(LevelFilter.Error, "ERROR"),
                Pair(LevelFilter.Warn, "WARN"),
                Pair(LevelFilter.Info, "INFO"),
                Pair(LevelFilter.Debug, "DEBUG"),
                Pair(LevelFilter.Trace, "TRACE"),
            )
        for ((input, expected) in tests) {
            check(expected == input.asStr())
        }
    }

    @kotlin.test.Test
    public fun testLevelUp() {
        val info = Level.Info
        val up = info.incrementSeverity()
        check(up == Level.Debug)
        val trace = Level.Trace
        val up1 = trace.incrementSeverity()
        // trace is already highest level
        check(up1 == trace)
    }

    @kotlin.test.Test
    public fun testLevelFilterUp() {
        val info = LevelFilter.Info
        val up = info.incrementSeverity()
        check(up == LevelFilter.Debug)
        val trace = LevelFilter.Trace
        val up1 = trace.incrementSeverity()
        // trace is already highest level
        check(up1 == trace)
    }

    @kotlin.test.Test
    public fun testLevelDown() {
        val info = Level.Info
        val down = info.decrementSeverity()
        check(down == Level.Warn)
        val error = Level.Error
        val down1 = error.decrementSeverity()
        // error is already lowest level
        check(down1 == error)
    }

    @kotlin.test.Test
    public fun testLevelFilterDown() {
        val info = LevelFilter.Info
        val down = info.decrementSeverity()
        check(down == LevelFilter.Warn)
        val error = LevelFilter.Error
        val down1 = error.decrementSeverity()
        check(down1 == LevelFilter.Off)
        // Off is already the lowest
        check(down1.decrementSeverity() == down1)
    }

    @kotlin.test.Test
    public fun testStaticMaxLevelDebug() {
        if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Off)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Error)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Warn)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Info)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Debug)
        } else {
            check(STATIC_MAX_LEVEL == LevelFilter.Trace)
        }
    }

    @kotlin.test.Test
    public fun testStaticMaxLevelRelease() {
        if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Off)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Error)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Warn)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Info)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Debug)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Trace)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Off)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Error)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Warn)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Info)
        } else if (false) {
            check(STATIC_MAX_LEVEL == LevelFilter.Debug)
        } else {
            check(STATIC_MAX_LEVEL == LevelFilter.Trace)
        }
    }

    @kotlin.test.Test
    public fun testMetadataBuilder() {
        val target = "myApp"
        val metadataTest =
            MetadataBuilder
                .new()
                .level(Level.Debug)
                .target(target)
                .build()
        check(metadataTest.level() == Level.Debug)
        check(metadataTest.target() == "myApp")
    }

    @kotlin.test.Test
    public fun testMetadataConvenienceBuilder() {
        val target = "myApp"
        val metadataTest =
            Metadata
                .builder()
                .level(Level.Debug)
                .target(target)
                .build()
        check(metadataTest.level() == Level.Debug)
        check(metadataTest.target() == "myApp")
    }

    @kotlin.test.Test
    public fun testRecordBuilder() {
        val target = "myApp"
        val metadata = MetadataBuilder.new().target(target).build()
        val fmtArgs = "hello"
        val recordTest =
            RecordBuilder
                .new()
                .args(Arguments.fromStr(fmtArgs))
                .metadata(metadata)
                .modulePath("foo")
                .file("bar")
                .line(30u)
                .build()
        check(recordTest.metadata().target() == "myApp")
        check(recordTest.modulePath() == "foo")
        check(recordTest.file() == "bar")
        check(recordTest.line() == 30u)
    }

    @kotlin.test.Test
    public fun testRecordConvenienceBuilder() {
        val target = "myApp"
        val metadata = Metadata.builder().target(target).build()
        val fmtArgs = "hello"
        val recordTest =
            Record
                .builder()
                .args(Arguments.fromStr(fmtArgs))
                .metadata(metadata)
                .modulePath("foo")
                .file("bar")
                .line(30u)
                .build()
        check(recordTest.target() == "myApp")
        check(recordTest.modulePath() == "foo")
        check(recordTest.file() == "bar")
        check(recordTest.line() == 30u)
    }

    @kotlin.test.Test
    public fun testRecordCompleteBuilder() {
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
        check(recordTest.target() == "myApp")
        check(recordTest.level() == Level.Error)
        check(recordTest.modulePath() == "foo")
        check(recordTest.file() == "bar")
        check(recordTest.line() == 30u)
    }

    // Test that the `implementation Log for Foo` blocks work
    // This test mostly operates on a type level, so failures will be compile errors
    @kotlin.test.Test
    public fun testForeignImpl() {
        fun <T : Log> assertIsLog() {}

        // Assert these statements for all T: Log + ?Sized
        fun <T : Log> forall() {
            assertIsLog<T>()
        }
        assertIsLog<Log>()
    }
}
