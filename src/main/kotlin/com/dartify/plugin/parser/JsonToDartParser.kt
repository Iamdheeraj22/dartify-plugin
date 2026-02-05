package com.dartify.plugin.parser

import com.dartify.plugin.model.DartClass
import com.dartify.plugin.model.DartField
import com.dartify.plugin.model.DartType
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException

/**
 * Parser that converts JSON input into DartClass model.
 * Handles validation, type inference, and nested objects.
 */
class JsonToDartParser {

    /**
     * Parses JSON string into a DartClass model.
     *
     * @param jsonInput Raw JSON string
     * @param className Name for the root class
     * @param treatAllAsNullable If true, all fields will be marked as nullable (useful for null-safety)
     * @return ParseResult containing DartClass or error information
     */
    fun parse(jsonInput: String, className: String, treatAllAsNullable: Boolean = true): ParseResult<DartClass> {
        // Validate input
        if (jsonInput.isBlank()) {
            return ParseResult.Failure("JSON input is empty")
        }

        if (className.isBlank()) {
            return ParseResult.Failure("Class name is empty")
        }

        // Parse JSON
        val jsonElement = try {
            JsonParser.parseString(jsonInput)
        } catch (e: JsonSyntaxException) {
            return ParseResult.Failure(
                message = "Invalid JSON syntax: ${e.message ?: "Unknown error"}",
                line = extractLineNumber(e)
            )
        } catch (e: Exception) {
            return ParseResult.Failure("Failed to parse JSON: ${e.message ?: "Unknown error"}")
        }

        // Validate it's a JSON object (not array or primitive)
        if (!jsonElement.isJsonObject) {
            return ParseResult.Failure("Root JSON element must be an object, not ${getJsonType(jsonElement)}")
        }

        // Convert to DartClass
        return try {
            val dartClass = parseJsonObject(jsonElement.asJsonObject, className, treatAllAsNullable)
            ParseResult.Success(dartClass)
        } catch (e: Exception) {
            ParseResult.Failure("Error converting JSON to model: ${e.message ?: "Unknown error"}")
        }
    }

    /**
     * Parses a JsonObject into a DartClass.
     */
    private fun parseJsonObject(jsonObject: JsonObject, className: String, treatAllAsNullable: Boolean): DartClass {
        val fields = mutableListOf<DartField>()
        val nestedClasses = mutableListOf<DartClass>()

        jsonObject.entrySet().forEach { (key, value) ->
            val fieldName = sanitizeFieldName(key)
            val (fieldType, nestedClass) = inferType(value, fieldName.replaceFirstChar { it.uppercase() }, treatAllAsNullable)

            // Determine if field should be nullable:
            // - If value is null, it's always nullable (represented as dynamic)
            // - If treatAllAsNullable is true, make it nullable (unless it's explicitly null)
            // - Otherwise, not nullable
            val isNullable = if (value.isJsonNull) {
                true  // Explicitly null values are nullable
            } else {
                treatAllAsNullable  // Non-null values are nullable only if treatAllAsNullable is true
            }

            fields.add(DartField(
                name = fieldName,
                type = fieldType,
                isNullable = isNullable
            ))

            if (nestedClass != null) {
                nestedClasses.add(nestedClass)
            }
        }

        return DartClass(
            name = className,
            fields = fields,
            nestedClasses = nestedClasses
        )
    }

    /**
     * Infers Dart type from JSON value.
     * Returns the type and optional nested class definition.
     */
    private fun inferType(element: JsonElement, suggestedClassName: String, treatAllAsNullable: Boolean): Pair<DartType, DartClass?> {
        return when {
            element.isJsonNull -> DartType.NullType to null

            element.isJsonPrimitive -> {
                val primitive = element.asJsonPrimitive
                when {
                    primitive.isBoolean -> DartType.BoolType to null
                    primitive.isNumber -> {
                        // Determine if int or double
                        val number = primitive.asNumber
                        if (number.toDouble() == number.toLong().toDouble()) {
                            DartType.IntType to null
                        } else {
                            DartType.DoubleType to null
                        }
                    }
                    primitive.isString -> DartType.StringType to null
                    else -> DartType.DynamicType to null
                }
            }

            element.isJsonArray -> {
                val array = element.asJsonArray
                if (array.isEmpty) {
                    // Empty array - use dynamic
                    DartType.ListType(DartType.DynamicType) to null
                } else {
                    // Infer type from first element
                    val (elementType, nestedClass) = inferType(array[0], suggestedClassName, treatAllAsNullable)
                    DartType.ListType(elementType) to nestedClass
                }
            }

            element.isJsonObject -> {
                // Nested object - create a new class
                val nestedClass = parseJsonObject(element.asJsonObject, suggestedClassName, treatAllAsNullable)
                DartType.ObjectType(suggestedClassName) to nestedClass
            }

            else -> DartType.DynamicType to null
        }
    }

    /**
     * Sanitizes field name to be valid Dart identifier.
     */
    private fun sanitizeFieldName(name: String): String {
        // Remove invalid characters and convert to camelCase
        val sanitized = name
            .replace(Regex("[^a-zA-Z0-9_]"), "_")
            .let { if (it.firstOrNull()?.isDigit() == true) "_$it" else it }

        return if (sanitized.isBlank()) "field" else sanitized
    }

    /**
     * Extracts line number from JsonSyntaxException if available.
     */
    private fun extractLineNumber(exception: JsonSyntaxException): Int? {
        val message = exception.message ?: return null
        // Try to extract "line X" pattern
        val linePattern = Regex("line (\\d+)", RegexOption.IGNORE_CASE)
        return linePattern.find(message)?.groupValues?.get(1)?.toIntOrNull()
    }

    /**
     * Returns human-readable JSON type name.
     */
    private fun getJsonType(element: JsonElement): String = when {
        element.isJsonNull -> "null"
        element.isJsonPrimitive -> "primitive"
        element.isJsonArray -> "array"
        element.isJsonObject -> "object"
        else -> "unknown"
    }
}
