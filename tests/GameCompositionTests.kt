import kotlin.random.Random

fun main() {
    val random = Random(690)
    repeat(500) {
        val count = random.nextInt(0, 5)
        val graphs = List(count) {
            val n = random.nextInt(1, 7)
            List(n) { s -> (0 until s).filter { random.nextBoolean() } }
        }
        val start = graphs.map { it.lastIndex }
        val memo = HashMap<List<Int>, Boolean>()
        fun win(state: List<Int>): Boolean = memo.getOrPut(state) {
            state.indices.any { i ->
                graphs[i][state[i]].any { next ->
                    !win(state.toMutableList().also { it[i] = next })
                }
            }
        }
        val game = composeGames {
            for (g in graphs) finite(g.size, g.lastIndex) { g[it] }
        }
        check(game.winning == win(start))
        if (game.winning) {
            val move = game.winningMove() ?: error("Winning game must have a move")
            check(move.nextState.toInt() in graphs[move.component][start[move.component]])
            check(!win(start.toMutableList().also { it[move.component] = move.nextState.toInt() }))
        } else check(game.winningMove() == null)
    }
    val mixed = composeGames {
        nim(Long.MAX_VALUE)
        finite(2, 1) { if (it == 1) listOf(0) else emptyList() }
    }
    check(mixed.grundy == (Long.MAX_VALUE xor 1L))
    check(mixed.winningMove() == GameComposition.Move(0, 1L))
    check(!composeGames { nim(7); nim(7) }.winning)
    check(runCatching { composeGames { nim(-1) } }.exceptionOrNull() is IllegalArgumentException)
    check(runCatching { composeGames { finite(1, 0) { listOf(0) } } }.exceptionOrNull() is IllegalArgumentException)
    check(runCatching { composeGames { finite(1, 1) { emptyList() } } }.exceptionOrNull() is IllegalArgumentException)
    val n = 100000
    val chain = composeGames {
        finite(n, n - 1) { if (it == 0) emptyList() else listOf(it - 1) }
    }
    check(chain.grundy == 1L)
    check(chain.winningMove() == GameComposition.Move(0, (n - 2).toLong()))
    println("Game composition tests passed")
}
