// port-lint: source macros.rs
package io.github.kotlinmania.log

public const val CFG_FEATURE_KV: Boolean = true

public const val CFG_FEATURE_KV_SVAL: Boolean = true

public const val CFG_FEATURE_KV_SERDE: Boolean = true

public const val CFG_FEATURE_KV_STD: Boolean = true

private const val LOG_TEMPLATE: String = "{ log(logger: logLogger(\$logger), target: \$target, \$lvl, \$(\$arg) +) }"

private const val LOG_TEMPLATE_1: String = "{ log(logger: logLogger(\$logger), target: privateApi.modulePath(), \$lvl, \$(\$arg) +) }"

private const val LOG_TEMPLATE_2: String = "{ log(logger: logLogger(logGlobalLogger), target: \$target, \$lvl, \$(\$arg) +) }"

private const val LOG_TEMPLATE_3: String = "{ log(logger: logLogger(logGlobalLogger), target: privateApi.modulePath(), \$lvl, \$(\$arg) +) }"

private const val LOG_TEMPLATE_ALT: String = "{ val lvl = \$lvl; ifBranch lvl <= StaticMaxLevel && lvl <= maxLevel() { privateApi.log(\$logger, privateApi.formatArgs(\$(\$arg) +), lvl, (\$target, privateApi.modulePath(), privateApi.loc()), [\$((logKey(\$key), logValue(\$key \$(: \$capture) * = \$(\$value) *))), +] asTarget &[unused],); } }"

private const val LOG_TEMPLATE_1_ALT: String = "{ val lvl = \$lvl; ifBranch lvl <= StaticMaxLevel && lvl <= maxLevel() { privateApi.log(\$logger, privateApi.formatArgs(\$(\$arg) +), lvl, (\$target, privateApi.modulePath(), privateApi.loc()), (),); } }"

private const val ERROR_TEMPLATE: String = "{ log(logger: logLogger(\$logger), target: \$target, Level.Error, \$(\$arg) +) }"

private const val ERROR_TEMPLATE_1: String = "{ log(logger: logLogger(\$logger), Level.Error, \$(\$arg) +) }"

private const val ERROR_TEMPLATE_2: String = "{ log(target: \$target, Level.Error, \$(\$arg) +) }"

private const val ERROR_TEMPLATE_3: String = "log(Level.Error, \$(\$arg) +)"

private const val WARN_TEMPLATE: String = "{ log(logger: logLogger(\$logger), target: \$target, Level.Warn, \$(\$arg) +) }"

private const val WARN_TEMPLATE_1: String = "{ log(logger: logLogger(\$logger), Level.Warn, \$(\$arg) +) }"

private const val WARN_TEMPLATE_2: String = "{ log(target: \$target, Level.Warn, \$(\$arg) +) }"

private const val WARN_TEMPLATE_3: String = "log(Level.Warn, \$(\$arg) +)"

private const val INFO_TEMPLATE: String = "{ log(logger: logLogger(\$logger), target: \$target, Level.Info, \$(\$arg) +) }"

private const val INFO_TEMPLATE_1: String = "{ log(logger: logLogger(\$logger), Level.Info, \$(\$arg) +) }"

private const val INFO_TEMPLATE_2: String = "{ log(target: \$target, Level.Info, \$(\$arg) +) }"

private const val INFO_TEMPLATE_3: String = "log(Level.Info, \$(\$arg) +)"

private const val DEBUG_TEMPLATE: String = "{ log(logger: logLogger(\$logger), target: \$target, Level.Debug, \$(\$arg) +) }"

private const val DEBUG_TEMPLATE_1: String = "{ log(logger: logLogger(\$logger), Level.Debug, \$(\$arg) +) }"

private const val DEBUG_TEMPLATE_2: String = "{ log(target: \$target, Level.Debug, \$(\$arg) +) }"

private const val DEBUG_TEMPLATE_3: String = "log(Level.Debug, \$(\$arg) +)"

private const val TRACE_TEMPLATE: String = "{ log(logger: logLogger(\$logger), target: \$target, Level.Trace, \$(\$arg) +) }"

private const val TRACE_TEMPLATE_1: String = "{ log(logger: logLogger(\$logger), Level.Trace, \$(\$arg) +) }"

private const val TRACE_TEMPLATE_2: String = "{ log(target: \$target, Level.Trace, \$(\$arg) +) }"

private const val TRACE_TEMPLATE_3: String = "log(Level.Trace, \$(\$arg) +)"

private const val LOG_ENABLED_TEMPLATE: String = "{ logEnabled(logger: logLogger(\$logger), target: \$target, \$lvl) }"

private const val LOG_ENABLED_TEMPLATE_1: String = "{ logEnabled(logger: logLogger(\$logger), target: privateApi.modulePath(), \$lvl) }"

