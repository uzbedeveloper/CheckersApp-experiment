package uz.murodxonov.checkersapp.domain.models

import uz.murodxonov.checkersapp.domain.repository.MyData

data class GameCollection(
    val whitePlayer:String,
    val blackPlayer:String,
    val gameID:String,
    val gameName:String,
    val status:String,
    val gameData: MyData
)