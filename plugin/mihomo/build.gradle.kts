@file:Suppress("UnstableApiUsage")

plugins {
    id("com.android.application")
}

setupAppCommon()

val mihomoVersionName: String = run {
    val envOverride = System.getenv("MIHOMO_VERSION")?.trim()?.removePrefix("v")
    if (!envOverride.isNullOrEmpty()) return@run envOverride
    val envFile = rootProject.file("buildScript/lib/core/get_source_env.sh")
    if (envFile.exists()) {
        val match = Regex("MIHOMO_VERSION=\"([^\"]+)\"").find(envFile.readText())
        match?.groupValues?.getOrNull(1)?.removePrefix("v")?.takeIf { it.isNotEmpty() }
    } else {
        null
    } ?: "1.19.0"
}

val mihomoVersionCode: Int = run {
    val nums = Regex("""\d+""").findAll(mihomoVersionName).map { it.value.toInt() }.toList()
    when {
        nums.size >= 3 -> nums[0] * 10000 + nums[1] * 100 + nums[2]
        nums.size == 2 -> nums[0] * 10000 + nums[1] * 100
        nums.size == 1 -> nums[0]
        else -> 11900
    }
}

android {
    namespace = "moe.meowbox.plugin.mihomo"

    defaultConfig {
        applicationId = "moe.meowbox.plugin.mihomo"
        versionCode = mihomoVersionCode
        versionName = mihomoVersionName
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            isShrinkResources = false
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
            isUniversalApk = true
        }
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }
}
