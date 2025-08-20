
Kotlin

dependencies {
    implementation("com.squareup.okhttp3:okhttp:${properties["okhttpVersion"]}")
    implementation("com.fasterxml.jackson.core:jackson-databind:${properties["jacksonVersion"]}")
    implementation("com.fasterxml.jackson.core:jackson-annotations:${properties["jacksonVersion"]}")
    implementation("com.fasterxml.jackson.core:jackson-core:${properties["jacksonVersion"]}")
    implementation("ch.qos.logback:logback-classic:${properties["logbackVersion"]}") // simple default logging
}
