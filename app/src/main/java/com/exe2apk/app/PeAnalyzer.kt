package com.exe2apk.app

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class PeInfo(
    val architecture: String,
    val bits: Int,
    val subsystem: String,
    val sections: Int
)

object PeAnalyzer {
    private const val MAX_HEADER_BYTES = 1024 * 1024

    fun analyze(input: InputStream): PeInfo {
        val output = ByteArrayOutputStream()
        val chunk = ByteArray(8192)
        while (output.size() < MAX_HEADER_BYTES) {
            val remaining = MAX_HEADER_BYTES - output.size()
            val count = input.read(chunk, 0, minOf(chunk.size, remaining))
            if (count < 0) break
            if (count == 0) continue
            output.write(chunk, 0, count)
        }
        val bytes = output.toByteArray()
        if (bytes.size < 64 || bytes[0] != 0x4D.toByte() || bytes[1] != 0x5A.toByte()) {
            throw IllegalArgumentException("Missing MZ executable signature.")
        }

        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val peOffset = buffer.getInt(0x3C)
        if (peOffset < 0 || peOffset > bytes.size - 26) {
            throw IllegalArgumentException("Invalid or incomplete PE header.")
        }
        if (buffer.getInt(peOffset) != 0x00004550) {
            throw IllegalArgumentException("Windows PE signature was not found.")
        }

        val machine = buffer.getShort(peOffset + 4).toInt() and 0xFFFF
        val sections = buffer.getShort(peOffset + 6).toInt() and 0xFFFF
        val optionalSize = buffer.getShort(peOffset + 20).toInt() and 0xFFFF
        val optionalOffset = peOffset + 24
        if (optionalSize < 70 || optionalOffset > bytes.size - optionalSize) {
            throw IllegalArgumentException("Incomplete PE optional header.")
        }

        val magic = buffer.getShort(optionalOffset).toInt() and 0xFFFF
        val bits = when (magic) {
            0x10B -> 32
            0x20B -> 64
            else -> throw IllegalArgumentException("Unknown PE optional-header format.")
        }
        val architecture = when (machine) {
            0x014C -> "x86"
            0x8664 -> "x86-64"
            0x01C0, 0x01C4 -> "ARM"
            0xAA64 -> "ARM64"
            else -> "Unknown (0x" + machine.toString(16) + ")"
        }
        val subsystemId = buffer.getShort(optionalOffset + 68).toInt() and 0xFFFF
        val subsystem = when (subsystemId) {
            1 -> "Native"
            2 -> "Windows GUI"
            3 -> "Windows console"
            7 -> "POSIX console"
            9 -> "Windows CE GUI"
            10 -> "EFI application"
            14 -> "Xbox"
            else -> "Unknown ($subsystemId)"
        }
        return PeInfo(architecture, bits, subsystem, sections)
    }
}
