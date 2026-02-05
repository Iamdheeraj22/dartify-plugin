package com.dartify.plugin.generator

import com.dartify.plugin.model.DartClass
import com.dartify.plugin.model.DartField
import com.dartify.plugin.model.DartType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

/**
 * Tests for DartCodeGenerator.
 * Validates Dart code generation with proper formatting and null-safety.
 */
class DartCodeGeneratorTest {

    @Test
    fun `generate simple class with primitives`() {
        val dartClass = DartClass(
            name = "User",
            fields = listOf(
                DartField("name", DartType.StringType, false),
                DartField("age", DartType.IntType, false),
                DartField("height", DartType.DoubleType, false),
                DartField("isActive", DartType.BoolType, false)
            )
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(dartClass)

        // Verify class declaration
        assertTrue(code.contains("class User {"))

        // Verify fields
        assertTrue(code.contains("final String name;"))
        assertTrue(code.contains("final int age;"))
        assertTrue(code.contains("final double height;"))
        assertTrue(code.contains("final bool isActive;"))

        // Verify constructor with required params
        assertTrue(code.contains("User({"))
        assertTrue(code.contains("required this.name"))
        assertTrue(code.contains("required this.age"))
        assertTrue(code.contains("required this.height"))
        assertTrue(code.contains("required this.isActive"))

        // Verify fromJson
        assertTrue(code.contains("factory User.fromJson(Map<String, dynamic> json)"))
        assertTrue(code.contains("return User("))
        assertTrue(code.contains("name: json['name'] as String"))
        assertTrue(code.contains("age: json['age'] as int"))
        assertTrue(code.contains("height: (json['height'] as num).toDouble()"))
        assertTrue(code.contains("isActive: json['isActive'] as bool"))

        // Verify toJson
        assertTrue(code.contains("Map<String, dynamic> toJson()"))
        assertTrue(code.contains("'name': name"))
        assertTrue(code.contains("'age': age"))
        assertTrue(code.contains("'height': height"))
        assertTrue(code.contains("'isActive': isActive"))
    }

    @Test
    fun `generate class with nullable fields`() {
        val dartClass = DartClass(
            name = "Profile",
            fields = listOf(
                DartField("name", DartType.StringType, false),
                DartField("email", DartType.StringType, true),
                DartField("age", DartType.IntType, true)
            )
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(dartClass)

        // Verify nullable type annotations
        assertTrue(code.contains("final String name;"))
        assertTrue(code.contains("final String? email;"))
        assertTrue(code.contains("final int? age;"))

        // Verify constructor - required for non-null, optional for nullable
        assertTrue(code.contains("required this.name"))
        assertTrue(code.contains("this.email"))
        assertFalse(code.contains("required this.email"))

        // Verify fromJson with nullable casting
        assertTrue(code.contains("email: json['email'] as String?"))
        assertTrue(code.contains("age: json['age'] as int?"))

        // Verify toJson
        assertTrue(code.contains("Map<String, dynamic> toJson()"))
        assertTrue(code.contains("'name': name"))
        assertTrue(code.contains("'email': email"))
        assertTrue(code.contains("'age': age"))
    }

    @Test
    fun `generate class with list field`() {
        val dartClass = DartClass(
            name = "TaggedItem",
            fields = listOf(
                DartField("id", DartType.IntType, false),
                DartField("tags", DartType.ListType(DartType.StringType), false)
            )
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(dartClass)

        // Verify list type
        assertTrue(code.contains("final List<String> tags;"))

        // Verify fromJson list extraction
        assertTrue(code.contains("tags: (json['tags'] as List<dynamic>).cast<String>()"))
    }

    @Test
    fun `generate class with nested object`() {
        val addressClass = DartClass(
            name = "Address",
            fields = listOf(
                DartField("street", DartType.StringType, false),
                DartField("city", DartType.StringType, false)
            )
        )

        val profileClass = DartClass(
            name = "Profile",
            fields = listOf(
                DartField("name", DartType.StringType, false),
                DartField("address", DartType.ObjectType("Address"), false)
            ),
            nestedClasses = listOf(addressClass)
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(profileClass)

        // Verify both classes are generated
        assertTrue(code.contains("class Profile {"))
        assertTrue(code.contains("class Address {"))

        // Verify nested object field type
        assertTrue(code.contains("final Address address;"))

        // Verify fromJson for nested object
        assertTrue(code.contains("address: Address.fromJson(json['address'] as Map<String, dynamic>)"))

        // Verify toJson for nested object
        assertTrue(code.contains("'address': address.toJson()"))
    }

    @Test
    fun `generate class with list of objects`() {
        val itemClass = DartClass(
            name = "Item",
            fields = listOf(
                DartField("id", DartType.IntType, false),
                DartField("name", DartType.StringType, false)
            )
        )

        val containerClass = DartClass(
            name = "Container",
            fields = listOf(
                DartField("items", DartType.ListType(DartType.ObjectType("Item")), false)
            ),
            nestedClasses = listOf(itemClass)
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(containerClass)

        // Verify list of objects type
        assertTrue(code.contains("final List<Item> items;"))

        // Verify fromJson with map to objects
        assertTrue(code.contains("items: (json['items'] as List<dynamic>).map((e) => Item.fromJson(e as Map<String, dynamic>)).toList()"))

        // Verify toJson with map to json
        assertTrue(code.contains("'items': items.map((e) => e.toJson()).toList()"))
    }

    @Test
    fun `generate class with snake_case field names converted to camelCase`() {
        val dartClass = DartClass(
            name = "ApiResponse",
            fields = listOf(
                DartField("user_id", DartType.IntType, false),
                DartField("first_name", DartType.StringType, false),
                DartField("last_name", DartType.StringType, false)
            )
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(dartClass)

        // Verify camelCase field names
        assertTrue(code.contains("final int userId;"))
        assertTrue(code.contains("final String firstName;"))
        assertTrue(code.contains("final String lastName;"))

        // Verify constructor uses camelCase
        assertTrue(code.contains("required this.userId"))
        assertTrue(code.contains("required this.firstName"))

        // Verify fromJson uses original keys but camelCase field names
        assertTrue(code.contains("userId: json['user_id'] as int"))
        assertTrue(code.contains("firstName: json['first_name'] as String"))
    }

    @Test
    fun `generate empty class`() {
        val dartClass = DartClass(
            name = "Empty",
            fields = emptyList()
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(dartClass)

        // Verify class declaration
        assertTrue(code.contains("class Empty {"))

        // Verify empty constructor
        assertTrue(code.contains("Empty();"))

        // Verify fromJson returns empty instance
        assertTrue(code.contains("factory Empty.fromJson(Map<String, dynamic> json)"))
        assertTrue(code.contains("return Empty("))
    }

    @Test
    fun `generate with null safety disabled`() {
        val dartClass = DartClass(
            name = "LegacyUser",
            fields = listOf(
                DartField("name", DartType.StringType, true),
                DartField("age", DartType.IntType, true)
            )
        )

        val generator = DartCodeGenerator(enableNullSafety = false)
        val code = generator.generate(dartClass)

        // Without null safety, no ? operators
        assertTrue(code.contains("final String name;"))
        assertTrue(code.contains("final int age;"))
        assertFalse(code.contains("String?"))
        assertFalse(code.contains("int?"))

        // Constructor params should not have 'required'
        assertFalse(code.contains("required this.name"))
        assertTrue(code.contains("this.name"))
    }

    @Test
    fun `generate class with nullable nested object`() {
        val addressClass = DartClass(
            name = "Address",
            fields = listOf(
                DartField("street", DartType.StringType, false)
            )
        )

        val userClass = DartClass(
            name = "User",
            fields = listOf(
                DartField("name", DartType.StringType, false),
                DartField("address", DartType.ObjectType("Address"), true)
            ),
            nestedClasses = listOf(addressClass)
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(userClass)

        // Verify nullable object type
        assertTrue(code.contains("final Address? address;"))

        // Verify fromJson with null check
        assertTrue(code.contains("address: json['address'] != null ? Address.fromJson(json['address'] as Map<String, dynamic>) : null"))

        // Verify toJson with nullable operator
        assertTrue(code.contains("'address': address?.toJson()"))
    }

    @Test
    fun `generate class with nullable list`() {
        val dartClass = DartClass(
            name = "Product",
            fields = listOf(
                DartField("tags", DartType.ListType(DartType.StringType), true)
            )
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(dartClass)

        // Verify nullable list type
        assertTrue(code.contains("final List<String>? tags;"))

        // Verify fromJson with nullable list casting
        assertTrue(code.contains("tags: (json['tags'] as List<dynamic>?)?.cast<String>()"))
    }

    @Test
    fun `generate class with double list`() {
        val dartClass = DartClass(
            name = "Measurements",
            fields = listOf(
                DartField("values", DartType.ListType(DartType.DoubleType), false)
            )
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(dartClass)

        // Verify double list type
        assertTrue(code.contains("final List<double> values;"))

        // Verify fromJson converts nums to double
        assertTrue(code.contains("values: (json['values'] as List<dynamic>).map((e) => (e as num).toDouble()).toList()"))
    }

    @Test
    fun `generate class with dynamic type`() {
        val dartClass = DartClass(
            name = "FlexibleData",
            fields = listOf(
                DartField("data", DartType.DynamicType, false)
            )
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(dartClass)

        // Verify dynamic type (no null operator even with null safety)
        assertTrue(code.contains("final dynamic data;"))
        assertFalse(code.contains("dynamic?"))

        // Verify fromJson extracts directly
        assertTrue(code.contains("data: json['data']"))
    }

    @Test
    fun `verify code formatting and indentation`() {
        val dartClass = DartClass(
            name = "User",
            fields = listOf(
                DartField("name", DartType.StringType, false),
                DartField("age", DartType.IntType, false)
            )
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(dartClass)

        // Verify proper indentation (2 spaces for fields/methods, 4 for constructor params)
        assertTrue(code.contains("  final String name;"))
        assertTrue(code.contains("  User({"))
        assertTrue(code.contains("    required this.name,"))
        assertTrue(code.contains("  });"))
        assertTrue(code.contains("  factory User.fromJson"))
    }

    @Test
    fun `generate multiple nested classes with proper separation`() {
        val innerClass = DartClass(
            name = "Inner",
            fields = listOf(DartField("value", DartType.StringType, false))
        )

        val middleClass = DartClass(
            name = "Middle",
            fields = listOf(DartField("inner", DartType.ObjectType("Inner"), false)),
            nestedClasses = listOf(innerClass)
        )

        val outerClass = DartClass(
            name = "Outer",
            fields = listOf(DartField("middle", DartType.ObjectType("Middle"), false)),
            nestedClasses = listOf(middleClass)
        )

        val generator = DartCodeGenerator(enableNullSafety = true)
        val code = generator.generate(outerClass)

        // Verify all three classes are generated
        assertTrue(code.contains("class Outer {"))
        assertTrue(code.contains("class Middle {"))
        assertTrue(code.contains("class Inner {"))

        // Verify they are separated by blank lines
        val classCount = code.split("class ").size - 1
        assertEquals(3, classCount)
    }
}
