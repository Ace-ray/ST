package com.sillytavern.android.vn.domain.model

data class Background(
    val id: Long = 0,
    val name: String,
    val imageUrl: String,
    val transition: BackgroundTransition = BackgroundTransition.FADE
)

enum class BackgroundTransition {
    FADE, CUT, SLIDE_LEFT, SLIDE_RIGHT
}
