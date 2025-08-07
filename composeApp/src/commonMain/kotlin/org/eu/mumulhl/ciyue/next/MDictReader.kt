package org.eu.mumulhl.ciyue.next

import kotlinx.coroutines.flow.Flow

expect class MDictReader(path: String) {
    var numEntries: Long
    var recordBlockOffset: Long

    var onHeaderRead: (() -> Unit)?
    var onRecordBlockInfoRead: (() -> Unit)?

    suspend fun initDict(
        readKeys: Boolean = true,
        readRecordBlockInfo: Boolean = true,
        readHeader: Boolean = true,
    )

    suspend fun close()

    suspend fun locate(key: String): RecordOffsetInfo?

    suspend fun locateAll(key: String): List<RecordOffsetInfo>

    fun search(key: String, limit: Int? = null): List<String>



    fun exist(key: String): Boolean

    suspend fun readOneMdd(recordOffsetInfo: RecordOffsetInfo): ByteArray

    suspend fun readOneMdx(recordOffsetInfo: RecordOffsetInfo): String

    fun readWithMddData(): Flow<MddRecord>

    fun readWithMdxData(): Flow<MdxRecord>

    fun readWithOffset(): Flow<RecordOffsetInfo>
}

/**
 * An MDD record, containing a keyword and its raw binary data.
 */
data class MddRecord(val keyText: String, val data: ByteArray) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        other as MddRecord
        if (keyText != other.keyText) return false
        return data.contentEquals(other.data)
    }

    override fun hashCode(): Int {
        var result = keyText.hashCode()
        result = 31 * result + data.contentHashCode()
        return result
    }
}

/**
 * An MDX record, containing a keyword and its text data.
 */
data class MdxRecord(val keyText: String, val data: String)

/**
 * Offset information for a record, used to locate and decompress the data of a specific record.
 */
data class RecordOffsetInfo(
    val keyText: String,
    val recordBlockOffset: Long,
    val startOffset: Long,
    val endOffset: Long,
    val compressedSize: Long
)
