import java.util.Properties

plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
    id("org.javamodularity.moduleplugin") version "2.0.0"
    id("org.beryx.jlink") version "4.2.0"
    id("com.palantir.git-version") version "3.2.0"
}

val project = Properties().apply {
    file("project.properties").inputStream().use { load(it) }
}

group = "io.github.gleidsonmt"

// Get the version from git tags
val versionDetails: groovy.lang.Closure<com.palantir.gradle.gitversion.VersionDetails> by extra
//val property = extra[name] as Type' instead. See the Gradle 9.6 upgrading guide.
//val versionDetails: groovy.lang.Closure<com.palantir.gradle.gitversion.VersionDetails> type versionDetails
val details = versionDetails()
version = onlyNumberAndDots(details.lastTag)

fun onlyNumberAndDots(value: String): String {
    return value.replace(Regex("[^0-9.]"), "")
}

repositories {
    mavenCentral()
    maven {
        url = uri("https://sandec.jfrog.io/artifactory/repo")
    }
    maven { url = uri("'https://jitpack.io") }
}

dependencies {
    // --------------------- Comile/Runtime only ------------------------

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    compileOnly("org.jetbrains:annotations:26.1.0")
    testCompileOnly("org.jetbrains:annotations:26.1.0")
    testRuntimeOnly("org.jetbrains:annotations:26.1.0")

    // CSSFX disponível apenas para o ambiente de testes/desenvolvimento
    testCompileOnly("org.testfx:testfx-core:4.0.18")
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.5.1")
    testImplementation("org.testfx:testfx-junit5:4.0.18")
    testImplementation("org.assertj:assertj-core:3.13.2")
    testCompileOnly("org.hamcrest:hamcrest:2.1")

    testImplementation("fr.brouillard.oss:cssfx:11.5.1")

    // Dependência principal do MapStruct
    implementation("org.mapstruct:mapstruct:1.6.3")

    // Processador de anotações (gera o código das interfaces)
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")

    // ----------------------- Projects ------------------------------

//    implementation(project(":glad"))
    implementation("io.github.gleidsonmt:glad")

    // -------------------- UI component libraries -----------------------

    implementation("com.dlsc.gemsfx:gemsfx:2.16.0")

    // --------------------- Additional libraries  ------------------------

    implementation("org.yaml:snakeyaml:2.5")
    implementation("io.github.classgraph:classgraph:4.8.165")
    implementation("com.dustinredmond.fxtrayicon:FXTrayIcon:4.2.3")
    implementation("org.xerial:sqlite-jdbc:3.45.3.0") // Use the latest version
    implementation("org.slf4j:slf4j-simple:2.0.13")

    // ------------------ Local libraries --------
    implementation(fileTree(mapOf("dir" to "lib", "include" to listOf("*.jar"))))

    // ------------------------------- Tests ---------------------------

    // Use JUnit Jupiter for testing.
    testImplementation(libs.junit.jupiter)
    implementation(libs.guava)

    implementation("org.openjfx:jdk-jsobject:27:win") // fix an error for web
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    // The line resolves the problem with the Java Language Server in VS Code, but it is unnecessary for Gradle run.
    // Without this line, Gradle run works, but the Java Language Server in VS Code reports “module not found” for module jars that are on the Gradle module path.
    // modularity.inferModulePath = true
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

application {
//    mainClass = "io.github.gleidsonmt.todo.AppLoginTest"
    mainClass = "io.github.gleidsonmt.todo.Launcher"
    mainModule = "io.github.gleidsonmt.todo"
    applicationDefaultJvmArgs = listOf(
        "--enable-native-access=javafx.graphics,javafx.web",
        "--enable-native-access=org.xerial.sqlitejdbc"
    )

}

javafx {
    version = "27.0.1"
    modules("javafx.controls", "javafx.web", "javafx.fxml", "javafx.graphics", "javafx.swing")
}

jlink {
    // Loading a custom file in build.gradle
//    jarExclude("netty", "**/license/")
    options = listOf("--strip-debug", "--compress", "2", "--no-header-files", "--no-man-pages")
    launcher {
        name = "JavaFxToDo"
    }
    jpackage {
        imageOptions = listOf("--icon", project["ICON"] as String)
        installerType = "exe"
        appVersion = version as String?
        installerOptions = listOf(
            "--description", project["DESCRIPTION"] as String,
            "--copyright", project["COPYRIGHT"] as String,
            "--vendor", project["VENDOR"] as String,
            "--icon", project["ICON"] as String,
            "--win-dir-chooser",
            "--win-shortcut"
        )
    }
    addExtraDependencies("javafx")
}

val requestedTasks = gradle.startParameter.taskNames

val runMode = when {
    requestedTasks.any { it == "dev" || it.endsWith(":dev") } -> "dev"
    requestedTasks.any { it == "log" || it.endsWith(":log") } -> "log"
    requestedTasks.any { it == "background" || it.endsWith(":background") } -> "background"
    else -> "run"
}

tasks.named<JavaExec>("run") {
    args(runMode)
}

tasks.register("log") {
    group = "application"
    dependsOn("run")
}

tasks.register("dev") {
    group = "application"
    description = "Runs the application in development mode."
    dependsOn("run")
}

tasks.register("background") {
    group = "application"
    description = "Runs the application in development mode."
    dependsOn("run")
}

tasks.named<Test>("test") {
    // Use JUnit Platform for unit tests.
    useJUnitPlatform()
}

