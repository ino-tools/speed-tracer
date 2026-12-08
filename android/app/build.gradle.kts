plugins {
    id("com.android.application")
}

android {
    namespace = "com.ino.speedtracer"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ino.speedtracer"
        minSdk = 26
        targetSdk = 36
        // Play に出すたびに versionCode を1つ上げる(同じ番号は二度と使えない)
        versionCode = 2
        versionName = "1.1.0"
    }

    // アップロード鍵(Play アプリ署名の「アップロード鍵」)。
    // 公開リポジトリに置いているが、Play Console へのログインなしでは更新を出せない。
    // 漏れて困る場合は Play Console の「アップロード鍵のリセット」で差し替えられる。
    signingConfigs {
        create("upload") {
            storeFile = file("upload.keystore")
            storePassword = "speedtracer"
            keyAlias = "upload"
            keyPassword = "speedtracer"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("upload")
        }
        release {
            signingConfig = signingConfigs.getByName("upload")
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
    }
}

// Webアプリ本体(リポジトリ直下のHTMLなど)を、ビルド時にアプリの中へ同梱する。
// 公開ページ(GitHub Pages)を読み込む形をやめ、通信なしで開けるようにするため。
val copyWeb = tasks.register<Copy>("copyWeb") {
    from(rootProject.projectDir.parentFile) {
        include("speed_tracer_pc.html", "manual.html", "manifest.json", "service-worker.js", "icon-*.png", "manual/*.jpg")
    }
    into(layout.buildDirectory.dir("generated/web/assets/web"))
}
android.sourceSets.getByName("main").assets.srcDir(layout.buildDirectory.dir("generated/web/assets"))
tasks.named("preBuild") { dependsOn(copyWeb) }

dependencies {
    implementation("androidx.webkit:webkit:1.12.1")
}
