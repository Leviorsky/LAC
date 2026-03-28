plugins {
    id("java")
}

group = "de.secretcraft"
version = "2.0"

repositories {
    mavenCentral()
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
}

dependencies {
    compileOnly("org.spigotmc:spigot-api:26.1-R0.1-SNAPSHOT")
    implementation("org.yaml:snakeyaml:2.2")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
    withSourcesJar()
}

tasks.withType(JavaCompile::class.java) {
    options.encoding = "UTF-8"
}

tasks.jar {
    archiveBaseName.set("LAC")
    archiveVersion.set(project.version.toString())
}

tasks.register<Jar>("fatJar") {
    archiveBaseName.set("LAC")
    archiveVersion.set(project.version.toString())
    archiveClassifier.set("all")
    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath.get()
            .filter { it.name.endsWith("jar") }
            .map { zipTree(it) }
    })
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
