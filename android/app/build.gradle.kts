import java.util.Properties

plugins {
    id("com.android.application")
}

// Version code rule (same as Earshot and ChargeWatt): MAJOR*1,000,000 + MINOR*10,000 + PATCH*100 + n,
// n = beta number (1-98) or 99 for stable. v1.2.0-beta.1 = 1020001, v1.2.0 = 1020099.
fun versionCodeOf(tag: String): Int? {
    val m = Regex("""^v?(\d+)\.(\d+)(?:\.(\d+))?(?:-beta\.(\d+))?$""").matchEntire(tag) ?: return null
    val (major, minor, patch, beta) = m.destructured
    val n = if (beta.isEmpty()) 99 else beta.toInt()
    return major.toInt() * 1_000_000 + minor.toInt() * 10_000 + (patch.ifEmpty { "0" }).toInt() * 100 + n
}

// CI sets TWELVEROUNDS_VERSION_NAME/CODE from the tag. A local build is "latest tag + 1", so it installs
// over the last release, and the next release (always a higher code) installs over it.
val latestTag: String = providers.exec {
    commandLine("git", "describe", "--tags", "--abbrev=0", "--match", "v*")
    isIgnoreExitValue = true
}.standardOutput.asText.get().trim()
val ciName: String? = System.getenv("TWELVEROUNDS_VERSION_NAME")?.takeIf { it.isNotBlank() }
val ciCode: Int? = System.getenv("TWELVEROUNDS_VERSION_CODE")?.toIntOrNull()
// No tag yet: 0.9.99 + 1, below the first beta (v1.0.0-beta.1 = 1000001).
val localCode: Int = (versionCodeOf(latestTag) ?: 999_999) + 1

// Release signing. CI: TWELVEROUNDS_KEYSTORE_FILE + passwords. On the VM: local.properties
// twelverounds.signing=<path to keystore.properties> (kept outside the repo, in C:\dev\twelve-rounds-keys).
// With a key, debug builds are signed with it too, so tray installs and hub updates share one signature.
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val signingProps: Properties? = localProps.getProperty("twelverounds.signing")?.let { path ->
    val f = file(path)
    if (f.exists()) Properties().apply { f.inputStream().use { load(it) } } else null
}
val keystorePath: String? = System.getenv("TWELVEROUNDS_KEYSTORE_FILE") ?: signingProps?.getProperty("storeFile")

android {
    namespace = "com.serena.twelverounds"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.serena.twelverounds"
        minSdk = 26
        targetSdk = 36
        versionCode = ciCode ?: localCode
        versionName = ciName ?: ((latestTag.removePrefix("v").ifEmpty { "0.0.0" }) + "+dev")
    }

    signingConfigs {
        if (keystorePath != null) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("TWELVEROUNDS_KEYSTORE_PASSWORD") ?: signingProps?.getProperty("storePassword")
                keyAlias = System.getenv("TWELVEROUNDS_KEY_ALIAS") ?: signingProps?.getProperty("keyAlias")
                keyPassword = System.getenv("TWELVEROUNDS_KEY_PASSWORD") ?: signingProps?.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
        debug {
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

// The game itself: the PWA build in ../docs (made by ../build.sh from ../src), copied into the APK's
// assets/game/. Run build.sh after changing the game; CI runs it before every release build.
abstract class CopyGame : DefaultTask() {
    @get:InputDirectory abstract val docs: DirectoryProperty
    @get:OutputDirectory abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        val out = outputDir.get().asFile.resolve("game")
        out.deleteRecursively()
        out.mkdirs()
        // sw.js and manifest.json are for the browser install only.
        for (name in listOf("index.html", "icon-192.png", "icon-512.png")) {
            docs.get().asFile.resolve(name).copyTo(out.resolve(name))
        }
    }
}
val copyGame = tasks.register<CopyGame>("copyGame") {
    docs.set(rootProject.layout.projectDirectory.dir("../docs"))
}
androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(copyGame, CopyGame::outputDir)
    }
}
// No dependencies: uses only the Android platform APIs (WebView).
