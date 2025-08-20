
Kotlin

tasks.jar {
    manifest {
        attributes(
            "Premain-Class" to "com.nebula.injector.agent.NebulaAgent",
            "Agent-Class" to "com.nebula.injector.agent.NebulaAgent",
            "Can-Redefine-Classes" to "true",
            "Can-Retransform-Classes" to "true"
        )
    }
}
