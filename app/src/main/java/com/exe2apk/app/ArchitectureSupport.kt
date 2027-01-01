package com.exe2apk.app

import android.os.Build

data class ArchitectureAssessment(
    val hostAbis: List<String>,
    val cpuMatch: String,
    val translation: String,
    val readiness: String
)

object ArchitectureSupport {
    fun assess(windowsArchitecture: String, hostAbis: Array<String> = Build.SUPPORTED_ABIS): ArchitectureAssessment {
        val abis = hostAbis.toList()
        val hostArm64 = abis.any { it == "arm64-v8a" }
        val hostArm32 = abis.any { it == "armeabi-v7a" || it == "armeabi" }
        val hostX64 = abis.any { it == "x86_64" }
        val hostX86 = abis.any { it == "x86" }

        val normalized = windowsArchitecture.lowercase()
        val (match, translation) = when (normalized) {
            "x86-64", "x64", "amd64" -> when {
                hostX64 -> "CPU family matches" to "No CPU translation expected"
                hostArm64 -> "Different CPU families" to "Box64-class x86-64 translation required"
                else -> "No matching Android ABI detected" to "A compatible CPU translation layer is required"
            }
            "x86", "i386", "i686" -> when {
                hostX86 -> "CPU family matches" to "No CPU translation expected"
                hostX64 -> "Related x86 family" to "32-bit x86 support must be available on this Android build"
                hostArm64 || hostArm32 -> "Different CPU families" to "Box86-class 32-bit x86 translation required"
                else -> "No matching Android ABI detected" to "A compatible CPU translation layer is required"
            }
            "arm64", "arm64-v8a" -> if (hostArm64) {
                "CPU family matches" to "No CPU translation expected"
            } else {
                "Different CPU families" to "ARM64 translation or a matching device ABI required"
            }
            "arm", "arm32", "armv7" -> if (hostArm32 || hostArm64) {
                "ARM CPU family detected" to "32-bit ARM support must be available on this Android build"
            } else {
                "Different CPU families" to "ARM translation or a matching device ABI required"
            }
            else -> "Unknown Windows architecture" to "Architecture support cannot be determined"
        }

        return ArchitectureAssessment(
            hostAbis = abis,
            cpuMatch = match,
            translation = translation,
            readiness = "Windows compatibility runtime is not integrated yet. CPU matching alone cannot run a Windows program."
        )
    }
}
