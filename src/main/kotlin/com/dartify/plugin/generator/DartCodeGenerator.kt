package com.dartify.plugin.generator

import com.dartify.plugin.model.DartClass
import com.dartify.plugin.model.DartField
import com.dartify.plugin.model.DartType

/**
 * Generates Dart code from parsed JSON structure.
 * Produces properly formatted Dart classes with null-safety support.
 */
class DartCodeGenerator(
    private val enableNullSafety: Boolean = true
) {

    /**
     * Generates complete Dart code for a class and all its nested classes.
     *
     * @param dartClass The parsed class model
     * @return Generated Dart code as a String
     */
    fun generate(dartClass: DartClass): String {
        val builder = StringBuilder()

        // Generate all classes (main + nested)
        val allClasses = dartClass.getAllClasses()

        allClasses.forEachIndexed { index, clazz ->
            if (index > 0) {
                builder.append("\n\n")
            }
            builder.append(generateClass(clazz))
        }

        return builder.toString()
    }

    /**
     * Generates code for a single Dart class.
     */
    private fun generateClass(dartClass: DartClass): String {
        val builder = StringBuilder()

        // Class declaration
        builder.append("class ${dartClass.name} {\n")

        // Fields
        if (dartClass.fields.isNotEmpty()) {
            dartClass.fields.forEach { field ->
                builder.append("  ${generateField(field)}\n")
            }
            builder.append("\n")
        }

        // Constructor
        builder.append(generateConstructor(dartClass))
        builder.append("\n\n")

        // fromJson factory
        builder.append(generateFromJson(dartClass))
        builder.append("\n\n")

        // toJson method
        builder.append(generateToJson(dartClass))
        builder.append("\n")

        // Close class
        builder.append("}")

        return builder.toString()
    }

    /**
     * Generates a field declaration.
     */
    private fun generateField(field: DartField): String {
        val fieldName = field.toCamelCase()
        val typeString = formatType(field.type, field.isNullable)
        return "final $typeString $fieldName;"
    }

    /**
     * Generates the constructor.
     */
    private fun generateConstructor(dartClass: DartClass): String {
        if (dartClass.fields.isEmpty()) {
            return "  ${dartClass.name}();"
        }

        val builder = StringBuilder()
        builder.append("  ${dartClass.name}({\n")

        dartClass.fields.forEachIndexed { index, field ->
            val fieldName = field.toCamelCase()
            val isLast = index == dartClass.fields.size - 1

            // Add required/nullable modifier
            val modifier = if (field.isNullable || !enableNullSafety) {
                "this.$fieldName"
            } else {
                "required this.$fieldName"
            }

            builder.append("    $modifier")
            if (!isLast) {
                builder.append(",")
            }
            builder.append("\n")
        }

        builder.append("  });")

        return builder.toString()
    }

    /**
     * Generates the fromJson factory constructor.
     */
    private fun generateFromJson(dartClass: DartClass): String {
        val builder = StringBuilder()

        builder.append("  factory ${dartClass.name}.fromJson(Map<String, dynamic> json) {\n")
        builder.append("    return ${dartClass.name}(\n")

        dartClass.fields.forEachIndexed { index, field ->
            val fieldName = field.toCamelCase()
            val jsonKey = field.name
            val isLast = index == dartClass.fields.size - 1

            val valueExpression = generateJsonExtraction(field, jsonKey)

            builder.append("      $fieldName: $valueExpression")
            if (!isLast) {
                builder.append(",")
            }
            builder.append("\n")
        }

        builder.append("    );\n")
        builder.append("  }")

        return builder.toString()
    }

    /**
     * Generates the toJson method for serialization.
     */
    private fun generateToJson(dartClass: DartClass): String {
        val builder = StringBuilder()

        builder.append("  Map<String, dynamic> toJson() {\n")
        builder.append("    return {\n")

        dartClass.fields.forEachIndexed { index, field ->
            val fieldName = field.toCamelCase()
            val jsonKey = field.name
            val isLast = index == dartClass.fields.size - 1

            val valueExpression = generateJsonSerialization(field, fieldName)

            builder.append("      '$jsonKey': $valueExpression")
            if (!isLast) {
                builder.append(",")
            }
            builder.append("\n")
        }

        builder.append("    };\n")
        builder.append("  }")

        return builder.toString()
    }

    /**
     * Generates JSON extraction code for a field.
     */
    private fun generateJsonExtraction(field: DartField, jsonKey: String): String {
        return when (val type = field.type) {
            is DartType.StringType -> "json['$jsonKey'] as String${nullableOperator(field)}"
            is DartType.IntType -> "json['$jsonKey'] as int${nullableOperator(field)}"
            is DartType.DoubleType -> {
                // Handle both int and double from JSON
                if (field.isNullable) {
                    "(json['$jsonKey'] as num?)?.toDouble()"
                } else {
                    "(json['$jsonKey'] as num).toDouble()"
                }
            }
            is DartType.BoolType -> "json['$jsonKey'] as bool${nullableOperator(field)}"
            is DartType.NullType -> "null"
            is DartType.ListType -> generateListExtraction(type, jsonKey, field.isNullable)
            is DartType.ObjectType -> generateObjectExtraction(type, jsonKey, field.isNullable)
            is DartType.DynamicType -> "json['$jsonKey']"
        }
    }

    /**
     * Generates list extraction code.
     */
    private fun generateListExtraction(listType: DartType.ListType, jsonKey: String, isNullable: Boolean): String {
        return when (val elementType = listType.elementType) {
            is DartType.ObjectType -> {
                // List of objects - need to map with fromJson
                if (isNullable) {
                    "(json['$jsonKey'] as List<dynamic>?)?.map((e) => ${elementType.className}.fromJson(e as Map<String, dynamic>)).toList()"
                } else {
                    "(json['$jsonKey'] as List<dynamic>).map((e) => ${elementType.className}.fromJson(e as Map<String, dynamic>)).toList()"
                }
            }
            is DartType.StringType, is DartType.IntType, is DartType.BoolType -> {
                // List of primitives - simple cast
                val dartElementType = formatType(elementType, false)
                if (isNullable) {
                    "(json['$jsonKey'] as List<dynamic>?)?.cast<$dartElementType>()"
                } else {
                    "(json['$jsonKey'] as List<dynamic>).cast<$dartElementType>()"
                }
            }
            is DartType.DoubleType -> {
                // List of doubles - need to convert nums
                if (isNullable) {
                    "(json['$jsonKey'] as List<dynamic>?)?.map((e) => (e as num).toDouble()).toList()"
                } else {
                    "(json['$jsonKey'] as List<dynamic>).map((e) => (e as num).toDouble()).toList()"
                }
            }
            else -> {
                // Dynamic list
                if (isNullable) {
                    "json['$jsonKey'] as List<dynamic>?"
                } else {
                    "json['$jsonKey'] as List<dynamic>"
                }
            }
        }
    }

    /**
     * Generates object extraction code.
     */
    private fun generateObjectExtraction(objectType: DartType.ObjectType, jsonKey: String, isNullable: Boolean): String {
        return if (isNullable) {
            "json['$jsonKey'] != null ? ${objectType.className}.fromJson(json['$jsonKey'] as Map<String, dynamic>) : null"
        } else {
            "${objectType.className}.fromJson(json['$jsonKey'] as Map<String, dynamic>)"
        }
    }

    /**
     * Formats a Dart type with optional null-safety operator.
     */
    private fun formatType(type: DartType, isNullable: Boolean): String {
        val baseType = when (type) {
            is DartType.StringType -> "String"
            is DartType.IntType -> "int"
            is DartType.DoubleType -> "double"
            is DartType.BoolType -> "bool"
            is DartType.ListType -> "List<${formatType(type.elementType, false)}>"
            is DartType.ObjectType -> type.className
            is DartType.DynamicType -> "dynamic"
            is DartType.NullType -> "dynamic"
        }

        val nullOperator = if (isNullable && enableNullSafety && type !is DartType.DynamicType) "?" else ""
        return "$baseType$nullOperator"
    }

    /**
     * Returns the nullable operator for type casting.
     */
    private fun nullableOperator(field: DartField): String {
        return if (field.isNullable && enableNullSafety) "?" else ""
    }

    /**
     * Generates JSON serialization code for toJson method.
     */
    private fun generateJsonSerialization(field: DartField, fieldName: String): String {
        return when (val type = field.type) {
            is DartType.StringType, is DartType.IntType, is DartType.DoubleType, is DartType.BoolType, is DartType.DynamicType -> {
                // Primitives and dynamic - direct assignment
                fieldName
            }
            is DartType.NullType -> "null"
            is DartType.ListType -> generateListSerialization(type, fieldName, field.isNullable)
            is DartType.ObjectType -> generateObjectSerialization(type, fieldName, field.isNullable)
        }
    }

    /**
     * Generates list serialization code for toJson.
     */
    private fun generateListSerialization(listType: DartType.ListType, fieldName: String, isNullable: Boolean): String {
        return when (val elementType = listType.elementType) {
            is DartType.ObjectType -> {
                // List of objects - need to map with toJson
                if (isNullable) {
                    "$fieldName?.map((e) => e.toJson()).toList()"
                } else {
                    "$fieldName.map((e) => e.toJson()).toList()"
                }
            }
            else -> {
                // List of primitives or dynamic - direct assignment
                fieldName
            }
        }
    }

    /**
     * Generates object serialization code for toJson.
     */
    private fun generateObjectSerialization(objectType: DartType.ObjectType, fieldName: String, isNullable: Boolean): String {
        return if (isNullable) {
            "$fieldName?.toJson()"
        } else {
            "$fieldName.toJson()"
        }
    }
}
