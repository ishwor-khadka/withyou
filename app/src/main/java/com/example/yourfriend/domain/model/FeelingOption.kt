package com.example.yourfriend.domain.model

data class FeelingOption(
    val id: String,
    val label: String,
    val emoji: String,
    val colorHex: Long
)

val DefaultFeelingOptions = listOf(
    FeelingOption(id = "ecstatic", label = "Ecstatic", emoji = "🤩", colorHex = 0xFFFFD93D),
    FeelingOption(id = "happy", label = "Happy", emoji = "😊", colorHex = 0xFFFFA6F6),
    FeelingOption(id = "grateful", label = "Grateful", emoji = "🥰", colorHex = 0xFFFFB5E8),
    FeelingOption(id = "excited", label = "Excited", emoji = "🤗", colorHex = 0xFFFF9CEE),
    FeelingOption(id = "calm", label = "Calm", emoji = "😌", colorHex = 0xFFC4B5FD),
    FeelingOption(id = "relaxed", label = "Relaxed", emoji = "😴", colorHex = 0xFFA5B4FC),
    FeelingOption(id = "thoughtful", label = "Thoughtful", emoji = "🤔", colorHex = 0xFF93C5FD),
    FeelingOption(id = "neutral", label = "Neutral", emoji = "😐", colorHex = 0xFFD1D5DB),
    FeelingOption(id = "tired", label = "Tired", emoji = "😮‍💨", colorHex = 0xFFBFDBFE),
    FeelingOption(id = "anxious", label = "Anxious", emoji = "😰", colorHex = 0xFFFDE68A),
    FeelingOption(id = "sad", label = "Sad", emoji = "😢", colorHex = 0xFF93C5FD),
    FeelingOption(id = "frustrated", label = "Frustrated", emoji = "😤", colorHex = 0xFFFDBA74),
    FeelingOption(id = "angry", label = "Angry", emoji = "😠", colorHex = 0xFFFCA5A5),
    FeelingOption(id = "overwhelmed", label = "Overwhelmed", emoji = "😵", colorHex = 0xFFC7D2FE),
    FeelingOption(id = "lonely", label = "Lonely", emoji = "🥺", colorHex = 0xFFBAE6FD)
)