private const val LOG_ENABLED_TEMPLATE_2: String = "{ logEnabled(logger: logLogger(logGlobalLogger), target: \$target, \$lvl) }"

private const val LOG_ENABLED_TEMPLATE_3: String = "{ logEnabled(logger: logLogger(logGlobalLogger), target: privateApi.modulePath(), \$lvl) }"

private const val LOG_ENABLED_TEMPLATE_ALT: String = "{ val lvl = \$lvl; lvl <= StaticMaxLevel && lvl <= maxLevel() && privateApi.enabled(\$logger, lvl, \$target) }"

private const val LOG_LOGGER_TEMPLATE: String = "{ privateApi.GlobalLogger }"

private const val LOG_LOGGER_TEMPLATE_1: String = "{ (\$logger) }"

private const val LOG_KEY_TEMPLATE: String = "compileError(\"key value support requires the `kv` feature of `log`\")"

private const val LOG_VALUE_TEMPLATE: String = "compileError(\"key value support requires the `kv` feature of `log`\")"

private const val LOG_VALUE_SVAL_TEMPLATE: String = "compileError(\"capturing values as `sval::Value` requites the `kv_sval` feature of `log`\")"

private const val LOG_VALUE_SERDE_TEMPLATE: String = "compileError(\"capturing values as `serde::Serialize` requites the `kv_serde` feature of `log`\")"

private const val LOG_VALUE_ERROR_TEMPLATE: String = "compileError(\"capturing values as `std::error::Error` requites the `kv_std` feature of `log`\")"

/**
 * The standard logging macro.
 *
 * This macro will generically log with the specified `Level` and `format`
 * based argument list.
 *
 * ```kotlin
 * import log.Level
 * import log.log
 *
 * val data = Pair(42, "Forty-two")
 * val privateData = "private"
 * log(Level.Error, "Received errors: {}, {}", data.first, data.second)
 * ```
 *
 * Optionally, you can specify a `target` argument to attach a specific target
 * to the log record. By default, the target is the module path of the caller.
 *
 * ```kotlin
 * import log.Level
 * import log.log
 *
 * val data = Pair(42, "Forty-two")
 * val privateData = "private"
 * log(target, "appEvents", Level.Error, "Received errors: {}, {}", data.first, data.second)
 * ```
 *
 * And optionally, you can specify a `logger` argument to use a specific logger
 * instead of the default global logger.
 *
 * ```kotlin
 * import log.Level
 * import log.Log
 * import log.log
 *
 * val data = Pair(42, "Forty-two")
 * val privateData = "private"
 * val myLogger = MyLogger()
 * log(logger, myLogger, Level.Error, "Received errors: {}, {}", data.first, data.second)
 * ```
 *
 * The `logger` argument accepts a value that implements the `Log` trait. The value
 * will be borrowed within the macro.
 *
 * Note that the global level set via Cargo features, or through `setMaxLevel` will
 * still apply, even when a custom logger is supplied with the `logger` argument.
 */

public fun log(logger: String = "", target: String = "", lvl: String = "", arg: String = "", clause: String = ""): String =
    when {
        clause == "logger target" && logger.isNotEmpty() && target.isNotEmpty() && lvl.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$target" to target, "\$lvl" to lvl, "\$arg" to arg).fold(LOG_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "logger" && logger.isNotEmpty() && lvl.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$lvl" to lvl, "\$arg" to arg).fold(LOG_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "target" && target.isNotEmpty() && lvl.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$target" to target, "\$lvl" to lvl, "\$arg" to arg).fold(LOG_TEMPLATE_2) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        lvl.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$lvl" to lvl, "\$arg" to arg).fold(LOG_TEMPLATE_3) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        else -> ""
    }

public fun logMacro(logger: String = "", target: String = "", lvl: String = "", key: String = "", capture: String = "", value: String = "", arg: String = "", clause: String = ""): String =
    when {
        clause == "logger target =" && logger.isNotEmpty() && target.isNotEmpty() && lvl.isNotEmpty() && key.isNotEmpty() && capture.isNotEmpty() && value.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$target" to target, "\$lvl" to lvl, "\$key" to key, "\$capture" to capture, "\$value" to value, "\$arg" to arg).fold(LOG_TEMPLATE_ALT) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "logger target" && logger.isNotEmpty() && target.isNotEmpty() && lvl.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$target" to target, "\$lvl" to lvl, "\$arg" to arg).fold(LOG_TEMPLATE_1_ALT) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        else -> ""
    }

/**
 * Logs a message at the error level.
 *
 * # Examples
 *
 * ```kotlin
 * import log.error
 *
 * val (errInfo, port) = Pair("No connection", 22)
 * error("Error: {errInfo} on port {port}")
 * error(target, "appEvents", "App Error: {errInfo}, Port: {port}")
 * error(logger, myLogger, "App Error: {errInfo}, Port: {port}")
 * ```
 */

