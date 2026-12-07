// port-lint: tests tests/integration.rs
package io.github.kotlinmania.log

import kotlin.test.Test
import kotlin.test.assertEquals

private class State {
    var lastLogLevel: Level? = null
    var lastLogLocation: UInt? = null
}

private class Logger(
    private val state: State,
) : Log {
    override fun enabled(metadata: Metadata): Boolean = true

    override fun log(record: Record) {
        state.lastLogLevel = record.level()
        state.lastLogLocation = record.line()
    }

    override fun flush() {}
}

class IntegrationTest {
    // These tests don't really make sense when static
    // max level filtering is applied.
    @Test
    fun testIntegration() {
        val me = State()
        val a = me
        val logger = Logger(me)

        testFilter(logger, a, LevelFilter.Off)
        testFilter(logger, a, LevelFilter.Error)
        testFilter(logger, a, LevelFilter.Warn)
        testFilter(logger, a, LevelFilter.Info)
        testFilter(logger, a, LevelFilter.Debug)
        testFilter(logger, a, LevelFilter.Trace)
    }

    private fun testFilter(logger: Log, a: State, filter: LevelFilter) {
        // Tests to ensure logs with a level beneath maxLevel are filtered out.
        setMaxLevel(filter)
        error(logger, formatArgs(""))
        last(a, t(Level.Error, filter))
        warn(logger, formatArgs(""))
        last(a, t(Level.Warn, filter))
        info(logger, formatArgs(""))
        last(a, t(Level.Info, filter))
        debug(logger, formatArgs(""))
        last(a, t(Level.Debug, filter))
        trace(logger, formatArgs(""))
        last(a, t(Level.Trace, filter))
    }

    private fun t(lvl: Level, filter: LevelFilter): Level? =
        if (lvl <= filter) lvl else null

    private fun last(state: State, expected: Level?) {
        val lvl = state.lastLogLevel
        state.lastLogLevel = null
        assertEquals(expected, lvl)
    }

    // testLineNumbers requires the unported canonical panic Location and compiler call-site lowering.
    // The logged line must be present and precede the following check's caller line by one.
}
