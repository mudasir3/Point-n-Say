package com.pointnsay.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pointnsay.core.AgeMode
import com.pointnsay.core.Collection
import com.pointnsay.core.CollectionCodec
import com.pointnsay.core.Direction
import com.pointnsay.core.LabSample
import com.pointnsay.core.Pack

private const val MS_PER_DAY = 86_400_000L

/** Days since the epoch, used as the review clock. */
fun todayEpochDay(): Long = System.currentTimeMillis() / MS_PER_DAY

/** Everything is stored on the device only (PRD section 7): no account, no network. */
class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("point_n_say", Context.MODE_PRIVATE)

    fun ageMode(): AgeMode =
        AgeMode.entries.firstOrNull { it.name == prefs.getString(KEY_MODE, null) } ?: AgeMode.EXPLORER

    fun setAgeMode(mode: AgeMode) = prefs.edit().putString(KEY_MODE, mode.name).apply()

    fun direction(): Direction =
        Direction.entries.firstOrNull {
            it.name == prefs.getString(KEY_DIRECTION, null)
        } ?: Direction.LEARN_URDU

    fun setDirection(direction: Direction) = prefs.edit().putString(KEY_DIRECTION, direction.name).apply()

    fun onboarded(): Boolean = prefs.getBoolean(KEY_ONBOARDED, false)

    fun setOnboarded() = prefs.edit().putBoolean(KEY_ONBOARDED, true).apply()

    fun loadCollection(): Collection = Collection(CollectionCodec.decode(prefs.getString(KEY_FOUND, "").orEmpty()))

    fun saveCollection(collection: Collection) =
        prefs.edit().putString(
            KEY_FOUND,
            CollectionCodec.encode(collection.reviewStates),
        ).apply()

    private companion object {
        const val KEY_MODE = "age_mode"
        const val KEY_DIRECTION = "direction"
        const val KEY_ONBOARDED = "onboarded"
        const val KEY_FOUND = "found"
    }
}

/** UI-facing state shared by all screens. */
class AppState(private val store: ProgressStore) {
    var mode by mutableStateOf(store.ageMode())
        private set
    var direction by mutableStateOf(store.direction())
        private set
    var onboarded by mutableStateOf(store.onboarded())
        private set

    private val collection = store.loadCollection()
    private var version by mutableIntStateOf(0)

    /** Samples captured in the Lab (debug builds only). Kept in memory, shared as CSV. */
    val labSamples = mutableStateListOf<LabSample>()

    val foundIds: Set<String> get() = collection.also { version }.foundIds

    fun unlockedPacks(): Set<Pack> = collection.also { version }.unlockedPacks()

    fun packProgress(pack: Pack): Double = collection.also { version }.packProgress(pack)

    fun markFound(wordId: String) {
        collection.markFound(wordId, todayEpochDay())
        store.saveCollection(collection)
        version++
    }

    fun chooseMode(newMode: AgeMode) {
        mode = newMode
        store.setAgeMode(newMode)
    }

    fun chooseDirection(newDirection: Direction) {
        direction = newDirection
        store.setDirection(newDirection)
    }

    fun finishOnboarding() {
        onboarded = true
        store.setOnboarded()
    }
}
