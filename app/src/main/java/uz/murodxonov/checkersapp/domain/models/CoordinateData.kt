package uz.murodxonov.checkersapp.domain.models

data class CoordinateData(
    val from:Pair<Int,Int> = Pair(-2,-2),
    val to:Pair<Int,Int> = Pair(-2,-2)
)