fun main() {
    val game = composeGames {
        nim(5)
        finite(2, 1) { if (it == 1) listOf(0) else emptyList() }
    }
    check(game.grundy == 4L)
    check(game.winningMove() == GameComposition.Move(0, 1L))
}
