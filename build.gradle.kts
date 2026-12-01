plugins {
    `java-library`
    `maven-publish`
}

group = "net.easecation"
description = "ECCommons"
version = "1.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
    withSourcesJar()
}

// 独立构建不含 Nukkit 插件入口：ECCommons.java 只在主服构建（easecation-build.gradle.kts）里编译。
// 其他平台在启动时调用 ECCommonsRuntime.install 装入自己的日志与异步调度实现。
sourceSets {
    main {
        java {
            exclude("net/easecation/eccommons/ECCommons.java")
        }
        resources {
            exclude("plugin.yml")
        }
    }
}

dependencies {
    api(libs.fastutil)
    annotationProcessor(libs.lombok)
    compileOnly(libs.lombok)
    compileOnly(libs.javax.annotations)
    testImplementation(libs.jupiter.engine)
    testRuntimeOnly(libs.junit.launcher)
}

publishing {
    publications.create<MavenPublication>("maven") {
        from(components["java"])
    }
    repositories {
        // EaseCation private repository (Aliyun Yunxiao Packages), see GeyserWorkspace docs/maven-coordinates.md.
        // Credentials: yunxiaoMavenUsername / yunxiaoMavenPassword in ~/.gradle/gradle.properties.
        maven {
            name = "yunxiaoMaven"
            url = uri("https://easecation-cn-hangzhou.devops.aliyuncs.com/packages/api/protocol/maven/14075-release-h64s7e")
            credentials(PasswordCredentials::class)
        }
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}
