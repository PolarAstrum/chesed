import io.izzel.taboolib.gradle.*
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    java
    id("io.izzel.taboolib") version "2.0.40"
    id("org.jetbrains.kotlin.jvm") version "1.8.22"
}

taboolib {
    description {
        contributors {
            name("Mical")
        }
        dependencies {
            name("Vault").optional(true)
            name("PlayerPoints").optional(true)
            name("CoinsEngine").optional(true)

            name("EcoEnchants").optional(true)
            name("NereusOpus").optional(true)
            name("Aiyatsbus").optional(true)

            name("UltraBind").optional(true)
            name("MMOItems").optional(true)
        }
//        (bukkitNodes as MutableMap<Any, Any>) +=
//            "update-info" to "支持多语言, 重构配置格局"
    }
    env {
        // 安装模块
        install(MinecraftChat, I18n, Bukkit, BukkitHook, BukkitUI, BukkitNMS, BukkitNMSUtil, BukkitNMSItemTag, Kether, Metrics)
        forceDownloadInDev = false
        disableOnSkippedVersion = false
    }
    version { taboolib = "6.3.0-8f586e4" }
    relocate("redempt", "cc.polarastrum.chesed.library")
}

repositories {
    mavenCentral()
    maven("https://jitpack.io")
    maven("https://repo.auxilor.io/repository/maven-public/") // EcoEnchants
    maven("https://repo.rosewooddev.io/repository/public/") // PlayerPoints
    maven("https://nexus.phoenixdevt.fr/repository/maven-public/") // MMOItems
    maven("https://mvn.lumine.io/repository/maven-public/") // MythicLib
    maven("https://repo.nightexpressdev.com/releases") // CoinsEngine 新版
}

dependencies {
    compileOnly("ink.ptms.core:v11605:11605")
    compileOnly("ink.ptms.core:v12004:12004:mapped")
    compileOnly("ink.ptms.core:v12105:12105:mapped")
    compileOnly("it.unimi.dsi:fastutil:8.5.15")
    compileOnly("public:NereusOpus:minimize")
    compileOnly("public:UltraBind:1.0.0")
    compileOnly("public:nightcore:2.7.3")
    compileOnly("public:CoinsEngine:1")
    compileOnly("public:MoeBind:2.2.14:min")
    compileOnly("su.nightexpress.nightcore:main:2.16.1")
    compileOnly("su.nightexpress.excellenteconomy:ExcellentEconomy:2.8.0") // 新版
    compileOnly("cc.polarastrum:aiyatsbus:1.2.0-rc-1")
    compileOnly("com.willfp:eco:6.73.3")
    compileOnly("com.willfp:EcoEnchants:12.17.0")
    compileOnly("org.black_ixx:playerpoints:3.2.7")
    compileOnly("net.Indyuce:MMOItems-API:6.9.5-SNAPSHOT")
    compileOnly("io.lumine:MythicLib:1.1.6")
    taboo("com.github.Redempt:Crunch:1.0.7")
    compileOnly(kotlin("stdlib"))
    compileOnly(fileTree("libs"))
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<KotlinCompile> {
    kotlinOptions {
        jvmTarget = "1.8"
        freeCompilerArgs = listOf("-Xjvm-default=all")
    }
}

configure<JavaPluginConvention> {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}
