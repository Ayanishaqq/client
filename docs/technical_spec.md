
Markdown

# Technical Spec

- Language: Java 17+
- Build: Gradle (multi-module)
- UI: JavaFX (OpenJFX)
- HTTP: OkHttp
- JSON: Jackson
- Logging: SLF4J + Logback
- Auth: Microsoft OAuth (Device Code), Xbox Live, XSTS, Mojang/Minecraft services profile
- Token Storage: OS Keyring if available or AES‑GCM with master password
