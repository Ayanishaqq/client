
Kotlin

dependencies {
    implementation("com.squareup.okhttp3:okhttp:${properties["okhttpVersion"]}")
    implementation("com.fasterxml.jackson.core:jackson-databind:${properties["jacksonVersion"]}")
    implementation("ch.qos.logback:logback-classic:${properties["logbackVersion"]}")
}
