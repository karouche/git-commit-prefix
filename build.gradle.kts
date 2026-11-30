plugins {
    id("java")
    id("org.jetbrains.intellij") version "1.17.3"
}

group = "com.cowork.intellij.plugins"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

// Configure Gradle IntelliJ Plugin
// Read more: https://plugins.jetbrains.com/docs/intellij/tools-gradle-intellij-plugin.html
intellij {
    version.set("2024.1.7") // Updated to your current IntelliJ version
    type.set("IC") // Target IDE Platform

    // The bundled Git plugin in IntelliJ is included by default
    // Instead of specifying it as a plugin dependency, we need to include it in the module dependencies
    plugins.set(listOf("Git4Idea")) // Remove git4idea from here
}

dependencies {
    // This ensures the Git plugin classes are available during compilation
    compileOnly(files("${System.getProperty("idea.home")}/plugins/git4idea/lib/git4idea.jar"))
}

tasks {
    // Add runIde configuration
    runIde {
            // Add JVM arguments
            jvmArgs("-Djb.vmOptionsFile=")
            // Increase available memory if needed
            maxHeapSize = "2g"
    }

    // Set the JVM compatibility versions
    withType<JavaCompile> {
        sourceCompatibility = "17"
        targetCompatibility = "17"
    }
    
    patchPluginXml {
        sinceBuild.set("241") // Updated to match 2024.1.x
        untilBuild.set("241.*") // Limiting to 2024.1.x versions
    }

    signPlugin {
        certificateChain.set(System.getenv("CERTIFICATE_CHAIN"))
        privateKey.set(System.getenv("PRIVATE_KEY"))
        password.set(System.getenv("PRIVATE_KEY_PASSWORD"))
    }

    publishPlugin {
        token.set(System.getenv("PUBLISH_TOKEN"))
    }
}
