// port-lint: source __private_api.rs
@file:OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)

package io.github.kotlinmania.log

import io.github.kotlinmania.log.kv.Key
import io.github.kotlinmania.log.kv.Source
import io.github.kotlinmania.log.kv.Value
import io.github.kotlinmania.log.kv.asSource
import kotlin.native.HiddenFromObjC

/**
 * WARNING: this is not part of the public API and is subject to change at any time.
 *
 * Every public declaration in this file is annotated `@HiddenFromObjC`. The
 * file exists so the `log!`/`error!`/`warn!`-style Kotlin macros can compile;
 * Swift Export does not need it, and exporting it pulls in the
 * `kotlin.Array<Any?>` and `kotlin.Pair` stdlib bridges (via `vararg Any?`,
 * `List<Pair<...>>`, and `Triple`) which fail `-Werror`.
 */

@HiddenFromObjC
public fun formatArgs(format: String, vararg args: Any?): Arguments = Arguments(format, args.toList())

@HiddenFromObjC
public fun modulePath(): String = "<module-path>"

@HiddenFromObjC
public fun stringify(value: Any?): String = value.toString()

// Types for the `kv` argument.

internal sealed interface KVs {
    public fun intoKvs(): Source?

    public data class Slice(
        private val kvs: List<Pair<String, Value>>,
    ) : KVs {
        override fun intoKvs(): Source = kvs.intoSource()
    }

    public data object Empty : KVs {
        override fun intoKvs(): Source? = null
    }
}

private fun List<Pair<String, Value>>.intoSource(): Source =
    Source { visitor ->
        for ((key, value) in this) {
            visitor.visitPair(Key.fromStr(key), value).getOrElse { return@Source Result.failure(it) }
        }
        Result.success(Unit)
    }

// Log implementation.

/**
 * The global logger proxy.
 */
@HiddenFromObjC
public class GlobalLogger : Log {
    override fun enabled(metadata: Metadata): Boolean = logger().enabled(metadata)

    override fun log(record: Record) {
        logger().log(record)
    }

    override fun flush() {
        logger().flush()
    }
}

// Split from `log` to reduce generics and code size
private fun <L : Log> logImpl(
    logger: L,
    args: Arguments,
    level: Level,
    targetModulePathAndLoc: Triple<String, String, Location>,
    kvs: Source?,
) {
    val (target, modulePath, loc) = targetModulePathAndLoc

    val builder =
        Record
            .builder()
            .args(args)
            .level(level)
            .target(target)
            .modulePathStatic(modulePath)
            .fileStatic(loc.file)
            .line(loc.line)
            .keyValues(kvs.asSource())

    logger.log(builder.build())
}

internal fun <L : Log> log(
    logger: L,
    args: Arguments,
    level: Level,
    targetModulePathAndLoc: Triple<String, String, Location>,
    kvs: KVs,
) {
    logImpl(
        logger,
        args,
        level,
        targetModulePathAndLoc,
        kvs.intoKvs(),
    )
}

@HiddenFromObjC
public fun <L : Log> enabled(logger: L, level: Level, target: String): Boolean =
    logger.enabled(
        Metadata
            .builder()
            .level(level)
            .target(target)
            .build(),
    )

@HiddenFromObjC
public fun loc(): Location = Location.caller()

@HiddenFromObjC
public fun <V : io.github.kotlinmania.log.kv.ToValue> captureToValue(v: V): Value = v.toValue()

@HiddenFromObjC
public fun captureDebug(v: Any?): Value = Value.fromDebug(v)

@HiddenFromObjC
public fun captureDisplay(v: Any?): Value = Value.fromDisplay(v)

@HiddenFromObjC
public fun captureError(v: Throwable): Value = Value.fromDynError(v)

// captureSval and captureSerde are omitted because they depend on external crates (sval, serde_core).
