plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.1.20"
    id("org.jetbrains.intellij.platform") version "2.11.0"
}

group = "com.dartify.plugin"
version = "1.0.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

// Target Android Studio instead of IntelliJ IDEA
// Using Android Studio Ladybug | 2024.2.1 as stable version
dependencies {
    // JSON parsing library
    implementation("com.google.code.gson:gson:2.10.1")

    // Test dependencies
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")

    intellijPlatform {
        androidStudio("2024.2.1.11")

        // Plugin dependencies
        bundledPlugin("org.jetbrains.kotlin")
        bundledPlugin("org.jetbrains.android")

        // Test framework
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
    }
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            // Android Studio Ladybug 2024.2 build number
            sinceBuild = "242"
            // Compatible with current and future minor versions
            untilBuild = "251.*"
        }

        changeNotes = """
            <h3>1.0.0</h3>
            <ul>
              <li>Initial release of Dartify plugin</li>
              <li>JSON to Dart model conversion with null-safety support</li>
              <li>Automatic generation of fromJson and toJson methods</li>
              <li>Support for nested objects and lists</li>
              <li>Copy to clipboard or save to file functionality</li>
            </ul>
        """.trimIndent()
    }

    // Plugin signing configuration
    // Required for publishing to JetBrains Marketplace
    signing {
        // Certificate chain and private key from environment or gradle.properties
        certificateChain.set(providers.environmentVariable("CERTIFICATE_CHAIN")
            .orElse(providers.gradleProperty("certificateChain")))
        privateKey.set(providers.environmentVariable("PRIVATE_KEY")
            .orElse(providers.gradleProperty("privateKey")))
        password.set(providers.environmentVariable("PRIVATE_KEY_PASSWORD")
            .orElse(providers.gradleProperty("privateKeyPassword")))
    }

    // Publishing to JetBrains Marketplace
    publishing {
        // Marketplace token from environment or gradle.properties
        token.set(providers.environmentVariable("PUBLISH_TOKEN")
            .orElse(providers.gradleProperty("publishToken")))

        // Optional: Specify channels for publishing (default, beta, alpha, eap)
        // Default channel for stable releases
        channels.set(listOf("default"))
    }

    // Plugin verification - test compatibility with target IDE versions
    pluginVerification {
        ides {
            // Verify against the same Android Studio version we're targeting
            create(org.jetbrains.intellij.platform.gradle.IntelliJPlatformType.AndroidStudio, "2024.2.1.11")
        }

        // Fail build on verification errors
        failureLevel.set(
            org.jetbrains.intellij.platform.gradle.tasks.VerifyPluginTask.FailureLevel.ALL
        )
    }

    // Enable code instrumentation for proper plugin functionality
    instrumentCode = true
}

tasks {
    // Set the JVM compatibility versions
    withType<JavaCompile> {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }

    // Configure test task to use JUnit Platform
    test {
        useJUnitPlatform()
    }

    // Build plugin task - creates the distribution ZIP
    buildPlugin {
        // Exclude development files from distribution
        exclude {
            it.name.contains("test") ||
            it.name.endsWith(".md") ||
            it.name == ".gitignore"
        }
    }

    // Sign plugin task - signs the plugin ZIP
    signPlugin {
        dependsOn(buildPlugin)
    }

    // Publish plugin task - publishes to JetBrains Marketplace
    publishPlugin {
        dependsOn(signPlugin)
    }

    // Wrapper task for reproducible builds
    wrapper {
        gradleVersion = "8.10.2"
        distributionType = Wrapper.DistributionType.ALL
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}
