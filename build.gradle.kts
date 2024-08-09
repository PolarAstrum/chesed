import io.izzel.taboolib.gradle.BUKKIT_ALL
import io.izzel.taboolib.gradle.NMS
import io.izzel.taboolib.gradle.UI
import io.izzel.taboolib.gradle.UNIVERSAL
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    java
    id("io.izzel.taboolib") version "2.0.11"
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
        }
    }
    env {
        // 安装模块
        install(UNIVERSAL, BUKKIT_ALL, UI, NMS)
    }
    version { taboolib = "6.1.2-beta10" }
}

repositories {
    mavenCentral()
    maven("https://repo.auxilor.io/repository/maven-public/")
    maven("https://repo.rosewooddev.io/repository/public/")
}

dependencies {
    compileOnly("ink.ptms.core:v11605:11605")
    compileOnly("ink.ptms.core:v12004:12004:mapped")
    compileOnly(kotlin("stdlib"))
    compileOnly(fileTree("libs"))
    compileOnly("public:NereusOpus:minimize")
    compileOnly("com.mcstarrysky:aiyatsbus:0.7.0:api")
    compileOnly("com.willfp:eco:6.73.3")
    compileOnly("com.willfp:EcoEnchants:12.17.0")
    compileOnly("org.black_ixx:playerpoints:3.2.7")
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
