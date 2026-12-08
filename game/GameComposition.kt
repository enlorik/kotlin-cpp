/**
 * A disjoint sum of finite impartial normal-play components.
 * Each turn changes exactly one component; no moves means a loss.
 * Arbitrary cyclic, partisan and misere games are not supported.
 */
class GameComposition private constructor(private val components: List<Component>) {
    internal class Component(val value: Long, val winningTarget: (Long) -> Long?)
    data class Move(val component: Int, val nextState: Long)

    val grundy: Long = components.fold(0L) { acc, c -> acc xor c.value }
    val winning: Boolean get() = grundy != 0L

    /** O(component count + examined legal moves), excluding component preprocessing. */
    fun winningMove(): Move? {
        if (!winning) return null
        for ((i, c) in components.withIndex()) {
            val target = c.value xor grundy
            if (target >= c.value) continue
            val next = c.winningTarget(target)
            if (next != null) return Move(i, next)
        }
        error("Nonzero Grundy sum must admit a winning move")
    }

    class Builder {
        private val components = ArrayList<Component>()

        /** A normal-play Nim heap; O(1) registration and move lookup. */
        fun nim(stones: Long) {
            require(stones >= 0)
            components.add(Component(stones) { target -> target.takeIf { it < stones } })
        }

        /**
         * Snapshot a finite decreasing-index move graph.
         * O(V + E) expected preprocessing time and space, assuming constant-time
         * iteration and hashing; move lookup scans the current state's edges.
         */
        fun finite(states: Int, initial: Int, moves: (Int) -> Iterable<Int>) {
            require(initial in 0 until states)
            val edges = Array(states) { s ->
                moves(s).toList().also { row ->
                    require(row.all { it in 0 until s }) { "Moves must decrease state IDs" }
                }
            }
            val values = spragueGrundy(states) { edges[it] }
            components.add(Component(values[initial].toLong()) { target ->
                edges[initial].firstOrNull { values[it].toLong() == target }?.toLong()
            })
        }

        fun build(): GameComposition = GameComposition(components.toList())
    }
}

fun composeGames(block: GameComposition.Builder.() -> Unit): GameComposition =
    GameComposition.Builder().apply(block).build()
