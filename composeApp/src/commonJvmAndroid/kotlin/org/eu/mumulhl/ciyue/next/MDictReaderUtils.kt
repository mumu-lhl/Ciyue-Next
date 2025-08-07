package org.eu.mumulhl.ciyue.next

import org.bouncycastle.crypto.digests.RIPEMD128Digest
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.DataFormatException
import java.util.zip.Inflater

/**
 * Decrypts data using XOR.
 *
 * @param data The data to decrypt.
 * @param key The decryption key.
 * @return The decrypted data (modified in-place).
 */
internal fun fastDecrypt(data: ByteArray, key: ByteArray): ByteArray {
    val keyLength = key.size
    var previous = 0x36

    for (i in data.indices) {
        val currentByte = data[i].toUByte().toInt()
        var t = (currentByte shr 4 or (currentByte shl 4)) and 0xFF
        t = t xor previous xor (i and 0xFF) xor (key[i % keyLength].toUByte().toInt())
        previous = currentByte
        data[i] = t.toByte()
    }
    return data
}

/**
 * Reads one or two bytes (unsigned) from a byte array.
 *
 * @param buffer The byte array containing the data.
 * @param byteWidth The number of bytes to read (1 or 2).
 * @param start The starting position to read from.
 * @return The unsigned numeric value (as an Int).
 */
internal fun readByte(buffer: ByteArray, byteWidth: Int, start: Int = 0): Int {
    // Correction: Changed byte order from LITTLE_ENDIAN to BIG_ENDIAN to match the working Dart implementation
    val byteBuffer = ByteBuffer.wrap(buffer).order(ByteOrder.BIG_ENDIAN)
    return if (byteWidth == 1) {
        // For a single byte, byte order does not affect the result
        buffer[start].toUByte().toInt()
    } else {
        // Use BIG_ENDIAN to match Dart's default behavior
        byteBuffer.getShort(start).toUShort().toInt()
    }
}

/**
 * Reads a 4-byte or 8-byte number from a byte array.
 *
 * @param buffer The byte array containing the data.
 * @param numberWidth The number of bytes to read (4 or 8).
 * @param start The starting position to read from.
 * @return The numeric value (as a Long).
 */
internal fun readNumber(buffer: ByteArray, numberWidth: Int, start: Int = 0): Long {
    val byteBuffer = ByteBuffer.wrap(buffer).order(ByteOrder.BIG_ENDIAN)
    return if (numberWidth == 4) {
        byteBuffer.getInt(start).toLong()
    } else {
        byteBuffer.getLong(start)
    }
}

/**
 * Reads a 4-byte or 8-byte number from a RandomAccessFile.
 *
 * @param file The file to read from.
 * @param numberWidth The number of bytes to read (4 or 8).
 * @return The numeric value (as a Long).
 * @throws IOException If an I/O error occurs.
 */
@Throws(IOException::class)
internal fun readNumberFromFile(file: RandomAccessFile, numberWidth: Int): Long {
    val bytes = ByteArray(numberWidth)
    file.readFully(bytes)
    return if (numberWidth == 4) {
        ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).int.toLong()
    } else {
        ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).long
    }
}

/**
 * A wrapper for the RIPEMD128 hash algorithm.
 * Requires the Bouncy Castle library.
 */
internal object RIPEMD128 {
    fun hash(data: ByteArray): ByteArray {
        val digest = RIPEMD128Digest()
        digest.update(data, 0, data.size)
        val out = ByteArray(digest.digestSize)
        digest.doFinal(out, 0)
        return out
    }
}

/**
 * Decompresses data using zlib.
 *
 * @param data The byte array to decompress.
 * @return The decompressed byte array.
 * @throws DataFormatException If the data format is incorrect.
 */
@Throws(DataFormatException::class)
internal fun zlibDecompress(data: ByteArray): ByteArray {
    val inflater = Inflater()
    inflater.setInput(data)
    val outputStream = ByteArrayOutputStream()
    val buffer = ByteArray(1024)
    while (!inflater.finished()) {
        val count = inflater.inflate(buffer)
        outputStream.write(buffer, 0, count)
    }
    inflater.end()
    return outputStream.toByteArray()
}

/**
 * Checks if a byte array ends with a specified suffix.
 */
internal fun ByteArray.endsWith(suffix: ByteArray): Boolean {
    if (size < suffix.size) return false
    for (i in suffix.indices) {
        if (this[size - suffix.size + i] != suffix[i]) {
            return false
        }
    }
    return true
}
