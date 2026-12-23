package com.pointnsay.core

/** Compact text form of a collection for local storage: `id:box:dueDay` entries joined by commas. */
public object CollectionCodec {
    public fun encode(states: Map<String, ReviewState>): String =
        states.entries.joinToString(",") { "${it.key}:${it.value.box}:${it.value.dueDay}" }

    /** Reads [text]; malformed entries are skipped instead of failing the whole load. */
    public fun decode(text: String): Map<String, ReviewState> = text.split(',').mapNotNull(::parseEntry).toMap()

    private fun parseEntry(entry: String): Pair<String, ReviewState>? {
        val parts = entry.split(':')
        val box = parts.getOrNull(1)?.toIntOrNull()
        val due = parts.getOrNull(2)?.toLongOrNull()
        val valid = parts.size == PARTS && parts[0].isNotBlank() && box in 0..Leitner.maxBox && due != null
        return if (valid) parts[0] to ReviewState(box!!, due!!) else null
    }

    private const val PARTS = 3
}
