package com.dartify.plugin.parser

/**
 * Result type for JSON parsing operations.
 * Provides type-safe error handling without exceptions.
 */
sealed class ParseResult<out T> {
    /**
     * Successful parsing result with value.
     */
    data class Success<T>(val value: T) : ParseResult<T>()

    /**
     * Failed parsing result with error information.
     *
     * @property message Human-readable error message
     * @property line Line number where error occurred (if available)
     * @property column Column number where error occurred (if available)
     */
    data class Failure(
        val message: String,
        val line: Int? = null,
        val column: Int? = null
    ) : ParseResult<Nothing>() {
        override fun toString(): String {
            val location = if (line != null && column != null) {
                " at line $line, column $column"
            } else if (line != null) {
                " at line $line"
            } else {
                ""
            }
            return "Parse Error$location: $message"
        }
    }

    /**
     * Returns true if this is a Success result.
     */
    fun isSuccess(): Boolean = this is Success

    /**
     * Returns true if this is a Failure result.
     */
    fun isFailure(): Boolean = this is Failure

    /**
     * Returns the value if Success, or null if Failure.
     */
    fun getOrNull(): T? = when (this) {
        is Success -> value
        is Failure -> null
    }

    /**
     * Maps the success value to a new type.
     */
    inline fun <R> map(transform: (T) -> R): ParseResult<R> = when (this) {
        is Success -> Success(transform(value))
        is Failure -> this
    }

    /**
     * FlatMaps the success value to a new ParseResult.
     */
    inline fun <R> flatMap(transform: (T) -> ParseResult<R>): ParseResult<R> = when (this) {
        is Success -> transform(value)
        is Failure -> this
    }
}
