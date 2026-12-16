package com.example.shouzhang.ui

import android.graphics.Paint
import androidx.core.content.res.ResourcesCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.shouzhang.R
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BundledFontTest {
    @Test
    fun bundledNotoSansScCoversCommonChineseAndKeepsFallbackForRareCharacters() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val typeface = ResourcesCompat.getFont(context, R.font.noto_sans_sc)
        assertTrue("Noto Sans SC must load from res/font", typeface != null)
        val paint = Paint().apply {
            this.typeface = typeface
            textSize = 32f
        }
        // Common UI / GB2312 characters must come from the bundled subset.
        listOf("账", "餐", "饮", "周", "期", "账", "单", "简", "账").forEach { text ->
            assertTrue("expected bundled glyph for $text", paint.hasGlyph(text))
        }
        // A rare character outside the subset relies on the platform fallback.
        assertTrue("expected platform fallback glyph for 龘", paint.hasGlyph("龘"))
    }
}
