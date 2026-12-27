plugins {
    id("cobra-kode.java-conventions")
}

dependencies {
    api(project(":engine"))
    testImplementation(libs.archunit)
}
