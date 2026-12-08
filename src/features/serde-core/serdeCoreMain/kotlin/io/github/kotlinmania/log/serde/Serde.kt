// port-lint: source serde.rs
package io.github.kotlinmania.log.serde

import io.github.kotlinmania.log.LOG_LEVEL_NAMES
import io.github.kotlinmania.log.Level
import io.github.kotlinmania.log.LevelFilter
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.str.fromUtf8
import io.github.kotlinmania.serde.de.Deserialize
import io.github.kotlinmania.serde.de.DeserializeSeed
import io.github.kotlinmania.serde.de.Deserializer
import io.github.kotlinmania.serde.de.EnumAccess
import io.github.kotlinmania.serde.de.Error
import io.github.kotlinmania.serde.de.Unexpected
import io.github.kotlinmania.serde.de.VariantAccess
import io.github.kotlinmania.serde.de.Visitor
import io.github.kotlinmania.serde.ser.Serialize
import io.github.kotlinmania.serde.ser.Serializer

public typealias Value = Level

// The Deserialize impls are handwritten to be case-insensitive using FromStr.
public fun <S> Level.serialize(serializer: S): Result<Ok, Error> where S : Serializer =
    when (this) {
        Level.Error -> serializer.serializeUnitVariant("Level", 0, "ERROR")
        Level.Warn -> serializer.serializeUnitVariant("Level", 1, "WARN")
        Level.Info -> serializer.serializeUnitVariant("Level", 2, "INFO")
        Level.Debug -> serializer.serializeUnitVariant("Level", 3, "DEBUG")
        Level.Trace -> serializer.serializeUnitVariant("Level", 4, "TRACE")
    }

public fun <D> deserializeLevel(deserializer: D): Result<Level, Error> where D : Deserializer {
    open class LevelIdentifier : Visitor, DeserializeSeed {
        public open fun expecting(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { formatter.append("log level"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

        public open fun <E> visitU64(v: ULong): Result<Level, E> where E : Error {
            val variant = when (val tryResult = (((LOG_LEVEL_NAMES).subList(1, (LOG_LEVEL_NAMES).size)).getOrNull(v.toInt())?.let { Result.Ok<String, E>(it) } ?: Result.Err<String, E>(Error.invalidValue(Unexpected.Unsigned(v), this)))) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Level, E>(tryResult.errValue()) }
            return this.visitStr(variant)
        }

        public open fun <E> visitStr(s: String): Result<Level, E> where E : Error {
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
        public open fun expecting(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { formatter.append("log level"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

        public open fun <A> visitEnum(value: A): Result<Level, Error> where A : EnumAccess {
            val (level, variant) = when (val tryResult = value.variantSeed(LevelIdentifier())) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Level, Error>(tryResult.errValue()) }
            // Every variant is a unit variant.
            when (val tryResult = variant.unitVariant()) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<Level, Error>(tryResult.errValue()) }
            return Result.Ok<Level, Error>(level)
        }
    }
    return deserializer.deserializeEnum("Level", ((LOG_LEVEL_NAMES).subList(1, (LOG_LEVEL_NAMES).size)), LevelEnum())
}

public fun <S> LevelFilter.serialize(serializer: S): Result<Ok, Error> where S : Serializer =
    when (this) {
        LevelFilter.Off -> serializer.serializeUnitVariant("LevelFilter", 0, "OFF")
        LevelFilter.Error -> serializer.serializeUnitVariant("LevelFilter", 1, "ERROR")
        LevelFilter.Warn -> serializer.serializeUnitVariant("LevelFilter", 2, "WARN")
        LevelFilter.Info -> serializer.serializeUnitVariant("LevelFilter", 3, "INFO")
        LevelFilter.Debug -> serializer.serializeUnitVariant("LevelFilter", 4, "DEBUG")
        LevelFilter.Trace -> serializer.serializeUnitVariant("LevelFilter", 5, "TRACE")
    }

public fun <D> deserializeLevelFilter(deserializer: D): Result<LevelFilter, Error> where D : Deserializer {
    open class LevelFilterIdentifier : Visitor, DeserializeSeed {
        public open fun expecting(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { formatter.append("log level filter"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

        public open fun <E> visitU64(v: ULong): Result<LevelFilter, E> where E : Error {
            val variant = when (val tryResult = (LOG_LEVEL_NAMES.getOrNull(v.toInt())?.let { Result.Ok<String, E>(it) } ?: Result.Err<String, E>(Error.invalidValue(Unexpected.Unsigned(v), this)))) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<LevelFilter, E>(tryResult.errValue()) }
            return this.visitStr(variant)
        }

        public open fun <E> visitStr(s: String): Result<LevelFilter, E> where E : Error {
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
        public open fun expecting(formatter: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> = run { formatter.append("log level filter"); Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit) }

        public open fun <A> visitEnum(value: A): Result<LevelFilter, Error> where A : EnumAccess {
            val (levelFilter, variant) = when (val tryResult = value.variantSeed(LevelFilterIdentifier())) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<LevelFilter, Error>(tryResult.errValue()) }
            // Every variant is a unit variant.
            when (val tryResult = variant.unitVariant()) { is Result.Ok -> tryResult.okValue(); is Result.Err -> return Result.Err<LevelFilter, Error>(tryResult.errValue()) }
            return Result.Ok<LevelFilter, Error>(levelFilter)
        }
    }
    return deserializer.deserializeEnum("LevelFilter", LOG_LEVEL_NAMES, LevelFilterEnum())
}
