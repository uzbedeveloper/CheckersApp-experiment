package uz.murodxonov.checkersapp.domain.repository

import java.util.Collections


/*
 toshlar
 0 - bo'sh lekin yurib bo'lmaydi
 1 - bo'sh
 2 - qoraTosh
 3 - oqTosh
 4- tanlangan
* */

object GameData {

    val EMPTY_BLOCK = 0
    val EMPTY = 1
    val BLACK = 2
    val WHITE = 3
    val WHITE_SELECTED = 4
    val WHITE_UNSELECTED = 5
    val BLACK_SELECTED = 6
    val BLACK_UNSELECTED = 7
    val EMPTY_SELECTED = 8
    val EMPTY_UNSELECTED = 9
    val ERROR_MOVE = -1

    //-2 band chunki cordinata default
    val WHITE_UNDER_ATTACK = -3
    val BLACK_UNDER_ATTACK = -4

    var chessBoard = arrayOf(
        arrayOf(0, 2, 0, 2, 0, 2, 0, 2),
        arrayOf(2, 0, 2, 0, 2, 0, 2, 0),
        arrayOf(0, 2, 0, 2, 0, 2, 0, 2),
        arrayOf(1, 0, 1, 0, 1, 0, 1, 0),
        arrayOf(0, 1, 0, 1, 0, 1, 0, 1),
        arrayOf(3, 0, 3, 0, 3, 0, 3, 0),
        arrayOf(0, 3, 0, 3, 0, 3, 0, 3),
        arrayOf(3, 0, 3, 0, 3, 0, 3, 0)
    )

    fun getBoard(): MyData{
       return convertArrayToList(chessBoard)
    }

    fun convertArrayToList(data:Array<Array<Int>>): MyData{
        return MyData(data.map { arrays ->
            InnerList(arrays.toList())
        })
    }

//    fun parseMapOfJson(map: MutableMap<String, InnerList>): Array<Array<Int>> {
//        val values: MutableList<String?> = ArrayList()
//        val list = ArrayList<InnerList>()
//        for (key in map.keys) {
//            val data: InnerList = map[key]!!
//            list.add(data)
//        }
//
//        val returnData: Array<Array<Int>> = arrayOf(
//            arrayOf(0, 2, 0, 2, 0, 2, 0, 2),
//            arrayOf(2, 0, 2, 0, 2, 0, 2, 0),
//            arrayOf(0, 2, 0, 2, 0, 2, 0, 2),
//            arrayOf(1, 0, 1, 0, 1, 0, 1, 0),
//            arrayOf(0, 1, 0, 1, 0, 1, 0, 1),
//            arrayOf(3, 0, 3, 0, 3, 0, 3, 0),
//            arrayOf(0, 3, 0, 3, 0, 3, 0, 3),
//            arrayOf(3, 0, 3, 0, 3, 0, 3, 0)
//        )
//        for ((i,j) in list.withIndex()){
//            returnData[i] = arrayOf(j.values.toArray())
//        }
//        return values
//    }

    fun convertHashMapToList(data: HashMap<String, InnerList>){

    }

    var gameCode = ""
}

data class InnerList(
    val values: List<Int> = emptyList()
)

data class MyData(
    val number: List<InnerList> = emptyList()
)