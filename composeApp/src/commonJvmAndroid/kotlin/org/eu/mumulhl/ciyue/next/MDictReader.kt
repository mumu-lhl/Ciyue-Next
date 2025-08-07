package org.eu.mumulhl.ciyue.next

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import org.apache.commons.text.StringEscapeUtils
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.Charset

/**
 * A reader for MDX/MDD files.
 *
 * @param path The path to the file.
 */
actual class MDictReader actual constructor(private val path: String) {

    private val isMdx: Boolean = path.endsWith(".mdx", ignoreCase = true)
    private val stylesheet = mutableMapOf<String, Pair<String, String>>()

    actual var numEntries: Long = 0
    private var numberWidth: Int = 4
    private var keyBlockOffset: Long = 0
    actual var recordBlockOffset: Long = 0
    private var version: Double = 1.0
    private lateinit var encoding: Charset
    private var file: RandomAccessFile? = null
    lateinit var keyList: List<Pair<Long, String>>
    private var encrypt: Int = 0
    private var recordBlockInfoList: List<Pair<Long, Long>>? = null
    private var totalDecompressedSize: Long? = null

    lateinit var header: Map<String, String>

    actual var onHeaderRead: (() -> Unit)? = null
    actual var onRecordBlockInfoRead: (() -> Unit)? = null

    /**
     * Initializes the dictionary.
     *
     * @param readKeys Whether to read the key list.
     * @param readRecordBlockInfo Whether to read the record block information.
     * @param readHeader Whether to read the dictionary header.
     */
    actual suspend fun initDict(
        readKeys: Boolean,
        readRecordBlockInfo: Boolean,
        readHeader: Boolean,
    ) = withContext(Dispatchers.IO) {
        if (file == null) {
            file = RandomAccessFile(File(path), "r")
        }

        if (readHeader) {
            header = readHeader()
        }

        if (readKeys) {
            keyList = readKeys()
            if (readRecordBlockInfo) {
                readRecordBlockInfo()
            }
        }
    }

    /**
     * Closes the dictionary file.
     */
    actual suspend fun close() = withContext(Dispatchers.IO) {
        file?.close()
        file = null
    }

    /**
     * Locates the position information of a key.
     *
     * @param key The key to look for.
     * @return A [RecordOffsetInfo] object if found, otherwise null.
     */
    actual suspend fun locate(key: String): RecordOffsetInfo? = withContext(Dispatchers.IO) {
        val keyIndex = keyList.binarySearch(0, keyList.size) {
            it.second.compareTo(key)
        }

        if (keyIndex < 0) return@withContext null

        return@withContext getKeyRecordOffset(keyIndex)
    }

    /**
     * Locates all occurrences of a key.
     *
     * @param key The key to look for.
     * @return A list of [RecordOffsetInfo] objects for all matching entries.
     */
    actual suspend fun locateAll(key: String): List<RecordOffsetInfo> = withContext(Dispatchers.IO) {
        val results = mutableListOf<RecordOffsetInfo>()
        // Use binarySearch to find the insertion point of the first potential match
        var keyIndex = keyList.binarySearch(0, keyList.size) {
            it.second.compareTo(key)
        }
        if (keyIndex < 0) {
            keyIndex = -keyIndex - 1
        }

        // Search backwards for the first exact match
        while (keyIndex > 0 && keyList[keyIndex - 1].second == key) {
            keyIndex--
        }

        // Iterate through all matching keys
        while (keyIndex < keyList.size && keyList[keyIndex].second == key) {
            getKeyRecordOffset(keyIndex)?.let { results.add(it) }
            keyIndex++
        }

        return@withContext results
    }

    /**
     * Searches for keywords containing the given text.
     *
     * @param key The text to search for.
     * @param limit The maximum number of results.
     * @return A list of matching keywords.
     */
    actual fun search(key: String, limit: Int?): List<String> {
        val firstMatchIndex = keyList.map { it.second }.binarySearch(key)
        var startIndex = if (firstMatchIndex < 0) -firstMatchIndex - 1 else firstMatchIndex

        while (startIndex > 0 && keyList[startIndex - 1].second.startsWith(key)) {
            startIndex--
        }

        val matchedKeys = mutableListOf<String>()
        for (i in startIndex until keyList.size) {
            if (limit != null && matchedKeys.size >= limit) {
                break
            }
            val currentKey = keyList[i].second
            if (currentKey.startsWith(key)) {
                matchedKeys.add(currentKey)
            } else {
                break
            }
        }
        return matchedKeys
    }

    /**
     * Checks if a key exists.
     *
     * @param key The key to check.
     * @return True if the key exists, false otherwise.
     */
    actual fun exist(key: String): Boolean {
        return keyList.binarySearch { it.second.compareTo(key) } >= 0
    }

    /**
     * Reads a single record from an MDD file.
     *
     * @param recordOffsetInfo Obtained from [readWithOffset] or [locate].
     * @return A [ByteArray] containing the record data.
     */
    actual suspend fun readOneMdd(recordOffsetInfo: RecordOffsetInfo): ByteArray = withContext(Dispatchers.IO) {
        val f = file ?: throw IOException("File is not open")
        f.seek(recordOffsetInfo.recordBlockOffset)
        val recordBlock = decodeBlock(f.readBytes(recordOffsetInfo.compressedSize.toInt()))
        return@withContext recordBlock.sliceArray(recordOffsetInfo.startOffset.toInt() until recordOffsetInfo.endOffset.toInt())
    }

    /**
     * Reads a single record from an MDX file.
     *
     * @param recordOffsetInfo Obtained from [readWithOffset] or [locate].
     * @return A [String] containing the record data.
     */
    actual suspend fun readOneMdx(recordOffsetInfo: RecordOffsetInfo): String = withContext(Dispatchers.IO) {
        val data = readOneMdd(recordOffsetInfo)
        return@withContext treatRecordMdxData(data)
    }

    /**
     * Reads records from an MDD file and returns a [Flow] of [MddRecord] objects.
     */
    actual fun readWithMddData(): Flow<MddRecord> = readRecords { keyText, originalData, _, _, _, _ ->
        MddRecord(keyText, originalData)
    }

    /**
     * Reads records from an MDX file and returns a [Flow] of [MdxRecord] objects.
     */
    actual fun readWithMdxData(): Flow<MdxRecord> = readRecords { keyText, originalData, _, _, _, _ ->
        val data = treatRecordMdxData(originalData)
        MdxRecord(keyText, data)
    }

    /**
     * Reads records and returns a [Flow] of [RecordOffsetInfo] objects.
     */
    actual fun readWithOffset(): Flow<RecordOffsetInfo> = readRecords { keyText, _, recordBlockOffset, startOffset, endOffset, compressedSize ->
        RecordOffsetInfo(keyText, recordBlockOffset, startOffset, endOffset, compressedSize)
    }

    // --- Private Methods ---

    private fun getKeyRecordOffset(keyIndex: Int): RecordOffsetInfo? {
        val recordStart = keyList[keyIndex].first
        val recordEnd = if (keyIndex < keyList.size - 1) keyList[keyIndex + 1].first else -1L

        val actualRecordEnd = if (recordEnd == -1L) totalDecompressedSize!! else recordEnd

        var accumulatedDecompressedSize = 0L
        var recordBlockFileOffset = recordBlockOffset + numberWidth * 4
        recordBlockFileOffset += recordBlockInfoList!!.size * numberWidth * 2

        for (blockInfo in recordBlockInfoList!!) {
            val compressedSize = blockInfo.first
            val decompressedSize = blockInfo.second

            if (recordStart < accumulatedDecompressedSize + decompressedSize) {
                val startOffset = recordStart - accumulatedDecompressedSize
                var endOffset = actualRecordEnd - accumulatedDecompressedSize
                if (endOffset > decompressedSize) {
                    endOffset = decompressedSize
                }
                return RecordOffsetInfo(
                    keyList[keyIndex].second,
                    recordBlockFileOffset,
                    startOffset,
                    endOffset,
                    compressedSize
                )
            }
            accumulatedDecompressedSize += decompressedSize
            recordBlockFileOffset += compressedSize
        }
        return null
    }

    private fun decodeBlock(block: ByteArray): ByteArray {
        val info = ByteBuffer.wrap(block, 0, 4).order(ByteOrder.LITTLE_ENDIAN).int
        val compressionMethod = info and 0xf
        val data = block.sliceArray(8 until block.size)

        return when (compressionMethod) {
            0 -> data
            2 -> zlibDecompress(data)
            else -> throw IOException("Compression method not supported")
        }
    }

    private fun decodeKeyBlock(keyBlockCompressed: ByteArray, keyBlockInfoList: List<Long>): List<Pair<Long, String>> {
        val keys = mutableListOf<Pair<Long, String>>()
        var offset = 0
        for (compressedSize in keyBlockInfoList) {
            val keyBlock = decodeBlock(
                keyBlockCompressed.sliceArray(offset until offset + compressedSize.toInt())
            )
            keys.addAll(splitKeyBlock(keyBlock))
            offset += compressedSize.toInt()
        }
        return keys
    }

    private fun decodeKeyBlockInfo(keyBlockInfoCompressed: ByteArray): List<Long> {
        var infoBytes = keyBlockInfoCompressed
        if (version >= 2.0 && encrypt == 2) {
            val key = RIPEMD128.hash(infoBytes.sliceArray(4..7) + byteArrayOf(0x95.toByte(), 0x36, 0x00, 0x00))
            val decryptedPart = fastDecrypt(infoBytes.sliceArray(8 until infoBytes.size), key)
            infoBytes = infoBytes.sliceArray(0..7) + decryptedPart
        }

        val keyBlockInfo = if (version >= 2.0) zlibDecompress(infoBytes.sliceArray(8 until infoBytes.size)) else infoBytes

        val keyBlockInfoList = mutableListOf<Long>()
        var i = 0
        val byteWidth = if (version >= 2.0) 2 else 1
        val textTerm = if (version >= 2.0) 1 else 0

        while (i < keyBlockInfo.size) {
            i += numberWidth
            val textHeadSize = readByte(keyBlockInfo, byteWidth, i)
            i += byteWidth
            i += (textHeadSize + textTerm) * if (encoding.name().startsWith("UTF-16")) 2 else 1

            val textTailSize = readByte(keyBlockInfo, byteWidth, i)
            i += byteWidth
            i += (textTailSize + textTerm) * if (encoding.name().startsWith("UTF-16")) 2 else 1

            val keyBlockCompressedSize = readNumber(keyBlockInfo, numberWidth, i)
            i += numberWidth
            readNumber(keyBlockInfo, numberWidth, i) // decompressed size, not used
            i += numberWidth

            keyBlockInfoList.add(keyBlockCompressedSize)
        }
        return keyBlockInfoList
    }


    private fun parseHeader(headerString: String): Map<String, String> {
        val regex = """(\w+)="([^"]*)"""".toRegex()
        return regex.findAll(headerString).associate {
            it.groupValues[1] to it.groupValues[2]
        }
    }

    @Throws(IOException::class)
    private fun readHeader(): Map<String, String> {
        val f = file ?: throw IOException("File is not open")
        f.seek(0)
        val headerByteSize = readNumberFromFile(f, 4).toInt()
        val contentBytes = f.readBytes(headerByteSize)

        // Find null terminator for the string
        var end = contentBytes.size
        if (end > 1 && contentBytes[end - 1] == 0.toByte() && contentBytes[end - 2] == 0.toByte()) {
            end -= 2
            encoding = Charsets.UTF_16LE
        } else if (end > 0 && contentBytes[end - 1] == 0.toByte()) {
            end -= 1
            encoding = Charsets.UTF_8
        }

        val content = String(contentBytes, 0, end, encoding)

        keyBlockOffset = (headerByteSize + 8).toLong()

        val tags = parseHeader(content)

        version = tags["GeneratedByEngineVersion"]?.toDoubleOrNull() ?: 1.0

        var encodingStr = tags["Encoding"]?.uppercase() ?: ""
        if (encodingStr.isEmpty()) {
            encodingStr = if (isMdx) "UTF-8" else "UTF-16"
        }
        if (encodingStr == "GBK" || encodingStr == "GB2312") encodingStr = "GB18030"
        encoding = Charset.forName(encodingStr)

        encrypt = when (tags["Encrypted"]) {
            "Yes" -> 1
            null, "No" -> 0
            else -> tags["Encrypted"]!!.toInt()
        }

        tags["StyleSheet"]?.let {
            val unescape = StringEscapeUtils::unescapeHtml4
            val lines = it.split("\n")
            for (i in lines.indices step 3) {
                if (i + 2 < lines.size) {
                    stylesheet[lines[i]] = Pair(unescape(lines[i + 1]), unescape(lines[i + 2]))
                }
            }
        }

        numberWidth = if (version < 2.0) 4 else 8
        if (version >= 3.0) encoding = Charsets.UTF_8

        onHeaderRead?.invoke()

        return tags
    }

    @Throws(IOException::class)
    private fun readKeys(): List<Pair<Long, String>> {
        val f = file ?: throw IOException("File is not open")
        f.seek(keyBlockOffset)

        f.readBytes(numberWidth) // num key blocks, not used
        numEntries = readNumberFromFile(f, numberWidth)

        if (version >= 2.0) f.readBytes(numberWidth) // key block info decompressed size, not used
        val keyBlockInfoSize = readNumberFromFile(f, numberWidth).toInt()
        val keyBlockSize = readNumberFromFile(f, numberWidth).toInt()
        if (version >= 2.0) f.readBytes(4) // checksum, not used

        val keyBlockInfoList = decodeKeyBlockInfo(f.readBytes(keyBlockInfoSize))
        val keyBlockCompressed = f.readBytes(keyBlockSize)

        val localKeyList = decodeKeyBlock(keyBlockCompressed, keyBlockInfoList).toMutableList()
        localKeyList.sortBy { it.second }

        recordBlockOffset = f.filePointer
        return localKeyList
    }

    @Throws(IOException::class)
    private fun readRecordBlockInfo() {
        val f = file ?: throw IOException("File is not open")
        f.seek(recordBlockOffset)

        val numRecordBlocks = readNumberFromFile(f, numberWidth)
        readNumberFromFile(f, numberWidth) // num entries
        readNumberFromFile(f, numberWidth) // size of record block info
        readNumberFromFile(f, numberWidth) // size of record block

        val list = mutableListOf<Pair<Long, Long>>()
        var totalSize = 0L
        (0 until numRecordBlocks).forEach { i ->
            val compressedSize = readNumberFromFile(f, numberWidth)
            val decompressedSize = readNumberFromFile(f, numberWidth)
            list.add(Pair(compressedSize, decompressedSize))
            totalSize += decompressedSize
        }
        recordBlockInfoList = list
        totalDecompressedSize = totalSize
        onRecordBlockInfoRead?.invoke()
    }

    private fun <T> readRecords(
        recordProcessor: (String, ByteArray, Long, Long, Long, Long) -> T
    ): Flow<T> = flow {
        val f = file ?: throw IOException("File is not open")
        f.seek(recordBlockOffset)

        val numRecordBlocks = readNumberFromFile(f, numberWidth)
        f.readBytes(numberWidth) // num entries
        f.readBytes(numberWidth) // size of record block info
        f.readBytes(numberWidth) // size of record block

        val recordBlockInfoListLocal = mutableListOf<Long>()
        (0 until numRecordBlocks).forEach { i ->
            val compressedSize = readNumberFromFile(f, numberWidth)
            readNumberFromFile(f, numberWidth) // decompressed size
            recordBlockInfoListLocal.add(compressedSize)
        }

        var offset = 0L
        var keyIndex = 0
        var currentRecordBlockOffset = f.filePointer

        for (compressedSize in recordBlockInfoListLocal) {
            val recordBlock = decodeBlock(f.readBytes(compressedSize.toInt()))

            while (keyIndex < keyList.size) {
                val (recordStart, keyText) = keyList[keyIndex]
                if (recordStart - offset >= recordBlock.size) break

                val recordEnd = if (keyIndex < keyList.size - 1) keyList[keyIndex + 1].first else recordBlock.size + offset

                val start = (recordStart - offset).toInt()
                val end = (recordEnd - offset).toInt()
                val originalData = recordBlock.sliceArray(start until end)

                emit(recordProcessor(keyText, originalData, currentRecordBlockOffset, start.toLong(), end.toLong(), compressedSize))
                keyIndex++
            }
            offset += recordBlock.size
            currentRecordBlockOffset += compressedSize
        }
    }

    private fun splitKeyBlock(keyBlock: ByteArray): List<Pair<Long, String>> {
        val keyListLocal = mutableListOf<Pair<Long, String>>()
        var keyStartIndex = 0
        val termWidth = if (encoding.name().startsWith("UTF-16")) 2 else 1

        while (keyStartIndex < keyBlock.size) {
            val keyId = readNumber(keyBlock, numberWidth, keyStartIndex)

            var keyEndIndex = -1
            for (i in keyStartIndex + numberWidth until keyBlock.size step termWidth) {
                if (termWidth == 1 && keyBlock[i] == 0.toByte()) {
                    keyEndIndex = i
                    break
                }
                if (termWidth == 2 && keyBlock[i] == 0.toByte() && keyBlock[i + 1] == 0.toByte()) {
                    keyEndIndex = i
                    break
                }
            }
            if (keyEndIndex == -1) break

            val keyTextBytes = keyBlock.sliceArray(keyStartIndex + numberWidth until keyEndIndex)
            var keyText = String(keyTextBytes, encoding)

            if (!isMdx) {
                keyText = keyText.replace('\\', '/')
                if (keyText.startsWith('/')) {
                    keyText = keyText.substring(1)
                }
            }
            keyListLocal.add(Pair(keyId, keyText))
            keyStartIndex = keyEndIndex + termWidth
        }
        return keyListLocal
    }

    private fun substituteStylesheet(txt: String): String {
        val regex = Regex("`\\d+`")
        return regex.replace(txt) { matchResult ->
            val styleKey = matchResult.value.trim('`')
            val style = stylesheet[styleKey]
            style?.let { "${it.first}${styleKey}${it.second}" } ?: matchResult.value
        }
    }

    private fun treatRecordMdxData(data: ByteArray): String {
        var dataReturned = String(data, encoding)
        if (stylesheet.isNotEmpty()) {
            dataReturned = substituteStylesheet(dataReturned)
        }
        return dataReturned
    }

    private fun RandomAccessFile.readBytes(count: Int): ByteArray {
        val bytes = ByteArray(count)
        readFully(bytes)
        return bytes
    }
}