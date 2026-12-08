fun main() {
    val result = layeredDp(longArrayOf(0, 3, 5), intArrayOf(3, 3), MatrixMinimaLaw.MONGE) { _, i, j, old ->
        val d = i.toLong() - j
        old + d * d
    }
    check(result.values.contentEquals(longArrayOf(0, 1, 2)))
    check(result.plans.all { it.backend == MatrixMinimaBackend.SMAWK })
}
