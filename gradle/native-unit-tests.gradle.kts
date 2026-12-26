import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test

// Runs the shared unit tests against this Forge or NeoForge target's own Minecraft and wWaypoints classes.
val nativeSourceSets = extensions.getByType<JavaPluginExtension>().sourceSets
val nativeMain = nativeSourceSets.named("main").get()

dependencies {
    add("testImplementation", platform("org.junit:junit-bom:5.11.4"))
    add("testImplementation", "org.junit.jupiter:junit-jupiter")
    add("testRuntimeOnly", "org.junit.platform:junit-platform-launcher")
    add("testImplementation", "org.ow2.asm:asm-tree:9.9.1")
}

// wWaypoints is compile-only for the mod, but the tests load its classes.
nativeSourceSets.named("test") {
    compileClasspath += nativeMain.compileClasspath
    runtimeClasspath += nativeMain.compileClasspath
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    workingDir = rootProject.projectDir
}
