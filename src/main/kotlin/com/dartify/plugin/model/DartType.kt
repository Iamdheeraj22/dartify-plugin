package com.dartify.plugin.model

/**
 * Represents Dart types in the internal model.
 * Used to map JSON values to Dart type system.
 */
sealed class DartType {
    /** Dart String type */
    data object StringType : DartType() {
        override fun toString(): String = "String"
    }

    /** Dart int type */
    data object IntType : DartType() {
        override fun toString(): String = "int"
    }

    /** Dart double type */
    data object DoubleType : DartType() {
        override fun toString(): String = "double"
    }

    /** Dart bool type */
    data object BoolType : DartType() {
        override fun toString(): String = "bool"
    }

    /** Dart List type with element type */
    data class ListType(val elementType: DartType) : DartType() {
        override fun toString(): String = "List<$elementType>"
    }

    /** Dart custom class/object type */
    data class ObjectType(val className: String) : DartType() {
        override fun toString(): String = className
    }

    /** Represents dynamic/unknown type when type cannot be determined */
    data object DynamicType : DartType() {
        override fun toString(): String = "dynamic"
    }

    /** Represents null values */
    data object NullType : DartType() {
        override fun toString(): String = "Null"
    }
}
