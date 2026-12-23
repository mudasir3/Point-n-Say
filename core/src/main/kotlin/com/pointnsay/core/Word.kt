package com.pointnsay.core

/** Word packs in unlock order (PRD section 5). */
public enum class Pack(public val title: String) {
    KITCHEN("Kitchen"),
    BEDROOM("Bedroom"),
    LIVING_ROOM("Living room"),
    SCHOOL("School"),
    GARDEN("Garden"),
}

/** Which language the player is learning. */
public enum class Direction {
    LEARN_URDU,
    LEARN_ENGLISH,
}

/**
 * One learnable object.
 *
 * [labels] are the recognizer label strings that count as this word. They are candidates until the
 * Lab (Phase 0 validation) confirms them on real devices.
 */
public data class Word(
    val id: String,
    val en: String,
    val ur: String,
    val urRoman: String,
    val pack: Pack,
    val tier: Int,
    val labels: Set<String>,
) {
    /** The word the player is learning, in the target language. */
    public fun target(direction: Direction): String = if (direction == Direction.LEARN_URDU) ur else en

    /** The word the player already knows, shown as a bridge. */
    public fun known(direction: Direction): String = if (direction == Direction.LEARN_URDU) en else ur

    /** Roman transliteration, only meaningful when learning Urdu. */
    public fun roman(direction: Direction): String? = if (direction == Direction.LEARN_URDU) urRoman else null
}
