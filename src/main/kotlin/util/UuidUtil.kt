package util

import java.nio.ByteBuffer
import java.util.*

object UuidUtil {
    fun bytesToUuid(bytes: ByteArray): UUID {
        require(bytes.size == 16) { "UUID byte array must be 16 bytes long" }
        val buffer = ByteBuffer.wrap(bytes)
        val high = buffer.long
        val low  = buffer.long
        return UUID(high, low)
    }

    fun uuidToBytes(uuid: UUID): ByteArray {
        return ByteBuffer.allocate(16)
            .putLong(uuid.mostSignificantBits)
            .putLong(uuid.leastSignificantBits)
            .array()
    }
}