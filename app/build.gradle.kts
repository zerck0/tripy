import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room)
    jacoco
}

android {
    namespace = "com.example.tripy"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.tripy"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Clé REST Countries lue dans local.properties (jamais commitée). Vide si absente : l'app affiche une erreur.
        val localProperties = Properties().apply {
            rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
        }
        buildConfigField(
            "String",
            "RESTCOUNTRIES_API_KEY",
            "\"${localProperties.getProperty("RESTCOUNTRIES_API_KEY", "")}\"",
        )
        // Clé Google Maps (local.properties, jamais commitée), injectée dans le manifeste. Vide : carte grise.
        manifestPlaceholders["MAPS_API_KEY"] = localProperties.getProperty("MAPS_API_KEY", "")
    }

    buildTypes {
        debug {
            // Enregistre la couverture pendant les tests unitaires (lue par la tâche jacocoTestReport plus bas).
            enableUnitTestCoverage = true
        }
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

// Rapport de couverture : ./gradlew jacocoTestReport → app/build/reports/jacoco/jacocoTestReport/html/index.html
// On mesure la logique (ViewModels, use cases, repositories, mappers). Sont exclus le code généré
// par Hilt et Room, et l'UI Compose (écrans, composants, thème, navigation), non testable en test unitaire.
tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    reports {
        html.required = true
        xml.required = true
    }
    val excluded = listOf(
        // Généré
        "**/R.class", "**/R$*.class", "**/BuildConfig.*", "**/Manifest*.*",
        "**/Hilt_*", "**/*_Factory*", "**/*_MembersInjector*", "**/*_HiltModules*",
        "**/*_GeneratedInjector*", "**/*_HiltComponents*", "**/*_ComponentTreeDeps*",
        "**/Dagger*", "hilt_aggregated_deps/**", "dagger/**", "**/*_Impl*",
        // UI Compose et configuration
        "**/*Screen*", "**/*Sheet*", "**/ComposableSingletons*", "**/MainActivity*", "**/TripyApp*",
        "com/example/tripy/ui/components/**", "com/example/tripy/ui/theme/**",
        "com/example/tripy/navigation/TripyNavHost*", "com/example/tripy/di/**",
    )
    val buildDir = layout.buildDirectory
    classDirectories.setFrom(
        fileTree(buildDir.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) { exclude(excluded) },
        fileTree(buildDir.dir("intermediates/javac/debug/compileDebugJavaWithJavac/classes")) { exclude(excluded) },
    )
    sourceDirectories.setFrom("src/main/java")
    executionData.setFrom(buildDir.file("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec"))
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.compose.material.icons.extended)

    // Lifecycle / ViewModel / Navigation
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // DataStore (session)
    implementation(libs.androidx.datastore.preferences)

    // Réseau
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)

    // Carte
    implementation(libs.maps.compose)

    // Images
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockito.kotlin)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}