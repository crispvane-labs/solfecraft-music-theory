package au.curatedtech.musictheorymaster.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily

/**
 * Offline SMuFL (Standard Music Font Layout) typography helper backed by bundled
 * Steinberg Bravura & BravuraText (SIL OFL 1.1) inside app/src/main/assets/fonts/.
 */
object SmuflMusicTypography {
    const val BRAVURA_ASSET_PATH = "fonts/Bravura.otf"
    const val BRAVURA_TEXT_ASSET_PATH = "fonts/BravuraText.otf"

    // Canonical SMuFL Unicode Private Use Area codepoints
    const val G_CLEF = "\uE050"
    const val F_CLEF = "\uE062"
    const val C_CLEF = "\uE05C"
    const val ACCIDENTAL_SHARP = "\uE262"
    const val ACCIDENTAL_FLAT = "\uE260"
    const val ACCIDENTAL_NATURAL = "\uE261"
    const val DYNAMIC_PIANO = "\uE520"
    const val DYNAMIC_MEZZO = "\uE521"
    const val DYNAMIC_FORTE = "\uE522"

    fun sampleGlyphStrip(): String =
        "$G_CLEF $F_CLEF $C_CLEF  $ACCIDENTAL_SHARP$ACCIDENTAL_FLAT$ACCIDENTAL_NATURAL  $DYNAMIC_PIANO$DYNAMIC_MEZZO$DYNAMIC_FORTE"

    fun loadFontFamilyOrDefault(context: Context, assetPath: String = BRAVURA_TEXT_ASSET_PATH): FontFamily =
        runCatching {
            val tf = Typeface.createFromAsset(context.assets, assetPath)
            FontFamily(tf)
        }.getOrDefault(FontFamily.Default)
}

@Composable
fun rememberBravuraTextFontFamily(): FontFamily {
    val context = LocalContext.current
    return remember(context) {
        SmuflMusicTypography.loadFontFamilyOrDefault(context, SmuflMusicTypography.BRAVURA_TEXT_ASSET_PATH)
    }
}
