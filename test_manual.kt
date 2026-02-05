import com.dartify.plugin.generator.DartCodeGenerator
import com.dartify.plugin.model.DartClass
import com.dartify.plugin.model.DartField
import com.dartify.plugin.model.DartType

fun main() {
    // Test 1: Simple class with null-safety enabled
    println("=== Test 1: Null-safety enabled ===")
    val userClass = DartClass(
        name = "User",
        fields = listOf(
            DartField("name", DartType.StringType, false),
            DartField("email", DartType.StringType, true),
            DartField("age", DartType.IntType, false)
        )
    )
    val generatorWithNullSafety = DartCodeGenerator(enableNullSafety = true)
    println(generatorWithNullSafety.generate(userClass))

    println("\n\n=== Test 2: Null-safety disabled ===")
    val generatorWithoutNullSafety = DartCodeGenerator(enableNullSafety = false)
    println(generatorWithoutNullSafety.generate(userClass))

    println("\n\n=== Test 3: Nested objects ===")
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
            DartField("address", DartType.ObjectType("Address"), true)
        ),
        nestedClasses = listOf(addressClass)
    )
    println(generatorWithNullSafety.generate(profileClass))
}
