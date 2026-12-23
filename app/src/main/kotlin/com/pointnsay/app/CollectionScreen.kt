package com.pointnsay.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pointnsay.core.Pack
import com.pointnsay.core.Word
import com.pointnsay.core.WordList

/** Sticker book: every word found, grouped by pack. Packs open when the previous one is 70% found. */
@Composable
fun CollectionScreen(
    state: AppState,
    onBack: () -> Unit,
) {
    val found = state.foundIds
    val unlocked = state.unlockedPacks()
    ScreenFrame("My words", onBack) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Pack.entries.forEach { pack ->
                val words = WordList.inPack(pack)
                val open = pack in unlocked
                item(key = "pack-${pack.name}", span = { GridItemSpan(maxLineSpan) }) {
                    PackHeader(pack, words.count { it.id in found }, words.size, open)
                }
                items(words, key = { it.id }) { word -> WordTile(word, state, word.id in found, open) }
            }
        }
    }
}

@Composable
private fun PackHeader(
    pack: Pack,
    found: Int,
    total: Int,
    open: Boolean,
) {
    Column(Modifier.padding(top = 8.dp)) {
        Text("${pack.title}  $found/$total", color = Pal.ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
        if (!open) Text("Find most words in the pack before this one to open it", color = Pal.muted, fontSize = 13.sp)
    }
}

@Composable
private fun WordTile(
    word: Word,
    state: AppState,
    found: Boolean,
    open: Boolean,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .alpha(if (open) 1f else 0.4f)
            .clip(shape)
            .background(if (found) Pal.sun else Pal.white)
            .border(3.dp, Pal.ink, shape)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            if (found) word.target(state.direction) else "?",
            color = Pal.ink,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
        )
        Text(if (found) word.known(state.direction) else " ", color = Pal.ink, fontSize = 13.sp)
    }
}
