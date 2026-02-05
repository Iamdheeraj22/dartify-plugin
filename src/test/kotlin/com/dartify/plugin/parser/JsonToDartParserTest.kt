package com.dartify.plugin.parser

import com.dartify.plugin.model.DartType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

/**
 * Tests for JsonToDartParser.
 * Validates JSON parsing, type inference, and error handling.
 */
class JsonToDartParserTest {

    private val parser = JsonToDartParser()

    @Test
    fun `parse simple JSON with primitives`() {
        val json = """
            {
                "name": "John Doe",
                "age": 30,
                "height": 5.9,
                "isActive": true
            }
        """.trimIndent()

        val result = parser.parse(json, "User", treatAllAsNullable = false)

        assertTrue(result.isSuccess(), "Parsing should succeed")
        val dartClass = result.getOrNull()!!

        assertEquals("User", dartClass.name)
        assertEquals(4, dartClass.fields.size)

        // Verify field types
        val nameField = dartClass.fields.find { it.name == "name" }!!
        assertEquals(DartType.StringType, nameField.type)
        assertFalse(nameField.isNullable)

        val ageField = dartClass.fields.find { it.name == "age" }!!
        assertEquals(DartType.IntType, ageField.type)
        assertFalse(ageField.isNullable)

        val heightField = dartClass.fields.find { it.name == "height" }!!
        assertEquals(DartType.DoubleType, heightField.type)
        assertFalse(heightField.isNullable)

        val isActiveField = dartClass.fields.find { it.name == "isActive" }!!
        assertEquals(DartType.BoolType, isActiveField.type)
        assertFalse(isActiveField.isNullable)
    }

    @Test
    fun `parse JSON with list`() {
        val json = """
            {
                "tags": ["kotlin", "dart", "flutter"]
            }
        """.trimIndent()

        val result = parser.parse(json, "TaggedItem", treatAllAsNullable = false)

        assertTrue(result.isSuccess())
        val dartClass = result.getOrNull()!!

        val tagsField = dartClass.fields.find { it.name == "tags" }
        assertNotNull(tagsField)
        assertTrue(tagsField!!.type is DartType.ListType)
        val listType = tagsField.type as DartType.ListType
        assertEquals(DartType.StringType, listType.elementType)
    }

    @Test
    fun `parse JSON with nested object`() {
        val json = """
            {
                "user": "Alice",
                "address": {
                    "street": "123 Main St",
                    "city": "Springfield",
                    "zipCode": 12345
                }
            }
        """.trimIndent()

        val result = parser.parse(json, "Profile", treatAllAsNullable = false)

        assertTrue(result.isSuccess())
        val dartClass = result.getOrNull()!!

        assertEquals("Profile", dartClass.name)
        assertEquals(2, dartClass.fields.size)

        // Check nested class
        assertEquals(1, dartClass.nestedClasses.size)
        val addressClass = dartClass.nestedClasses.first()
        assertEquals("Address", addressClass.name)
        assertEquals(3, addressClass.fields.size)

        // Verify address field type references the nested class
        val addressField = dartClass.fields.find { it.name == "address" }
        assertNotNull(addressField)
        assertTrue(addressField!!.type is DartType.ObjectType)
        val objectType = addressField.type as DartType.ObjectType
        assertEquals("Address", objectType.className)
    }

    @Test
    fun `parse JSON with list of objects`() {
        val json = """
            {
                "items": [
                    {"id": 1, "name": "Item 1"}
                ]
            }
        """.trimIndent()

        val result = parser.parse(json, "Container", treatAllAsNullable = false)

        assertTrue(result.isSuccess())
        val dartClass = result.getOrNull()!!

        val itemsField = dartClass.fields.find { it.name == "items" }
        assertNotNull(itemsField)
        assertTrue(itemsField!!.type is DartType.ListType)
        val listType = itemsField.type as DartType.ListType
        assertTrue(listType.elementType is DartType.ObjectType)

        // Nested class should be generated
        assertEquals(1, dartClass.nestedClasses.size)
    }

    @Test
    fun `parse empty JSON object`() {
        val json = "{}"

        val result = parser.parse(json, "Empty", treatAllAsNullable = false)

        assertTrue(result.isSuccess())
        val dartClass = result.getOrNull()!!

        assertEquals("Empty", dartClass.name)
        assertEquals(0, dartClass.fields.size)
    }

