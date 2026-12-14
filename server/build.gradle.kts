plugins {
    alias(libs.plugins.kotlin.jvm)
    // Spring이 프록시를 만들 수 있게 @Component 등이 붙은 클래스를 open으로 바꿔 준다.
    alias(libs.plugins.kotlin.spring)
    alias(libs.plugins.spring.boot)
    // Spring Boot BOM으로 라이브러리 버전을 맞춘다.
    alias(libs.plugins.spring.dependency.management)
}

group = "com.dwlee"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.jackson.module.kotlin)
    implementation(libs.kotlin.reflect)

    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.boot.starter.validation.test)
    testImplementation(libs.spring.boot.starter.actuator.test)
    testImplementation(libs.kotlin.test.junit5)
    testRuntimeOnly(libs.junit.platform.launcher)
}

kotlin {
    compilerOptions {
        // Spring의 @Nullable 표시를 Kotlin 타입(String?)으로 엄격하게 읽는다.
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xemit-jvm-type-annotations")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
