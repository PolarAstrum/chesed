@file:Suppress("UNCHECKED_CAST")

import io.izzel.taboolib.gradle.*
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    java
    id("io.izzel.taboolib") version "2.0.22"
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

            name("EcoEnchants").optional(true)
            name("NereusOpus").optional(true)
            name("Aiyatsbus").optional(true)

            name("UltraBind").optional(true)
            name("CoinsEngine").optional(true)
        }
        (bukkitNodes as MutableMap<Any, Any>) +=
            "update-info" to "允许卸魔成功或失败时触发 Kether 脚本(播放音效等)"
    }
    env {
        // 安装模块
        install(MinecraftChat, I18n, Bukkit, BukkitHook, BukkitUI, BukkitNMS, BukkitNMSUtil, Kether, Metrics)
        forceDownloadInDev = false
    }
    version { taboolib = "6.2.2" }
    relocate("redempt", "com.mcstarrysky.chesed.library")
}

repositories {
    mavenCentral()
    maven("https://jitpack.io")
    maven("https://repo.auxilor.io/repository/maven-public/")
    maven("https://repo.rosewooddev.io/repository/public/")
}

dependencies {
    compileOnly("ink.ptms.core:v11605:11605")
    compileOnly("ink.ptms.core:v12004:12004:mapped")
    compileOnly("ink.ptms.core:v12101:12101:mapped")
    compileOnly("public:NereusOpus:minimize")
    compileOnly("public:UltraBind:1.0.0")
    compileOnly("public:nightcore:2.7.3")
    compileOnly("public:CoinsEngine:1")
    compileOnly("com.mcstarrysky:aiyatsbus:1.0.0-pre8")
    compileOnly("com.willfp:eco:6.73.3")
    compileOnly("com.willfp:EcoEnchants:12.17.0")
    compileOnly("org.black_ixx:playerpoints:3.2.7")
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