    @Test
    fun `handle invalid JSON syntax`() {
        val json = """
            {
                "name": "John"
                "age": 30
            }
        """.trimIndent()

        val result = parser.parse(json, "User", treatAllAsNullable = false)

        assertTrue(result.isFailure(), "Should fail on invalid JSON")
        assertTrue(result is ParseResult.Failure)
        assertTrue((result as ParseResult.Failure).message.contains("Invalid JSON syntax"))
    }

    @Test
    fun `handle empty input`() {
        val result = parser.parse("", "User", treatAllAsNullable = false)

        assertTrue(result.isFailure())
        assertTrue(result is ParseResult.Failure)
        assertEquals("JSON input is empty", (result as ParseResult.Failure).message)
    }

    @Test
    fun `handle empty class name`() {
        val json = """{"name": "Test"}"""
        val result = parser.parse(json, "", treatAllAsNullable = false)

        assertTrue(result.isFailure())
        assertTrue(result is ParseResult.Failure)
        assertEquals("Class name is empty", (result as ParseResult.Failure).message)
    }

    @Test
    fun `handle JSON array as root`() {
        val json = """[{"id": 1}, {"id": 2}]"""

        val result = parser.parse(json, "User", treatAllAsNullable = false)

        assertTrue(result.isFailure())
        assertTrue(result is ParseResult.Failure)
        assertTrue((result as ParseResult.Failure).message.contains("Root JSON element must be an object"))
    }

    @Test
    fun `handle null values`() {
        val json = """
            {
                "name": "John",
                "email": null
            }
        """.trimIndent()

        val result = parser.parse(json, "User", treatAllAsNullable = false)

        assertTrue(result.isSuccess())
        val dartClass = result.getOrNull()!!

        val emailField = dartClass.fields.find { it.name == "email" }!!
        assertTrue(emailField.isNullable)

        val nameField = dartClass.fields.find { it.name == "name" }!!
        assertFalse(nameField.isNullable)
    }

    @Test
    fun `parse empty array defaults to dynamic type`() {
        val json = """
            {
                "items": []
            }
        """.trimIndent()

        val result = parser.parse(json, "Container", treatAllAsNullable = false)

        assertTrue(result.isSuccess())
        val dartClass = result.getOrNull()!!

        val itemsField = dartClass.fields.find { it.name == "items" }
        assertNotNull(itemsField)
        assertTrue(itemsField!!.type is DartType.ListType)
        val listType = itemsField.type as DartType.ListType
        assertEquals(DartType.DynamicType, listType.elementType)
    }

    @Test
    fun `test ParseResult map operation`() {
        val json = """{"name": "Test"}"""
        val result = parser.parse(json, "User", treatAllAsNullable = false)

        val mapped = result.map { dartClass ->
            dartClass.name.uppercase()
        }

        assertTrue(mapped.isSuccess())
        assertEquals("USER", mapped.getOrNull())
    }

    @Test
    fun `parse with treatAllAsNullable true marks all fields as nullable`() {
        val json = """
            {
                "name": "John Doe",
                "age": 30,
                "email": "john@example.com"
            }
        """.trimIndent()

        val result = parser.parse(json, "User", treatAllAsNullable = true)

        assertTrue(result.isSuccess())
        val dartClass = result.getOrNull()!!

        // All fields should be marked as nullable
        dartClass.fields.forEach { field ->
            assertTrue(field.isNullable, "Field ${field.name} should be nullable")
        }
    }

    @Test
    fun `parse with treatAllAsNullable false marks only null fields as nullable`() {
        val json = """
            {
                "name": "John Doe",
                "age": 30,
                "email": null
            }
        """.trimIndent()

        val result = parser.parse(json, "User", treatAllAsNullable = false)

        assertTrue(result.isSuccess())
        val dartClass = result.getOrNull()!!

        val nameField = dartClass.fields.find { it.name == "name" }!!
        assertFalse(nameField.isNullable, "name should not be nullable")

        val ageField = dartClass.fields.find { it.name == "age" }!!
        assertFalse(ageField.isNullable, "age should not be nullable")

        val emailField = dartClass.fields.find { it.name == "email" }!!
        assertTrue(emailField.isNullable, "email should be nullable (it's null in JSON)")
    }

    @Test
    fun `test ParseResult flatMap operation`() {
        val json = """{"name": "Test"}"""
        val result = parser.parse(json, "User", treatAllAsNullable = false)

        val flatMapped = result.flatMap { dartClass ->
            if (dartClass.fields.isNotEmpty()) {
                ParseResult.Success(dartClass.fields.size)
            } else {
                ParseResult.Failure("No fields")
            }
        }

        assertTrue(flatMapped.isSuccess())
        assertEquals(1, flatMapped.getOrNull())
    }
}
