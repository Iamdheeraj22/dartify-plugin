package com.dartify.plugin.model

/**
 * Represents a Dart class model generated from JSON.
 *
 * @property name Class name (PascalCase)
 * @property fields List of fields in the class
 * @property nestedClasses List of nested class definitions
 */
data class DartClass(
    val name: String,
    val fields: List<DartField>,
    val nestedClasses: List<DartClass> = emptyList()
) {
    /**
     * Returns all classes including this one and all nested classes recursively.
     */
    fun getAllClasses(): List<DartClass> {
        return listOf(this) + nestedClasses.flatMap { it.getAllClasses() }
    }
}
