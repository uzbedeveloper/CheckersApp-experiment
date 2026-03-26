package uz.murodxonov.checkersapp.presentation.screens.game

import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import by.kirich1409.viewbindingdelegate.viewBinding
import uz.murodxonov.checkersapp.R
import uz.murodxonov.checkersapp.databinding.FragmentGameBinding
import uz.murodxonov.checkersapp.domain.models.CoordinateData
import uz.murodxonov.checkersapp.domain.models.Piece
import uz.murodxonov.checkersapp.domain.repository.GameData

class GameScreen : Fragment(R.layout.fragment_game) {

    private val binding: FragmentGameBinding by viewBinding(FragmentGameBinding::bind)
    private lateinit var highlightedView: ImageView
    private var move = CoordinateData()
    private var PLAYER_TURN = Piece.WHITE

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        drawBoard()
        drawPieces()

        binding.gameCode.text = "Game code: ${GameData.gameCode}"
    }

    fun drawBoard() {
        binding.gameBox.removeAllViews()

        for (i in 0 until 8) {
            val row = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_row, binding.gameBox, false) as LinearLayout

            for (j in 0 until 8) {
                val btn =
                    LayoutInflater.from(requireContext())
                        .inflate(R.layout.item_piece, row, false) as ImageView

                val isCurrentBlackPieceBg = (i + j) % 2 != 0

                if (isCurrentBlackPieceBg) {
                    btn.setBackgroundResource(R.color.black)
                } else {
                    btn.setBackgroundResource(R.color.white)
                }

                row.addView(btn)
            }
            binding.gameBox.addView(row)
        }
    }

    fun drawPieces() {

        if (PLAYER_TURN == Piece.WHITE) {
            binding.myTurn.visibility = View.VISIBLE
            binding.opponentTurn.visibility = View.INVISIBLE
        } else if (PLAYER_TURN == Piece.BLACK) {
            binding.myTurn.visibility = View.INVISIBLE
            binding.opponentTurn.visibility = View.VISIBLE
        }

        for (i in 0 until 8) {

            val itemRow = binding.gameBox.getChildAt(i) as LinearLayout

            for (j in 0 until 8) {

                val isCurrentBlackPieceBg = (i + j) % 2 != 0

                val itemPiece = itemRow.getChildAt(j) as ImageView

                itemPiece.setOnClickListener {
                    if (isCurrentBlackPieceBg) {

                        val item = GameData.chessBoard[i][j]

                        if (item != GameData.EMPTY_BLOCK ||
                            item != GameData.EMPTY ||
                            item != GameData.EMPTY_SELECTED ||
                            item != GameData.EMPTY_UNSELECTED
                        ) {
                            if ((item == GameData.WHITE || item == GameData.WHITE_UNSELECTED) && PLAYER_TURN == Piece.WHITE) {
                                enableSelectedPosition(itemPiece, i, j, GameData.WHITE_SELECTED)
                            } else {
                                showError(itemPiece)
                            }
                            if ((item == GameData.BLACK || item == GameData.BLACK_UNSELECTED) && PLAYER_TURN == Piece.BLACK) {
                                enableSelectedPosition(itemPiece, i, j, GameData.BLACK_SELECTED)
                            } else {
//                                showError(itemPiece)
                            }

                            if (move.component1().component1() == -2 || move.component1()
                                    .component2() == -2
                            ) {
                                move = move.copy(from = Pair(i, j))
                            } else if (move.component2().component1() == -2 || move.component2()
                                    .component2() == -2
                            ) {
                                move = move.copy(to = Pair(i, j))
                                swapPiece(move)
                            }
//                            if (item == GameData.EMPTY || item == GameData.EMPTY_SELECTED) {
//                                enableSelectedPosition(itemPiece, i, j, GameData.EMPTY_SELECTED)
//                            }
                        }
                    }
                }

                when (GameData.chessBoard[i][j]) {
                    GameData.EMPTY_BLOCK -> {

                    }

                    GameData.EMPTY -> {
                        itemPiece.setImageResource(R.drawable.rectangle_piece_unpressed)
                        itemPiece.foreground =
                            ContextCompat.getDrawable(
                                requireContext(),
                                R.drawable.rectangle_piece_unpressed
                            )
                    }

                    GameData.BLACK -> {
                        itemPiece.setImageResource(R.drawable.black)
                    }

                    GameData.WHITE -> {
                        itemPiece.setImageResource(R.drawable.white)
                    }

                    GameData.WHITE_SELECTED -> {
                        itemPiece.setImageResource(R.drawable.white)
                        itemPiece.foreground =
                            ContextCompat.getDrawable(requireContext(), R.drawable.rectangle_piece)
                    }

                    GameData.WHITE_UNSELECTED -> {
                        itemPiece.setImageResource(R.drawable.white)
                        itemPiece.foreground = ContextCompat.getDrawable(
                            requireContext(),
                            R.drawable.rectangle_piece_unpressed
                        )
                    }

                    GameData.BLACK_SELECTED -> {
                        itemPiece.setImageResource(R.drawable.black)
                        itemPiece.foreground =
                            ContextCompat.getDrawable(requireContext(), R.drawable.rectangle_piece)
                    }

                    GameData.BLACK_UNSELECTED -> {
                        itemPiece.setImageResource(R.drawable.black)
                        itemPiece.foreground = ContextCompat.getDrawable(
                            requireContext(),
                            R.drawable.rectangle_piece_unpressed
                        )
                    }

                    GameData.EMPTY_SELECTED -> {
                        itemPiece.foreground =
                            ContextCompat.getDrawable(requireContext(), R.drawable.rectangle_piece)
                    }

                    GameData.EMPTY_UNSELECTED -> {
                        itemPiece.foreground =
                            ContextCompat.getDrawable(
                                requireContext(),
                                R.drawable.rectangle_piece_unpressed
                            )
                    }

                    GameData.WHITE_UNDER_ATTACK -> {
                        itemPiece.foreground =
                            ContextCompat.getDrawable(
                                requireContext(),
                                R.drawable.rectangle_piece_eliminate
                            )
                    }

                    GameData.BLACK_UNDER_ATTACK -> {
                        itemPiece.foreground =
                            ContextCompat.getDrawable(
                                requireContext(),
                                R.drawable.rectangle_piece_eliminate
                            )
                    }

                    GameData.ERROR_MOVE -> {
                        itemPiece.foreground =
                            ContextCompat.getDrawable(
                                requireContext(),
                                R.drawable.rectangle_piece_red
                            )

                        Handler().postDelayed({
                            itemPiece.foreground =
                                ContextCompat.getDrawable(
                                    requireContext(),
                                    R.drawable.rectangle_piece_unpressed
                                )
                        }, 300)
                    }
                }
            }
        }
    }

    private fun showError(itemPiece: ImageView) {
        itemPiece.foreground =
            ContextCompat.getDrawable(
                requireContext(),
                R.drawable.rectangle_piece_red
            )

        Handler().postDelayed({
            itemPiece.foreground =
                ContextCompat.getDrawable(
                    requireContext(),
                    R.drawable.rectangle_piece_unpressed
                )
        }, 300)
    }

    private fun swapPiece(move: CoordinateData) {

        val current = GameData.chessBoard

        val fromX = move.component1().component1()
        val fromY = move.component1().component2()
        val toX = move.component2().component1()
        val toY = move.component2().component2()

        if (fromX == toX && fromY == toY) {
            disableHighlight()
            this.move = CoordinateData()
            drawPieces()
            return
        }

//        Log.d("TTT","-----------------" +
//                "\n data = PLAYER = $PLAYER_TURN" +
//                "\n (current[$fromX][$fromY] == GameData.WHITE || current[$fromX][$fromY] == GameData.WHITE_UNSELECTED) = ${(current[fromX][fromY] == GameData.WHITE || current[fromX][fromY] == GameData.WHITE_UNSELECTED)}" +
//                "\n (current[$toX][$toY] == GameData.WHITE || current[$toX][$toY] == GameData.WHITE_UNSELECTED)) = ${(current[toX][toY] == GameData.WHITE || current[toX][toY] == GameData.WHITE_UNSELECTED)}" +
//                "\n IF BLACK -------------------------" +
//                "\n (current[$fromX][$fromY] == GameData.BLACK || current[$fromX][$fromY] == GameData.BLACK_UNSELECTED) = ${(current[fromX][fromY] == GameData.BLACK || current[fromX][fromY] == GameData.BLACK_UNSELECTED)}" +
//                "\n (current[$toX][$toY] == GameData.BLACK || current[$toX][$toY] == GameData.BLACK_UNSELECTED) = ${(current[toX][toY] == GameData.BLACK || current[toX][toY] == GameData.BLACK_UNSELECTED)}")
//
//        if (PLAYER_TURN == Piece.WHITE && ((current[fromX][fromY] == GameData.WHITE || current[fromX][fromY] == GameData.WHITE_UNSELECTED) && (current[toX][toY] == GameData.WHITE || current[toX][toY] == GameData.WHITE_UNSELECTED))) {
//            disableHighlight()
//            this.move = CoordinateData()
//            drawPieces()
//            return
//        }
//        if (PLAYER_TURN == Piece.BLACK && ((current[fromX][fromY] == GameData.BLACK || current[fromX][fromY] == GameData.BLACK_UNSELECTED) && (current[toX][toY] == GameData.BLACK || current[toX][toY] == GameData.BLACK_UNSELECTED))) {
//            disableHighlight()
//            this.move = CoordinateData()
//            drawPieces()
//            return
//        }

        if (current[toX][toY] != GameData.EMPTY_SELECTED) {
//            GameData.chessBoard[toX][toY] = GameData.ERROR_MOVE
//            requireActivity().showNotification("Noto'g'ri yurdingiz!", NotificationType.ERROR)
            disableHighlight()
            this.move = CoordinateData()
            drawPieces()
            return
        }

        val temp = GameData.chessBoard[fromX][fromY]

        GameData.chessBoard[toX][toY] = temp

        GameData.chessBoard[fromX][fromY] = GameData.EMPTY

        Log.d("TTT", "swapPiece: FROM ${GameData.chessBoard[fromX][fromY]}")
        Log.d("TTT", "swapPiece: TO ${GameData.chessBoard[toX][toY]}")
        Log.d("TTT", "FROM_X = $fromX")
        Log.d("TTT", "FROM_Y = $fromY")
        Log.d("TTT", "TO_X = $toX")
        Log.d("TTT", "TO_Y = $toY")

        disableHighlight()
        this.move = CoordinateData()
        PLAYER_TURN = if (PLAYER_TURN == Piece.WHITE) Piece.BLACK else Piece.WHITE
        drawPieces()
    }

    private fun disableHighlight() {
        val current = GameData.chessBoard

        for (i in 0 until 8) {
            for (j in 0 until 8) {
                if (current[i][j] == GameData.WHITE_SELECTED) {
                    GameData.chessBoard[i][j] = GameData.WHITE_UNSELECTED
                }
                if (current[i][j] == GameData.BLACK_SELECTED) {
                    GameData.chessBoard[i][j] = GameData.BLACK_UNSELECTED
                }
                if (current[i][j] == GameData.EMPTY_SELECTED) {
                    GameData.chessBoard[i][j] = GameData.EMPTY_UNSELECTED
                }
                if (current[i][j] == GameData.WHITE_UNDER_ATTACK) {
                    GameData.chessBoard[i][j] = GameData.WHITE_UNSELECTED
                }
                if (current[i][j] == GameData.BLACK_UNDER_ATTACK) {
                    GameData.chessBoard[i][j] = GameData.BLACK_UNSELECTED
                }
                if (current[i][j] == GameData.ERROR_MOVE) {
                    GameData.chessBoard[i][j] = GameData.EMPTY_UNSELECTED
                }
            }
        }
    }

    private fun enableSelectedPosition(itemPiece: ImageView, row: Int, cell: Int, state: Int) {
        val current = GameData.chessBoard
        val currentTag = state

        val position = (row * 8) + cell

        var foundTopLeftEnemyWhite = false
        var foundTopRightEnemyWhite = false
        var foundBottomLeftEnemyWhite = false
        var foundBottomRightEnemyWhite = false

        var foundTopLeftEnemyBlack = false
        var foundTopRightEnemyBlack = false
        var foundBottomLeftEnemyBlack = false
        var foundBottomRightEnemyBlack = false

        disableHighlight()

        for (i in 0 until 8) {
            for (j in 0 until 8) {
                //diagonal yurish
                if (row + 1 == i || row - 1 == i) {
                    if (cell + 1 == j || cell - 1 == j) {
                        if (GameData.chessBoard[i][j] == GameData.EMPTY) {
                            GameData.chessBoard[i][j] = GameData.EMPTY_SELECTED
                        }
                        if (GameData.chessBoard[i][j] == GameData.EMPTY_UNSELECTED) {
                            GameData.chessBoard[i][j] = GameData.EMPTY_SELECTED
                        }
                        /* Log.d(
                             "TTT", "" +
                                     "------------------------------------------------------" +
                                     "\nmy data: " +
                                     "\nposition = $position" +
                                     "\nrow=$row" +
                                     "\ni = $i" +
                                     "\nj = $j" +
                                     "\nrow+1 == i = ${(row + 1 == i)}" +
                                     "\ncell = $cell" +
                                     "\ncell+1==j = ${cell + 1 == j}" +
                                     "\n"
                         )*/
                    }
                }

                if (row - 1 == i && cell - 1 == j) {
                    //top left
                    Log.d("TTT", "sides top left = [$i][$j]=${GameData.chessBoard[i][j]}")

                    val getTopLeft = GameData.chessBoard[i][j]
                    if (getTopLeft == GameData.BLACK || getTopLeft == GameData.BLACK_UNSELECTED || getTopLeft == GameData.BLACK_SELECTED
                        || getTopLeft == GameData.BLACK_UNDER_ATTACK
                    ) {
                        foundTopLeftEnemyWhite = true
                        Log.d(
                            "TTT",
                            "TOPILDI TOP LEFT TOP LEFT ----------- $foundTopLeftEnemyWhite"
                        )
                    }
                }
                if (foundTopLeftEnemyWhite && row - 2 == i - 1 && cell - 2 == j - 1 && ((row - 2) > 0) && ((cell - 2) > 0) && (i - 1 > -1) && (j - 1 > -1)) {

                    Log.d(
                        "TTT",
                        "foundTopLeftEnemyWhite && row - 2 == i-1 && cell -2 == j-1 = ${foundTopLeftEnemyWhite} row=${row - 2}| ${i - 1}| && cell=${cell - 2} == j=${j - 1}}"
                    )

                    if (GameData.chessBoard[i - 1][j - 1] == GameData.EMPTY || GameData.chessBoard[i - 1][j - 1] == GameData.EMPTY_UNSELECTED) {
                        GameData.chessBoard[i - 1][j - 1] = GameData.EMPTY_SELECTED
                        foundTopLeftEnemyWhite = false
                    }

                }

                if (row - 1 == i && cell + 1 == j) {
                    //top right
                    Log.d("TTT", "sides top right = [$i][$j]=${GameData.chessBoard[i][j]}")

                    val getTopRight = GameData.chessBoard[i][j]
                    if (getTopRight == GameData.BLACK || getTopRight == GameData.BLACK_UNSELECTED || getTopRight == GameData.BLACK_SELECTED
                        || getTopRight == GameData.BLACK_UNDER_ATTACK
                    ) {
                        foundTopRightEnemyWhite = true
                        Log.d(
                            "TTT",
                            "TOPILDI TOP RIGHT TOP RIGHT ----------- $foundTopRightEnemyWhite"
                        )
                    }
                }
                if (foundTopRightEnemyWhite && row - 2 == i - 1 && cell + 2 == j - 1 && ((row - 2) > 0) && ((cell + 2) < 9) && (i + 1 < 9) && (j + 1 < 9)) {

                    Log.d(
                        "TTT",
                        "foundTopLeftEnemyWhite && row - 2 == i-1 && cell -2 == j-1 = ${foundTopRightEnemyWhite} row=${row + 2}| ${i + 1}| && cell=${cell + 2} == j=${j + 1}}"
                    )

                    if (GameData.chessBoard[i - 1][j - 1] == GameData.EMPTY || GameData.chessBoard[i - 1][j - 1] == GameData.EMPTY_UNSELECTED) {
                        GameData.chessBoard[i - 1][j - 1] = GameData.EMPTY_SELECTED
                        foundTopRightEnemyWhite = false
                    }

                }
                if (row + 1 == i && cell - 1 == j) {
                    //bottom left
                    Log.d("TTT", "sides bottom left = [$i][$j]=${GameData.chessBoard[i][j]}")

                    val getBottomLeft = GameData.chessBoard[i][j]
                    if (getBottomLeft == GameData.BLACK || getBottomLeft == GameData.BLACK_UNSELECTED || getBottomLeft == GameData.BLACK_SELECTED
                        || getBottomLeft == GameData.BLACK_UNDER_ATTACK
                    ) {
                        foundBottomLeftEnemyWhite = true
                        Log.d(
                            "TTT",
                            "TOPILDI BOTTOM LEFT BOTTOM LEFT ----------- $foundBottomLeftEnemyWhite"
                        )
                    }
                }
                if (row + 1 == i && cell + 1 == j) {
                    //bottom right
                    Log.d("TTT", "sides bottom right = [$i][$j]=${GameData.chessBoard[i][j]}")

                    val getBottomRight = GameData.chessBoard[i][j]
                    if (getBottomRight == GameData.BLACK || getBottomRight == GameData.BLACK_UNSELECTED || getBottomRight == GameData.BLACK_SELECTED
                        || getBottomRight == GameData.BLACK_UNDER_ATTACK
                    ) {
                        foundBottomRightEnemyWhite = true
                        Log.d(
                            "TTT",
                            "TOPILDI BOTTOM RIGHT BOTTOM RIGHT ----------- $foundBottomRightEnemyWhite"
                        )
                    }
                }

                //oshib otishga check
                if (row + 1 == i || row - 1 == i) { // y oqida
                    if (cell + 1 == j || cell - 1 == j) {// x oqida
                        //to'rt diagonal tomondan biri
                        if (PLAYER_TURN == Piece.BLACK) {
                            if (GameData.chessBoard[i][j] == GameData.WHITE ||
                                GameData.chessBoard[i][j] == GameData.WHITE_UNSELECTED ||
                                GameData.chessBoard[i][j] == GameData.WHITE_SELECTED
                            ) {
                                GameData.chessBoard[i][j] = GameData.WHITE_UNDER_ATTACK
                            }
                        }
                        if (PLAYER_TURN == Piece.WHITE) {
                            if (GameData.chessBoard[i][j] == GameData.BLACK ||
                                GameData.chessBoard[i][j] == GameData.BLACK_UNSELECTED ||
                                GameData.chessBoard[i][j] == GameData.BLACK_SELECTED
                            ) {
                                GameData.chessBoard[i][j] = GameData.BLACK_UNDER_ATTACK
                            }
                        }


                    }
                }
            }
        }

        GameData.chessBoard[row][cell] = state

        Log.d("TTT", "--------------------------------------------------------------------------")
        Log.d("TTT", "enableSelectedPosition: ${GameData.chessBoard[0].contentDeepToString()}")
        Log.d("TTT", "enableSelectedPosition: ${GameData.chessBoard[1].contentDeepToString()}")
        Log.d("TTT", "enableSelectedPosition: ${GameData.chessBoard[2].contentDeepToString()}")
        Log.d("TTT", "enableSelectedPosition: ${GameData.chessBoard[3].contentDeepToString()}")
        Log.d("TTT", "enableSelectedPosition: ${GameData.chessBoard[4].contentDeepToString()}")
        Log.d("TTT", "enableSelectedPosition: ${GameData.chessBoard[5].contentDeepToString()}")
        Log.d("TTT", "enableSelectedPosition: ${GameData.chessBoard[6].contentDeepToString()}")
        Log.d("TTT", "enableSelectedPosition: ${GameData.chessBoard[7].contentDeepToString()}")

        drawPieces()
    }

    /*fun refreshBoard() {
        for (i in 0 until 8){

            val itemRow = binding.gameBox.getChildAt(i) as LinearLayout

            for (j in 0 until 8){

                val itemPiece = itemRow.getChildAt(j) as ImageView

                val data = itemPiece.getTag(R.string.donachaKey) as CheckerPiece

                if (data.isHighlighted){
                    itemPiece.foreground =
                        ContextCompat.getDrawable(requireContext(), R.drawable.rectangle_piece)
                }else{
                    itemPiece.foreground =
                        ContextCompat.getDrawable(requireContext(), R.drawable.rectangle_piece_unpressed)
                }

            }
        }
    }*/

    /*fun drawMyBoard() {
        binding.gameBox.removeAllViews()

        for (i in 0 until 8) {
            val row = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_row, binding.gameBox, false) as LinearLayout

            val setWhite = i > 4
            val setBlack = i < 3

            for (j in 0 until 8) {
                val btn =
                    LayoutInflater.from(requireContext())
                        .inflate(R.layout.item_piece, row, false) as ImageView

                val isCurrentBlackPieceBg = (i + j) % 2 != 0

                if (isCurrentBlackPieceBg) {
                    btn.setBackgroundResource(R.color.black)
                    if (setWhite) {
                        btn.setImageResource(R.drawable.white)
                    } else if (setBlack) {
                        btn.setImageResource(R.drawable.black)
                    }
                } else {
                    btn.setBackgroundResource(R.color.white)
                }

                val isClickable = setBlack || setWhite
                btn.setTag(R.string.donachaKey, CheckerPiece(false, setBlack, isClickable,false))

                if (isClickable && isCurrentBlackPieceBg) {
                    btn.setOnClickListener {
                        val currentTag = it.getTag(R.string.donachaKey) as CheckerPiece
                        btn.foreground = ContextCompat.getDrawable(
                            requireContext(),
                            R.drawable.rectangle_piece
                        )
                        if (!currentTag.isHighlighted) highlightedView = it as ImageView
                        btn.setTag(
                            R.string.donachaKey,
                            CheckerPiece(currentTag.isSelected, (i + j) % 2 != 0,isClickable, true)
                        )
                        refreshBoard()
                    }
                }

                row.addView(btn)
            }
            binding.gameBox.addView(row)
        }
    }*/
}
