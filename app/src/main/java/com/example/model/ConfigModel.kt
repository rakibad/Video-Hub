package com.example.model

data class ButtonItem(
    val title: String,
    val imageUrl: String,
    val actionUrl: String
)

data class AppConfig(
    val buttons: List<ButtonItem> = emptyList(),
    val noticeText: String? = null,
    val showAds: Boolean = true,
    val customAdImageUrl: String? = null,
    val customAdTargetUrl: String? = null
)
