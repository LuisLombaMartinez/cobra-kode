plugins {
    id("cobra-kode.java-conventions")
    application
}

dependencies {
    implementation(project(":runner"))
    implementation(project(":renderer-ascii"))
    implementation(libs.jackson.databind)
}

application {
    applicationName = "cobra-kode"
    mainClass = "io.github.luislombamartinez.cobrakode.app.Main"
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}
