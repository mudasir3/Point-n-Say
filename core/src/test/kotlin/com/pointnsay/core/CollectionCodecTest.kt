package com.pointnsay.core

import kotlin.test.Test
import kotlin.test.assertEquals

class CollectionCodecTest {
    @Test
    fun roundTrip_keepsEveryEntry() {
        val states = mapOf("cup" to ReviewState(2, 20_000), "bed" to ReviewState(0, 19_999))
        assertEquals(states, CollectionCodec.decode(CollectionCodec.encode(states)))
    }

    @Test
    fun decode_emptyText_isEmpty() {
        assertEquals(emptyMap(), CollectionCodec.decode(""))
    }

    @Test
    fun decode_skipsMalformedEntries_andKeepsGoodOnes() {
        val text = "cup:1:50,broken,bed:x:9,door:99:5,:1:2,pen:3:70"
        assertEquals(
            mapOf("cup" to ReviewState(1, 50), "pen" to ReviewState(3, 70)),
            CollectionCodec.decode(text),
        )
    }
}
