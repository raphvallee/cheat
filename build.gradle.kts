import dev.cheat.gradle.MicrosoftAuth
import java.util.*

plugins {
    // Minecraft 26.x ships unobfuscated: this Loom plugin id sets up the game without mappings or remapping.
    id("net.fabricmc.fabric-loom")
}

val clientName = providers.gradleProperty("client_name").get()
val clientVersion = providers.gradleProperty("client_version").get()
val mcVersion = providers.gradleProperty("minecraft_version").get()
val loaderVersion = providers.gradleProperty("loader_version").get()
val modId = clientName.lowercase(Locale.ROOT)

group = "dev.cheat"
version = clientVersion

base {
    archivesName = clientName
}

val launcherDir: File =
    providers.gradleProperty("minecraft_dir").orNull?.takeIf { it.isNotBlank() }?.let(::File) ?: run {
        val home = System.getProperty("user.home")
        val os = System.getProperty("os.name").lowercase(Locale.ROOT)
        when {
            os.contains("win") -> File(System.getenv("APPDATA") ?: "$home/AppData/Roaming", ".minecraft")
            os.contains("mac") -> File(home, "Library/Application Support/minecraft")
            else -> File(home, ".minecraft")
        }
    }

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    implementation("net.fabricmc:fabric-loader:$loaderVersion")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 25
    options.compilerArgs.addAll(listOf("-Xlint:deprecation", "-Xlint:unchecked"))
}

tasks.processResources {
    val props = mapOf(
        "id" to modId, "name" to clientName, "version" to clientVersion,
        "minecraft" to mcVersion, "loader" to loaderVersion,
    )
    inputs.properties(props)
    filesMatching(listOf("client.properties", "fabric.mod.json")) { expand(props) }
}

val devUsername = providers.gradleProperty("dev_username").getOrElse("Dev")
// ./gradlew runClient -PquickWorld="New World" joins that singleplayer world (in run/saves) directly,
// creating it (creative, cheats on) if it does not exist yet. See QuickPlayMixin.
val quickWorld = providers.gradleProperty("quickWorld").orNull?.takeIf { it.isNotBlank() }
// ./gradlew runClientOnline -PquickServer=play.example.com:25565 joins that server directly.
val quickServer = providers.gradleProperty("quickServer").orNull?.takeIf { it.isNotBlank() }

loom {
    runs {
        named("client") {
            configName = "Minecraft Client (offline)"
            vmArgs("-Xmx4G", "-Dclient.dev=true")
            val uuid = UUID.nameUUIDFromBytes("OfflinePlayer:$devUsername".toByteArray()).toString().replace("-", "")
            programArgs("--username", devUsername, "--uuid", uuid)
            if (quickWorld != null) programArgs("--quickPlaySingleplayer", quickWorld)
        }
        create("clientOnline") {
            client()
            configName = "Minecraft Client (Microsoft account)"
            vmArgs("-Xmx4G", "-Dclient.dev=true")
            if (quickServer != null) programArgs("--quickPlayMultiplayer", quickServer)
            // The login happens when the task runs (see below), so no account data ends up in IDE run configs.
            ideConfigGenerated(false)
        }
        // A client-only mod: no dedicated server run.
        remove(getByName("server"))
    }
}

tasks.named<JavaExec>("runClientOnline") {
    description = "Starts the client logged in with a Microsoft account, so it can join online-mode servers."
    // Holds the Microsoft refresh token. Delete it to log out or switch accounts.
    val sessionFile = gradle.gradleUserHomeDir.toPath().resolve("caches/client-template/auth/microsoft.json")
    doFirst {
        val session = MicrosoftAuth.login(sessionFile) { logger.lifecycle(it) }
        args(
            "--username", session.username(),
            "--uuid", session.uuid(),
            "--accessToken", session.accessToken(),
        )
    }
}

tasks.register<Copy>("installMod") {
    group = "client"
    description = "Copies the mod jar into <minecraft_dir>/mods. Needs Fabric Loader for $mcVersion installed there."
    from(tasks.jar)
    into(File(launcherDir, "mods"))
}
