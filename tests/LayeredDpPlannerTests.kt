import kotlin.random.Random

fun main() {
    val rng = Random(731)
    repeat(300) {
        val initial = LongArray(rng.nextInt(1, 25)) { rng.nextLong(-100, 101) }
        val widths = IntArray(rng.nextInt(0, 7)) { rng.nextInt(1, 25) }
        fun candidate(layer: Int, i: Int, j: Int, old: Long): Long {
            val d = i.toLong() - j - layer
            return old + d * d
        }
        var expected = initial.copyOf()
        for ((layer, width) in widths.withIndex()) {
            val old = expected
            expected = LongArray(width) { i ->
                old.indices.minOf { j -> candidate(layer, i, j, old[j]) }
            }
        }
        for (law in MatrixMinimaLaw.values()) {
            var calls = 0L
            val result = layeredDp(initial, widths, law) { l, i, j, old ->
                calls++
                candidate(l, i, j, old)
            }
            check(result.values.contentEquals(expected))
            check(result.plans.size == widths.size)
            check(result.oracleCalls == calls)
        }
        var oldWidth = initial.size
        val costs = widths.map { width ->
            Array(width) { LongArray(oldWidth) { rng.nextLong(-100, 101) } }
                .also { oldWidth = width }
        }
        expected = initial.copyOf()
        for ((layer, width) in widths.withIndex()) {
            val old = expected
            expected = LongArray(width) { i -> old.indices.minOf { j -> old[j] + costs[layer][i][j] } }
        }
        check(layeredDp(initial, widths) { l, i, j, old -> old + costs[l][i][j] }
            .values.contentEquals(expected))
    }
    val initial = longArrayOf(Long.MIN_VALUE, Long.MAX_VALUE)
    val unchanged = layeredDp(initial, intArrayOf()) { _, _, _, _ -> error("no layers") }
    check(unchanged.values.contentEquals(initial) && unchanged.values !== initial)
    check(layeredDp(initial, intArrayOf(0, 0)) { _, _, _, _ -> error("empty") }.oracleCalls == 0L)
    check(runCatching { layeredDp(initial, intArrayOf(0, 1)) { _, _, _, _ -> error("invalid") } }
        .exceptionOrNull() is IllegalArgumentException)
    check(runCatching { layeredDp(initial, intArrayOf(-1)) { _, _, _, _ -> error("invalid") } }
        .exceptionOrNull() is IllegalArgumentException)
    val n = 10000
    val big = layeredDp(LongArray(n), intArrayOf(n, n, n), MatrixMinimaLaw.MONGE) { _, i, j, old ->
        val d = i.toLong() - j
        old + d * d
    }
    check(big.values.all { it == 0L })
    check(big.oracleCalls < 650000L)
    println("PASS: layered DP planner")
}
