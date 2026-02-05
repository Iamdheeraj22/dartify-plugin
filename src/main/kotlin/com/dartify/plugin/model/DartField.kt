package com.dartify.plugin.model

/**
 * Represents a field in a Dart class.
 *
 * @property name Field name (e.g., "userId", "userName")
 * @property type Dart type of the field
 * @property isNullable Whether the field can be null
 */
data class DartField(
    val name: String,
    val type: DartType,
    val isNullable: Boolean = false
) {
    /**
     * Returns the field name in camelCase format suitable for Dart.
     */
    fun toCamelCase(): String {
        if (name.isEmpty()) return name

        // Handle snake_case conversion
        return name.split('_', '-', ' ')
            .mapIndexed { index, part ->
                if (index == 0) {
                    part.lowercase()
                } else {
                    part.lowercase().replaceFirstChar { it.uppercase() }
                }
            }
            .joinToString("")
    }
}
