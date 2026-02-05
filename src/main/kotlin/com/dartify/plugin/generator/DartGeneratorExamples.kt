package com.dartify.plugin.generator

import com.dartify.plugin.model.DartClass
import com.dartify.plugin.model.DartField
import com.dartify.plugin.model.DartType

/**
 * Demonstrates the Dart code generator output.
 * Shows examples of generated code for various scenarios.
 */
object DartGeneratorExamples {

    /**
     * Example 1: Simple user class with primitives.
     */
    fun simpleUserExample(): String {
        val dartClass = DartClass(
            name = "User",
            fields = listOf(
                DartField("name", DartType.StringType, false),
                DartField("age", DartType.IntType, false),
                DartField("email", DartType.StringType, true)
            )
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        return generator.generate(dartClass)
    }

    /**
     * Example 2: Product with nested category.
     */
    fun nestedObjectExample(): String {
        val categoryClass = DartClass(
            name = "Category",
            fields = listOf(
                DartField("id", DartType.IntType, false),
                DartField("name", DartType.StringType, false)
            )
        )

        val productClass = DartClass(
            name = "Product",
            fields = listOf(
                DartField("id", DartType.IntType, false),
                DartField("title", DartType.StringType, false),
                DartField("price", DartType.DoubleType, false),
                DartField("category", DartType.ObjectType("Category"), false)
            ),
            nestedClasses = listOf(categoryClass)
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        return generator.generate(productClass)
    }

    /**
     * Example 3: API response with list of items.
     */
    fun listOfObjectsExample(): String {
        val userClass = DartClass(
            name = "User",
            fields = listOf(
                DartField("id", DartType.IntType, false),
                DartField("username", DartType.StringType, false)
            )
        )

        val responseClass = DartClass(
            name = "ApiResponse",
            fields = listOf(
                DartField("success", DartType.BoolType, false),
                DartField("users", DartType.ListType(DartType.ObjectType("User")), false)
            ),
            nestedClasses = listOf(userClass)
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        return generator.generate(responseClass)
    }

    /**
     * Example 4: Complex nested structure.
     */
    fun complexNestedExample(): String {
        val addressClass = DartClass(
            name = "Address",
            fields = listOf(
                DartField("street", DartType.StringType, false),
                DartField("city", DartType.StringType, false),
                DartField("zipCode", DartType.StringType, false)
            )
        )

        val companyClass = DartClass(
            name = "Company",
            fields = listOf(
                DartField("name", DartType.StringType, false),
                DartField("address", DartType.ObjectType("Address"), false)
            ),
            nestedClasses = listOf(addressClass)
        )

        val employeeClass = DartClass(
            name = "Employee",
            fields = listOf(
                DartField("id", DartType.IntType, false),
                DartField("fullName", DartType.StringType, false),
                DartField("email", DartType.StringType, true),
                DartField("company", DartType.ObjectType("Company"), false)
            ),
            nestedClasses = listOf(companyClass)
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        return generator.generate(employeeClass)
    }
}

/**
 * Main function to print examples (for manual testing/demonstration).
 */
fun main() {
    println("=".repeat(60))
    println("EXAMPLE 1: Simple User Class")
    println("=".repeat(60))
    println(DartGeneratorExamples.simpleUserExample())
    println()

    println("=".repeat(60))
    println("EXAMPLE 2: Nested Object (Product with Category)")
    println("=".repeat(60))
    println(DartGeneratorExamples.nestedObjectExample())
    println()

    println("=".repeat(60))
    println("EXAMPLE 3: List of Objects (API Response)")
    println("=".repeat(60))
    println(DartGeneratorExamples.listOfObjectsExample())
    println()

    println("=".repeat(60))
    println("EXAMPLE 4: Complex Nested Structure (Employee)")
    println("=".repeat(60))
    println(DartGeneratorExamples.complexNestedExample())
}
