package com.pointnsay.core

/**
 * Starter word list for the prototype.
 *
 * Urdu terms and transliterations are UNREVIEWED: a native speaker must check every entry before
 * release (PRD section 5). Recognizer labels are candidates, to be confirmed by the Lab.
 */
public object WordList {
    public val ALL: List<Word> =
        listOf(
            w("cup", "cup", "پیالی", "pyali", Pack.KITCHEN, 1, "Cup", "Coffee cup", "Mug"),
            w("bottle", "bottle", "بوتل", "botal", Pack.KITCHEN, 1, "Bottle", "Water bottle"),
            w("spoon", "spoon", "چمچ", "chamach", Pack.KITCHEN, 1, "Spoon"),
            w("fork", "fork", "کانٹا", "kaanta", Pack.KITCHEN, 2, "Fork"),
            w("plate", "plate", "پلیٹ", "plate", Pack.KITCHEN, 1, "Plate", "Dishware"),
            w("bowl", "bowl", "کٹورا", "katora", Pack.KITCHEN, 2, "Bowl"),
            w("apple", "apple", "سیب", "seb", Pack.KITCHEN, 1, "Apple"),
            w("banana", "banana", "کیلا", "kela", Pack.KITCHEN, 1, "Banana"),
            w("orange", "orange", "مالٹا", "malta", Pack.KITCHEN, 2, "Orange", "Citrus"),
            w("tomato", "tomato", "ٹماٹر", "tamatar", Pack.KITCHEN, 2, "Tomato"),
            w("bread", "bread", "ڈبل روٹی", "double roti", Pack.KITCHEN, 2, "Bread"),
            w("bed", "bed", "پلنگ", "palang", Pack.BEDROOM, 1, "Bed"),
            w("pillow", "pillow", "تکیہ", "takiya", Pack.BEDROOM, 1, "Pillow", "Cushion"),
            w("clock", "clock", "گھڑی", "ghari", Pack.BEDROOM, 2, "Clock", "Alarm clock"),
            w("lamp", "lamp", "لیمپ", "lamp", Pack.BEDROOM, 2, "Lamp"),
            w("shoe", "shoe", "جوتا", "joota", Pack.BEDROOM, 1, "Shoe", "Sneakers", "Footwear"),
            w("bag", "bag", "بیگ", "bag", Pack.BEDROOM, 1, "Bag", "Backpack", "Handbag"),
            w("towel", "towel", "تولیہ", "tauliya", Pack.BEDROOM, 3, "Towel"),
            w("glasses", "glasses", "عینک", "aynak", Pack.BEDROOM, 3, "Glasses", "Eyewear"),
            w("toy", "toy", "کھلونا", "khilona", Pack.BEDROOM, 1, "Toy", "Stuffed toy", "Teddy bear"),
            w("mirror", "mirror", "آئینہ", "aaina", Pack.BEDROOM, 3, "Mirror"),
            w("chair", "chair", "کرسی", "kursi", Pack.LIVING_ROOM, 1, "Chair"),
            w("table", "table", "میز", "mez", Pack.LIVING_ROOM, 1, "Table", "Coffee table"),
            w("sofa", "sofa", "صوفہ", "sofa", Pack.LIVING_ROOM, 2, "Couch", "Sofa"),
            w("television", "television", "ٹی وی", "TV", Pack.LIVING_ROOM, 2, "Television"),
            w("phone", "phone", "فون", "phone", Pack.LIVING_ROOM, 2, "Mobile phone", "Telephone"),
            w("laptop", "laptop", "لیپ ٹاپ", "laptop", Pack.LIVING_ROOM, 2, "Laptop"),
            w("door", "door", "دروازہ", "darwaza", Pack.LIVING_ROOM, 1, "Door"),
            w("window", "window", "کھڑکی", "khirki", Pack.LIVING_ROOM, 2, "Window"),
            w("fan", "fan", "پنکھا", "pankha", Pack.LIVING_ROOM, 3, "Fan"),
            w("remote", "remote", "ریموٹ", "remote", Pack.LIVING_ROOM, 3, "Remote control"),
            w("book", "book", "کتاب", "kitaab", Pack.SCHOOL, 1, "Book", "Notebook"),
            w("pen", "pen", "قلم", "qalam", Pack.SCHOOL, 1, "Pen"),
            w("pencil", "pencil", "پنسل", "pencil", Pack.SCHOOL, 1, "Pencil"),
            w("ball", "ball", "گیند", "gend", Pack.SCHOOL, 1, "Ball"),
            w("flower", "flower", "پھول", "phool", Pack.GARDEN, 1, "Flower"),
            w("tree", "tree", "درخت", "darakht", Pack.GARDEN, 1, "Tree"),
            w("plant", "plant", "پودا", "pauda", Pack.GARDEN, 2, "Houseplant", "Plant", "Flowerpot"),
            w("cat", "cat", "بلی", "billi", Pack.GARDEN, 1, "Cat"),
            w("dog", "dog", "کتا", "kutta", Pack.GARDEN, 1, "Dog"),
        )

    public fun byId(id: String): Word? = ALL.firstOrNull { it.id == id }

    public fun inPack(pack: Pack): List<Word> = ALL.filter { it.pack == pack }

    @Suppress("LongParameterList")
    private fun w(
        id: String,
        en: String,
        ur: String,
        roman: String,
        pack: Pack,
        tier: Int,
        vararg labels: String,
    ): Word = Word(id, en, ur, roman, pack, tier, labels.toSet())
}