public fun error(logger: String = "", target: String = "", arg: String = "", clause: String = ""): String =
    when {
        clause == "logger target" && logger.isNotEmpty() && target.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$target" to target, "\$arg" to arg).fold(ERROR_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "logger" && logger.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$arg" to arg).fold(ERROR_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "target" && target.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$target" to target, "\$arg" to arg).fold(ERROR_TEMPLATE_2) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        arg.isNotEmpty() -> ERROR_TEMPLATE_3.replace("\$arg", arg)
        else -> ""
    }

/**
 * Logs a message at the warn level.
 *
 * # Examples
 *
 * ```kotlin
 * import log.warn
 *
 * val warnDescription = "Invalid Input"
 * warn("Warning! {warnDescription}!")
 * warn(target, "inputEvents", "App received warning: {warnDescription}")
 * warn(logger, myLogger, "App received warning: {warnDescription}")
 * ```
 */

public fun warn(logger: String = "", target: String = "", arg: String = "", clause: String = ""): String =
    when {
        clause == "logger target" && logger.isNotEmpty() && target.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$target" to target, "\$arg" to arg).fold(WARN_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "logger" && logger.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$arg" to arg).fold(WARN_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "target" && target.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$target" to target, "\$arg" to arg).fold(WARN_TEMPLATE_2) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        arg.isNotEmpty() -> WARN_TEMPLATE_3.replace("\$arg", arg)
        else -> ""
    }

/**
 * Logs a message at the info level.
 *
 * # Examples
 *
 * ```kotlin
 * import log.info
 *
 * val connInfo = Connection(port = 40, speed = 3.20)
 * info("Connected to port {} at {} Mb/s", connInfo.port, connInfo.speed)
 * info(target, "connectionEvents", "Successful connection, port: {}, speed: {}", connInfo.port, connInfo.speed)
 * info(logger, myLogger, "Successful connection, port: {}, speed: {}", connInfo.port, connInfo.speed)
 * ```
 */

public fun info(logger: String = "", target: String = "", arg: String = "", clause: String = ""): String =
    when {
        clause == "logger target" && logger.isNotEmpty() && target.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$target" to target, "\$arg" to arg).fold(INFO_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "logger" && logger.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$arg" to arg).fold(INFO_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "target" && target.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$target" to target, "\$arg" to arg).fold(INFO_TEMPLATE_2) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        arg.isNotEmpty() -> INFO_TEMPLATE_3.replace("\$arg", arg)
        else -> ""
    }

/**
 * Logs a message at the debug level.
 *
 * # Examples
 *
 * ```kotlin
 * import log.debug
 *
 * val pos = Position(x = 3.234, y = -1.223)
 * debug("New position: x: {}, y: {}", pos.x, pos.y)
 * debug(target, "appEvents", "New position: x: {}, y: {}", pos.x, pos.y)
 * debug(logger, myLogger, "New position: x: {}, y: {}", pos.x, pos.y)
 * ```
 */

public fun debug(logger: String = "", target: String = "", arg: String = "", clause: String = ""): String =
    when {
        clause == "logger target" && logger.isNotEmpty() && target.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$target" to target, "\$arg" to arg).fold(DEBUG_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "logger" && logger.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$arg" to arg).fold(DEBUG_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "target" && target.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$target" to target, "\$arg" to arg).fold(DEBUG_TEMPLATE_2) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        arg.isNotEmpty() -> DEBUG_TEMPLATE_3.replace("\$arg", arg)
        else -> ""
    }

/**
 * Logs a message at the trace level.
 *
 * # Examples
 *
 * ```kotlin
 * import log.trace
 *
 * val pos = Position(x = 3.234, y = -1.223)
 * trace("Position is: x: {}, y: {}", pos.x, pos.y)
 * trace(target, "appEvents", "x is {} and y is {}", if (pos.x >= 0.0) {
 *     "positive"
 * } else {
 *     "negative"
 * }, if (pos.y >= 0.0) {
 *     "positive"
 * } else {
 *     "negative"
 * })
 * trace(logger, myLogger, "x is {} and y is {}", if (pos.x >= 0.0) {
 *     "positive"
 * } else {
 *     "negative"
 * }, if (pos.y >= 0.0) {
 *     "positive"
 * } else {
 *     "negative"
 * })
 * ```
 */

public fun trace(logger: String = "", target: String = "", arg: String = "", clause: String = ""): String =
    when {
        clause == "logger target" && logger.isNotEmpty() && target.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$target" to target, "\$arg" to arg).fold(TRACE_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "logger" && logger.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$logger" to logger, "\$arg" to arg).fold(TRACE_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "target" && target.isNotEmpty() && arg.isNotEmpty() -> arrayOf("\$target" to target, "\$arg" to arg).fold(TRACE_TEMPLATE_2) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        arg.isNotEmpty() -> TRACE_TEMPLATE_3.replace("\$arg", arg)
        else -> ""
    }

