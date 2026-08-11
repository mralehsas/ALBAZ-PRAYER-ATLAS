plugins {
    id("com.android.application")
}

val generatedWebAssets = layout.buildDirectory.dir("generated/albazWebAssets")

val syncWebAssets by tasks.registering(org.gradle.api.tasks.Sync::class) {
    from(rootProject.projectDir.parentFile) {
        include("index.html")
        include("styles.css")
        include("manifest.webmanifest")
        include("sw.js")
        include("assets/**")
    }
    into(generatedWebAssets.map { it.dir("web") })
}

android {
    namespace = "com.albaz.prayeratlas"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.albaz.prayeratlas"
        minSdk = 26
        targetSdk = 36
        versionCode = 10000
        versionName = "1.0.0"
    }

    sourceSets {
        getByName("main") {
            assets.srcDir(generatedWebAssets)
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources.excludes += setOf(
            "META-INF/AL2.0",
            "META-INF/LGPL2.1"
        )
    }
}

tasks.named("preBuild").configure {
    dependsOn(syncWebAssets)
}

dependencies {
    implementation("androidx.webkit:webkit:1.16.0")
}
