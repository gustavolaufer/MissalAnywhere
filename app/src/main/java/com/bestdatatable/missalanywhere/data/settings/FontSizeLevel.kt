package com.bestdatatable.missalanywhere.data.settings

import com.bestdatatable.missalanywhere.R

/** A user-chosen reading text size, applied on top of the system font scale. */
enum class FontSizeLevel(val scale: Float, val contentDescriptionRes: Int) {
    SMALL(0.85f, R.string.font_size_small),
    MEDIUM(1.0f, R.string.font_size_medium),
    LARGE(1.15f, R.string.font_size_large),
    EXTRA_LARGE(1.3f, R.string.font_size_extra_large)
}
