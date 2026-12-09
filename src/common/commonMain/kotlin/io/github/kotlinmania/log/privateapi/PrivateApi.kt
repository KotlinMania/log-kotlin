// port-lint: source __private_api.rs
package io.github.kotlinmania.log.privateapi

import io.github.kotlinmania.log.Level
import io.github.kotlinmania.log.Log
import io.github.kotlinmania.log.Metadata
import io.github.kotlinmania.log.Record
import io.github.kotlinmania.log.logger
import io.github.kotlinmania.rustlang.core.fmt.Arguments
import io.github.kotlinmania.rustlang.core.panic.location.Location

// WARNING: this is not part of the crate's public API and is subject to change at any time

public typealias Value = String

/**
 * Types for the `kv` argument.
 */
internal interface KVs {
    public fun intoKvs(): List<Pair<String, Value>>?
}

// Types for the `kv` argument.
internal fun List<Pair<String, Value>>.intoKvs(): List<Pair<String, Value>>? = this

internal fun Unit.intoKvs(): List<Pair<String, Value>>? = null

// Log implementation.

/**
 * The global logger proxy.
 */
public open class GlobalLogger : Log {
    public override fun enabled(metadata: Metadata): Boolean = logger().enabled(metadata)

    public override fun log(record: Record) {
        logger().log(record)
    }

    public override fun flush() {
        logger().flush()
    }

    public companion object
}

// Split from `log` to reduce generics and code size
internal fun <L : Log> logImpl(logger: L, args: Arguments, level: Level, tupleArg3: Triple<String, String, Location>, kvs: List<Pair<String, Value>>?) {
    val (target, modulePath, loc) = tupleArg3
    if (kvs != null) {
        error("key-value support is experimental and must be enabled using the `kv` feature")
    }
    val builder = Record.builder()
    builder
        .args(args)
        .level(level)
        .target(target)
        .modulePathStatic(modulePath)
        .fileStatic(loc.file())
        .line(loc.line())
    logger.log(builder.build())
}

public fun <K, L> log(logger: L, args: Arguments, level: Level, targetModulePathAndLoc: Triple<String, String, Location>, kvs: K, intoKvsKFn: (K) -> List<Pair<String, Value>>?) where L : Log {
    logImpl(logger, args, level, targetModulePathAndLoc, intoKvsKFn(kvs))
}

public fun <L : Log> enabled(logger: L, level: Level, target: String): Boolean =
    logger.enabled(
        Metadata
            .builder()
            .level(level)
            .target(target)
            .build(),
    )

public fun loc(): Location = Location.caller()
