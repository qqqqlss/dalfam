import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room3)
    // 서버와 주고받는 DTO와, 기기에 저장하는 AI 답에 @Serializable을 붙이기 위해.
    alias(libs.plugins.kotlinSerialization)
    // @Module·@Singleton 같은 어노테이션을 읽어 Koin 등록 코드를 컴파일할 때 만들어 준다.
    // 정의(definition)가 있는 Gradle 모듈마다 붙여야 한다.
    alias(libs.plugins.koinCompiler)
}

kotlin {
    compilerOptions {
        // Room이 생성하는 DalfamDatabaseConstructor가 expect/actual object라 Beta 경고를 끈다.
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }
    android {
        namespace = "com.dwlee.dalfam.data"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }
    // DB 테스트용. Android 호스트 테스트에서는 sqlite-bundled의 Android용 네이티브 라이브러리를
    // 불러올 수 없어서, 데스크톱용 네이티브가 들어 있는 jvm 타깃에서 실제 SQLite로 검증한다.
    jvm()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(project(":domain"))
            implementation(libs.room3.runtime)
            implementation(libs.sqlite.bundled)
            // 설정값 저장(키-값). Android 전용 SharedPreferences를 대신하는 KMP 지원 라이브러리.
            implementation(libs.datastore.preferences.core)
            implementation(libs.koin.core)
            implementation(libs.koin.annotations)
            // 달팸 서버 호출(AI 상태 요약). 실제 통신을 맡는 엔진은 플랫폼마다 따로 넣는다.
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.contentNegotiation)
            // 로그인 토큰을 Authorization 헤더에 싣고, 만료되면 리프레시 토큰으로 다시 받는다(ADR 0018).
            implementation(libs.ktor.client.auth)
            implementation(libs.ktor.serialization.json)
            implementation(libs.kotlinx.serialization.json)
        }
        androidMain.dependencies {
            // androidContext()로 Application Context를 꺼내 쓰기 위해
            implementation(libs.koin.android)
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            // iOS의 URLSession을 쓰는 엔진
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
            // 진짜 서버 없이 정해진 응답을 돌려주는 엔진
            implementation(libs.ktor.client.mock)
        }
    }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}
dependencies {
    listOf("kspAndroid", "kspJvm", "kspIosArm64", "kspIosSimulatorArm64").forEach {
        add(it, libs.room3.compiler)
    }
}
