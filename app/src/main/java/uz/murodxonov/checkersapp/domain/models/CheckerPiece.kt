package uz.murodxonov.checkersapp.domain.models

data class CheckerPiece(
    val isSelected: Boolean = false,
    val isBlack: Boolean,
    val isClickable:Boolean = false,
    val isHighlighted:Boolean = false
)