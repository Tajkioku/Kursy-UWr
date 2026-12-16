import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    java
}

repositories {
    mavenCentral()
}

// Mockito needs to be attached to the JVM as an "agent" to be able to create mocks on modern Java (21+).
// This configuration holds just the mockito-core jar so that we can pass it to the test JVM below.
val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
    // JUnit - same as last week. The BOM keeps all JUnit module versions in sync.
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // NEW this week: Mockito - a library that creates test doubles (stubs, mocks, spies) for us.
    testImplementation("org.mockito:mockito-core:5.25.0")
    // Integration with JUnit: @ExtendWith(MockitoExtension.class), @Mock, @Captor ...
    testImplementation("org.mockito:mockito-junit-jupiter:5.25.0")
    mockitoAgent("org.mockito:mockito-core:5.25.0") { isTransitive = false }
}

// Compile for Java 17 so that any installed JDK 17 or newer works.
tasks.withType<JavaCompile>().configureEach {
    options.release = 17
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
    // Attach Mockito as a Java agent (avoids warnings / errors on Java 21+).
    val agent: FileCollection = files(mockitoAgent)
    jvmArgumentProviders.add(CommandLineArgumentProvider { listOf("-javaagent:${agent.singleFile.absolutePath}") })
    // Silences a harmless JVM warning ("Sharing is only supported for boot loader classes") caused by the agent.
    jvmArgs("-Xshare:off")
    // Print every test result to the console, with full failure details.
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = TestExceptionFormat.FULL
        showStandardStreams = true
    }
    // Always re-run tests when asked (otherwise Gradle skips them if nothing changed).
    outputs.upToDateWhen { false }
}
