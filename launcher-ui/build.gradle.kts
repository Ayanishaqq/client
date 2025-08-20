
Kotlin

plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
    id("org.beryx.jlink") version "3.0.1"
}

dependencies {
    implementation(project(":auth"))
    implementation(project(":version-manager"))
    implementation(project(":mod-manager"))
    implementation(project(":wardrobe"))
    implementation(project(":optimizer"))
    implementation(project(":cleaner"))

    implementation("ch.qos.logback:logback-classic:${properties["logbackVersion"]}")
}

javafx {
    version = properties["openjfxVersion"] as String
    modules = listOf("javafx.controls", "javafx.graphics", "javafx.web")
}

application {
    mainClass.set("com.nebula.launcher.ui.MainApp")
}

tasks.register<Copy>("copyDocs") {
    from(project.rootDir.resolve("docs"))
    into(layout.buildDirectory.dir("dist/docs"))
}

tasks.register("portableJar") {
    dependsOn(tasks.named("jar"))
}

jlink {
    imageName.set("NebulaLauncher")
    launcher {
        name = "NebulaLauncher"
    }
    addExtraDependencies("javafx")
}

tasks.register("packageAll") {
    group = "distribution"
    dependsOn("jlink")
    dependsOn("copyDocs")
}