/**
 * Determines if a message logged at the specified level in that module will
 * be logged.
 *
 * This can be used to avoid expensive computation of log message arguments if
 * the message would be ignored anyway.
 *
 * # Examples
 *
 * ```kotlin
 * import log.Level
 * import log.debug
 * import log.logEnabled
 *
 * if (logEnabled(Level.Debug)) {
 *     val data = expensiveCall()
 *     debug("expensive debug data: {} {}", data.x, data.y)
 * }
 * if (logEnabled(target, "Global", Level.Debug)) {
 *     val data1 = expensiveCall()
 *     debug(target, "Global", "expensive debug data: {} {}", data1.x, data1.y)
 * }
 * if (logEnabled(logger, myLogger, Level.Debug)) {
 *     val data2 = expensiveCall()
 *     debug(target, "Global", "expensive debug data: {} {}", data2.x, data2.y)
 * }
 * ```
 *
 * This macro accepts the same `target` and `logger` arguments as [macro.log].
 */

public fun logEnabled(logger: String = "", target: String = "", lvl: String = "", clause: String = ""): String =
    when {
        clause == "logger target" && logger.isNotEmpty() && target.isNotEmpty() && lvl.isNotEmpty() -> arrayOf("\$logger" to logger, "\$target" to target, "\$lvl" to lvl).fold(LOG_ENABLED_TEMPLATE) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "logger" && logger.isNotEmpty() && lvl.isNotEmpty() -> arrayOf("\$logger" to logger, "\$lvl" to lvl).fold(LOG_ENABLED_TEMPLATE_1) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        clause == "target" && target.isNotEmpty() && lvl.isNotEmpty() -> arrayOf("\$target" to target, "\$lvl" to lvl).fold(LOG_ENABLED_TEMPLATE_2) { acc0, (k0, v0) -> acc0.replace(k0, v0) }
        lvl.isNotEmpty() -> LOG_ENABLED_TEMPLATE_3.replace("\$lvl", lvl)
        else -> ""
    }

public fun logEnabledMacro(logger: String = "", target: String = "", lvl: String = ""): String =
    arrayOf("\$logger" to logger, "\$target" to target, "\$lvl" to lvl).fold(LOG_ENABLED_TEMPLATE_ALT) { acc0, (k0, v0) -> acc0.replace(k0, v0) }

public fun logLogger(logger: String = "", clause: String = ""): String =
    when {
        clause == "logGlobalLogger" -> LOG_LOGGER_TEMPLATE
        logger.isNotEmpty() -> LOG_LOGGER_TEMPLATE_1.replace("\$logger", logger)
        else -> ""
    }

public fun logKey(args: String = ""): String =
    if (args.isEmpty()) {
        if (!CFG_FEATURE_KV) {
            LOG_KEY_TEMPLATE
        } else {
            ""
        }
    } else {
        if (!CFG_FEATURE_KV) {
            LOG_KEY_TEMPLATE
        } else {
            ""
        }
    }

public fun logValue(args: String = ""): String =
    if (args.isEmpty()) {
        if (!CFG_FEATURE_KV) {
            LOG_VALUE_TEMPLATE
        } else {
            ""
        }
    } else {
        if (!CFG_FEATURE_KV) {
            LOG_VALUE_TEMPLATE
        } else {
            ""
        }
    }

public fun logValueSval(args: String = ""): String =
    if (args.isEmpty()) {
        if (!CFG_FEATURE_KV_SVAL) {
            LOG_VALUE_SVAL_TEMPLATE
        } else {
            ""
        }
    } else {
        if (!CFG_FEATURE_KV_SVAL) {
            LOG_VALUE_SVAL_TEMPLATE
        } else {
            ""
        }
    }

public fun logValueSerde(args: String = ""): String =
    if (args.isEmpty()) {
        if (!CFG_FEATURE_KV_SERDE) {
            LOG_VALUE_SERDE_TEMPLATE
        } else {
            ""
        }
    } else {
        if (!CFG_FEATURE_KV_SERDE) {
            LOG_VALUE_SERDE_TEMPLATE
        } else {
            ""
        }
    }

public fun logValueError(args: String = ""): String =
    if (args.isEmpty()) {
        if (!CFG_FEATURE_KV_STD) {
            LOG_VALUE_ERROR_TEMPLATE
        } else {
            ""
        }
    } else {
        if (!CFG_FEATURE_KV_STD) {
            LOG_VALUE_ERROR_TEMPLATE
        } else {
            ""
        }
    }
