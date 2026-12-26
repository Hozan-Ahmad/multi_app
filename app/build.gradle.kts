plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.multiapp.einmaleins"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.multiapp.einmaleins"
        minSdk = 24
        targetSdk = 35
        // Auf GitHub wird die Versionsnummer automatisch hochgezählt (siehe .github/workflows/build.yml).
        val code = System.getenv("VERSION_CODE")?.toIntOrNull() ?: 1
        versionCode = code
        versionName = "1.$code"
        buildConfigField("String", "UPDATE_URL", "\"https://api.github.com/repos/Hozan-Ahmad/multi_app/releases/latest\"")
    }

    // Der alte, öffentliche Schlüssel: hier nur noch für die Test-App. Echte Versionen signiert GitHub
    // mit dem neuen, geheimen Schlüssel (siehe tools/apk-signieren.sh).
    signingConfigs {
        create("app") {
            storeFile = file("einmaleins.keystore")
            storePassword = "einmaleins"
            keyAlias = "einmaleins"
            keyPassword = "einmaleins"
        }
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        // Eigene App „Mathe-Held Test“ neben der echten: kommt den Daten der Kinder nicht in die Quere.
        debug {
            applicationIdSuffix = ".test"
            buildConfigField("String", "UPDATE_URL", "\"\"") // Die Test-App sucht nicht nach Updates.
            signingConfig = signingConfigs.getByName("app")
        }
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    // org.json steckt in Android, für Tests auf dem PC braucht es die echte Bibliothek.
    testImplementation("org.json:json:20240303")
}
