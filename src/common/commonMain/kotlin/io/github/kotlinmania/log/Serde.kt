// port-lint: source serde.rs
package io.github.kotlinmania.log

import io.github.kotlinmania.serde.SerdeError
import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Deserialize
import io.github.kotlinmania.serdecore.de.DeserializeSeed
import io.github.kotlinmania.serdecore.de.Deserializer
import io.github.kotlinmania.serdecore.de.EnumAccess
import io.github.kotlinmania.serdecore.de.Unexpected
import io.github.kotlinmania.serdecore.de.Visitor

// The deserializers are handwritten so the level/filter names are accepted case-insensitively
// by routing through Level.fromStr / LevelFilter.fromStr.

private object LevelIdentifier : Visitor<Level>, DeserializeSeed<Level> {
    override fun expecting(): String = "log level"

    override fun visitU64(v: ULong): SerdeResult<Level> {
        val names = LOG_LEVEL_NAMES.slice(1 until LOG_LEVEL_NAMES.size)
        val idx = v.toInt()
        val variant =
            if (v <= Int.MAX_VALUE.toULong() && idx in names.indices) {
                names[idx]
            } else {
                return SerdeResult.failure(SerdeError.invalidValue(Unexpected.Unsigned(v), this))
            }
        return visitStr(variant)
    }

    override fun visitStr(v: String): SerdeResult<Level> {
        val names = LOG_LEVEL_NAMES.slice(1 until LOG_LEVEL_NAMES.size)
        return Level.fromStr(v).fold(
            onSuccess = { SerdeResult.success(it) },
            onFailure = { SerdeResult.failure(SerdeError.unknownVariant(v, names)) },
        )
    }

    override fun visitBytes(v: ByteArray): SerdeResult<Level> {
        val variant =
            try {
                v.decodeToString(throwOnInvalidSequence = true)
            } catch (_: Exception) {
                return SerdeResult.failure(SerdeError.invalidValue(Unexpected.Bytes(v), this))
            }
        return visitStr(variant)
    }

    override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<Level> =
        deserializer.deserializeIdentifier(this)
}

private object LevelEnum : Visitor<Level> {
    override fun expecting(): String = "log level"

    override fun <A> visitEnum(access: A): SerdeResult<Level> where A : EnumAccess {
        val (level, variant) =
            when (val res = access.variantSeed(LevelIdentifier)) {
                is SerdeResult.Success -> res.value
                is SerdeResult.Failure -> return SerdeResult.failure(res.error)
            }
        when (val unitRes = variant.unitVariant()) {
            is SerdeResult.Success -> Unit
            is SerdeResult.Failure -> return SerdeResult.failure(unitRes.error)
        }
        return SerdeResult.success(level)
    }
}

public object LevelDeserialize : Deserialize<Level> {
    override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<Level> {
        val names = LOG_LEVEL_NAMES.slice(1 until LOG_LEVEL_NAMES.size)
        return deserializer.deserializeEnum("Level", names, LevelEnum)
    }
}

private object LevelFilterIdentifier : Visitor<LevelFilter>, DeserializeSeed<LevelFilter> {
    override fun expecting(): String = "log level filter"

    override fun visitU64(v: ULong): SerdeResult<LevelFilter> {
        val names = LOG_LEVEL_NAMES.toList()
        val idx = v.toInt()
        val variant =
            if (v <= Int.MAX_VALUE.toULong() && idx in names.indices) {
                names[idx]
            } else {
                return SerdeResult.failure(SerdeError.invalidValue(Unexpected.Unsigned(v), this))
            }
        return visitStr(variant)
    }

    override fun visitStr(v: String): SerdeResult<LevelFilter> {
        val names = LOG_LEVEL_NAMES.toList()
        return LevelFilter.fromStr(v).fold(
            onSuccess = { SerdeResult.success(it) },
            onFailure = { SerdeResult.failure(SerdeError.unknownVariant(v, names)) },
        )
    }

    override fun visitBytes(v: ByteArray): SerdeResult<LevelFilter> {
        val variant =
            try {
                v.decodeToString(throwOnInvalidSequence = true)
            } catch (_: Exception) {
                return SerdeResult.failure(SerdeError.invalidValue(Unexpected.Bytes(v), this))
            }
        return visitStr(variant)
    }

    override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<LevelFilter> =
        deserializer.deserializeIdentifier(this)
}

private object LevelFilterEnum : Visitor<LevelFilter> {
    override fun expecting(): String = "log level filter"

    override fun <A> visitEnum(access: A): SerdeResult<LevelFilter> where A : EnumAccess {
        val (levelFilter, variant) =
            when (val res = access.variantSeed(LevelFilterIdentifier)) {
                is SerdeResult.Success -> res.value
                is SerdeResult.Failure -> return SerdeResult.failure(res.error)
            }
        when (val unitRes = variant.unitVariant()) {
            is SerdeResult.Success -> Unit
            is SerdeResult.Failure -> return SerdeResult.failure(unitRes.error)
        }
        return SerdeResult.success(levelFilter)
    }
}

public object LevelFilterDeserialize : Deserialize<LevelFilter> {
    override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<LevelFilter> {
        val names = LOG_LEVEL_NAMES.toList()
        return deserializer.deserializeEnum("LevelFilter", names, LevelFilterEnum)
    }
}
