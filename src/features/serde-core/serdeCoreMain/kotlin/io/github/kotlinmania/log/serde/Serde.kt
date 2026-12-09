// port-lint: source serde.rs
package io.github.kotlinmania.log.serde

import io.github.kotlinmania.log.LOG_LEVEL_NAMES
import io.github.kotlinmania.log.Level
import io.github.kotlinmania.log.LevelFilter
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.str.fromUtf8
import io.github.kotlinmania.serde.de.Error
import io.github.kotlinmania.serdecore.de.Deserialize
import io.github.kotlinmania.serdecore.de.DeserializeSeed
import io.github.kotlinmania.serdecore.de.Deserializer
import io.github.kotlinmania.serdecore.de.EnumAccess
import io.github.kotlinmania.serdecore.de.Unexpected
import io.github.kotlinmania.serdecore.de.VariantAccess
import io.github.kotlinmania.serdecore.de.Visitor
import io.github.kotlinmania.serdecore.ser.Serialize
import io.github.kotlinmania.serdecore.ser.Serializer

public typealias Value = Level

// The Deserialize impls are handwritten to be case-insensitive using FromStr.
public fun <S> Level.serialize(serializer: S): Result<Ok, Error> where S : Serializer =
    when (this) {
        Level.Error -> serializer.serializeUnitVariant("Level", 0u, "ERROR")
        Level.Warn -> serializer.serializeUnitVariant("Level", 1u, "WARN")
        Level.Info -> serializer.serializeUnitVariant("Level", 2u, "INFO")
        Level.Debug -> serializer.serializeUnitVariant("Level", 3u, "DEBUG")
        Level.Trace -> serializer.serializeUnitVariant("Level", 4u, "TRACE")
    }

public fun <D> deserializeLevel(deserializer: D): Result<Level, Error> where D : Deserializer {
    open class LevelIdentifier : Visitor, DeserializeSeed {
        public override fun expecting(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
            run {
                formatter.append("log level")
                Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
            }

        public override fun <E> visitU64(v: ULong): Result<Level, E> where E : Error {
            val variant = when (val tryResult = (((LOG_LEVEL_NAMES).subList(1, (LOG_LEVEL_NAMES).size)).getOrNull(v.toInt())?.let { Result.Ok<String, E>(it) } ?: Result.Err<String, E>(Error.invalidValue(Unexpected.Unsigned(v), this)))) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Level, E>(tryResult.errValue()) }
            return this.visitStr(variant)
        }

        public override fun <E> visitStr(s: String): Result<Level, E> where E : Error {
            // Case-insensitive.
            return FromStr.fromStr(s).mapErr({ Error.unknownVariant(s, ((LOG_LEVEL_NAMES).subList(1, (LOG_LEVEL_NAMES).size))) })
        }

        public open fun <E> visitBytes(value: List<UByte>): Result<Level, E> where E : Error {
            val variant = when (val tryResult = fromUtf8(value).mapErr({ Error.invalidValue(Unexpected.Bytes(value), this) })) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Level, E>(tryResult.errValue()) }
            return this.visitStr(variant)
        }

        public open fun <D> deserialize(deserializer1: D): Result<Level, Error> where D : Deserializer = deserializer1.deserializeIdentifier(LevelIdentifier())
    }
    open class LevelEnum : Visitor {
        public override fun expecting(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
            run {
                formatter.append("log level")
                Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
            }

        public open fun <A> visitEnum(value: A): Result<Level, Error> where A : EnumAccess {
            val (level, variant) = when (val tryResult = value.variantSeed(LevelIdentifier())) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Level, Error>(tryResult.errValue()) }
            // Every variant is a unit variant.
            when (val tryResult = variant.unitVariant()) {
                is Result.Ok -> tryResult.okValue()
                is Result.Err -> return Result.Err<Level, Error>(tryResult.errValue())
            }
            return Result.Ok<Level, Error>(level)
        }
    }
    return deserializer.deserializeEnum("Level", ((LOG_LEVEL_NAMES).subList(1, (LOG_LEVEL_NAMES).size)), LevelEnum())
}

public fun <S> LevelFilter.serialize(serializer: S): Result<Ok, Error> where S : Serializer =
    when (this) {
        LevelFilter.Off -> serializer.serializeUnitVariant("LevelFilter", 0u, "OFF")
        LevelFilter.Error -> serializer.serializeUnitVariant("LevelFilter", 1u, "ERROR")
        LevelFilter.Warn -> serializer.serializeUnitVariant("LevelFilter", 2u, "WARN")
        LevelFilter.Info -> serializer.serializeUnitVariant("LevelFilter", 3u, "INFO")
        LevelFilter.Debug -> serializer.serializeUnitVariant("LevelFilter", 4u, "DEBUG")
        LevelFilter.Trace -> serializer.serializeUnitVariant("LevelFilter", 5u, "TRACE")
    }

public fun <D> deserializeLevelFilter(deserializer: D): Result<LevelFilter, Error> where D : Deserializer {
    open class LevelFilterIdentifier : Visitor, DeserializeSeed {
        public override fun expecting(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
            run {
                formatter.append("log level filter")
                Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
            }

        public override fun <E> visitU64(v: ULong): Result<LevelFilter, E> where E : Error {
            val variant = when (val tryResult = (LOG_LEVEL_NAMES.getOrNull(v.toInt())?.let { Result.Ok<String, E>(it) } ?: Result.Err<String, E>(Error.invalidValue(Unexpected.Unsigned(v), this)))) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<LevelFilter, E>(tryResult.errValue()) }
            return this.visitStr(variant)
        }

        public override fun <E> visitStr(s: String): Result<LevelFilter, E> where E : Error {
            // Case-insensitive.
            return FromStr.fromStr(s).mapErr({ Error.unknownVariant(s, LOG_LEVEL_NAMES) })
        }

        public open fun <E> visitBytes(value: List<UByte>): Result<LevelFilter, E> where E : Error {
            val variant = when (val tryResult = fromUtf8(value).mapErr({ Error.invalidValue(Unexpected.Bytes(value), this) })) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<LevelFilter, E>(tryResult.errValue()) }
            return this.visitStr(variant)
        }

        public open fun <D> deserialize(deserializer1: D): Result<LevelFilter, Error> where D : Deserializer = deserializer1.deserializeIdentifier(LevelFilterIdentifier())
    }
    open class LevelFilterEnum : Visitor {
        public override fun expecting(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
            run {
                formatter.append("log level filter")
                Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
            }

        public open fun <A> visitEnum(value: A): Result<LevelFilter, Error> where A : EnumAccess {
            val (levelFilter, variant) = when (val tryResult = value.variantSeed(LevelFilterIdentifier())) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<LevelFilter, Error>(tryResult.errValue()) }
            // Every variant is a unit variant.
            when (val tryResult = variant.unitVariant()) {
                is Result.Ok -> tryResult.okValue()
                is Result.Err -> return Result.Err<LevelFilter, Error>(tryResult.errValue())
            }
            return Result.Ok<LevelFilter, Error>(levelFilter)
        }
    }
    return deserializer.deserializeEnum("LevelFilter", LOG_LEVEL_NAMES, LevelFilterEnum())
}
