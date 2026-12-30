plugins {
    alias(libs.plugins.kotlin.jvm)
    // Spring이 프록시를 만들 수 있게 @Component 등이 붙은 클래스를 open으로 바꿔 준다.
    alias(libs.plugins.kotlin.spring)
    // JPA는 빈 생성자로 엔티티를 만든다. @Entity 등이 붙은 클래스에 그 생성자를 더해 준다.
    alias(libs.plugins.kotlin.jpa)
    // 엔티티도 open으로 바꾼다(아래 allOpen). 그래야 Hibernate가 지연 로딩용 프록시를 만들 수 있다.
    alias(libs.plugins.kotlin.allopen)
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
    // 구글 ID 토큰 확인과 우리 토큰(JWT) 발급·검사(ADR 0018).
    implementation(libs.spring.boot.starter.security.oauth2.resource.server)
    // 서버 DB(ADR 0020). 테이블은 Flyway의 SQL로만 바꾸고, JPA는 읽고 쓰기만 한다.
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.flyway)
    runtimeOnly(libs.flyway.database.postgresql)
    runtimeOnly(libs.postgresql)
    implementation(libs.jackson.module.kotlin)
    implementation(libs.kotlin.reflect)
    implementation(libs.anthropic.java)

    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.boot.starter.validation.test)
    testImplementation(libs.spring.boot.starter.actuator.test)
    testImplementation(libs.spring.boot.starter.security.oauth2.resource.server.test)
    testImplementation(libs.spring.boot.starter.data.jpa.test)
    // DB 테스트는 Docker로 실제 PostgreSQL을 잠깐 띄워서 한다.
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.kotlin.test.junit5)
    testRuntimeOnly(libs.junit.platform.launcher)
}

allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.Embeddable")
    annotation("jakarta.persistence.MappedSuperclass")
}

kotlin {
    compilerOptions {
        // Spring의 @Nullable 표시를 Kotlin 타입(String?)으로 엄격하게 읽는다.
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xemit-jvm-type-annotations")
    }
}

/** `이름=값` 줄만 읽는다. 빈 줄, # 주석, 값이 없는 줄은 건너뛴다. 메모장이 앞에 붙일 수 있는 BOM은 뗀다. */
fun readEnvFile(file: File): Map<String, String> = file.readLines()
    .map { it.removePrefix("﻿").trim() }
    .filter { !it.startsWith("#") && "=" in it }
    .associate { it.substringBefore("=").trim() to it.substringAfter("=").trim() }
    .filterValues { it.isNotEmpty() }

/** API 키를 PC 전체에 두지 않고 이 작업이 켠 프로세스에만 준다. .env가 있으면 그 환경변수로만 넣는다. */
fun JavaExec.useEnvFile() {
    val envFile = file(".env")
    doFirst {
        if (envFile.exists()) environment(readEnvFile(envFile))
    }
}

tasks.bootRun { useEnvFile() }

// 가상의 기록을 실제 Claude에 물어보고 답을 eval/status-answers.md에 남긴다. 비용이 들어 test·build에는 넣지 않는다.
tasks.register<JavaExec>("evalStatus") {
    group = "verification"
    description = "실제 Claude로 상태 요약을 평가한다(비용이 든다)."
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "com.dwlee.dalfam.server.eval.StatusEvalKt"
    javaLauncher = javaToolchains.launcherFor(java.toolchain)
    args(file("eval/status-answers.md").path)
    useEnvFile()
}

tasks.withType<Test> {
    useJUnitPlatform()
}
