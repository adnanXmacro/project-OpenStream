plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.chaquo.python")
}

android {
    namespace = "com.openstreambyadnan.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.openstreambyadnan.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.0"

        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }

        // URL of YOUR version.json (raw GitHub URL). Empty = update check disabled.
        buildConfigField("String", "UPDATE_JSON_URL", "\"\"")
    }

    buildFeatures { buildConfig = true }

    // IMPORTANT: Android's default asset-ignore pattern contains "<dir>_*", which silently
    // DROPS folders starting with "_" - including Next.js's "_next" (all CSS/JS). Without
    // this override the app shows unstyled HTML stuck on "Synchronizing Catalog".
    androidResources {
        ignoreAssetsPattern = "!.svn:!.git:!.ds_store:!*.scc:.*:!CVS:!thumbs.db:!picasa.ini:!*~"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    buildTypes {
        release { isMinifyEnabled = false }
    }
}

chaquopy {
    defaultConfig {
        version = "3.11"
        pip {
            // Plain uvicorn (no [standard]) avoids uvloop/httptools native builds.
            install("fastapi>=0.115,<1")
            install("uvicorn>=0.30,<1")
            install("requests>=2.32,<3")
            install("pydantic>=2.8,<3")
            install("httpx>=0.27,<1")
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
}

// ---- Bundle the untouched upstream backend + the built dashboard ----------
val repoRoot = rootProject.projectDir.parentFile

val syncBackend by tasks.registering(Copy::class) {
    val src = File(repoRoot, "backend/upstream")
    doFirst {
        if (!File(src, "moviebox_api_server.py").exists()) {
            throw GradleException(
                "Upstream backend not found at backend/upstream. " +
                "Run: git submodule add <UPSTREAM_REPO_URL> backend/upstream " +
                "(see docs/UPSTREAM_SYNC.md)")
        }
    }
    from(src) { include("moviebox_api_server.py", "moviebox_api/**") }
    into(layout.projectDirectory.dir("src/main/python"))   // launcher.py lives here too
}

val syncDashboard by tasks.registering(Sync::class) {
    val out = File(repoRoot, "dashboard/out")
    doFirst {
        if (!File(out, "index.html").exists()) {
            throw GradleException(
                "Dashboard build not found at dashboard/out. Run scripts/build_web.sh first.")
        }
    }
    from(out)
    into(layout.projectDirectory.dir("src/main/assets/www"))
}

tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn(syncBackend, syncDashboard)
}
