/**
 * Each state in the next layer minimizes a pure, stable oracle over every
 * state of the previous layer. The oracle returns the complete candidate
 * value (including the previous value); arithmetic is the caller's responsibility.
 * No same-layer dependencies or implicit unreachable-state sentinel.
 * The declared matrix law must hold for the complete candidate matrix
 * at every layer, not merely for the transition cost.
 */
data class LayeredDpResult(
    val values: LongArray,
    val plans: List<MatrixMinimaPlan>,
    val oracleCalls: Long
)

fun layeredDp(
    initial: LongArray,
    widths: IntArray,
    law: MatrixMinimaLaw = MatrixMinimaLaw.NONE,
    candidate: (layer: Int, destination: Int, source: Int, previousValue: Long) -> Long
): LayeredDpResult {
    var previousWidth = initial.size
    for (width in widths) {
        require(width >= 0 && (width == 0 || previousWidth > 0))
        previousWidth = width
    }
    var previous = initial.copyOf()
    val plans = ArrayList<MatrixMinimaPlan>()
    var calls = 0L
    for ((layer, width) in widths.withIndex()) {
        val old = previous
        val minima = matrixMinima(width, old.size) {
            this.law = law
            cost { i, j -> candidate(layer, i, j, old[j]) }
        }
        plans.add(minima.plan)
        calls += minima.oracleCalls
        previous = LongArray(width) { i ->
            val j = minima.columns[i]
            calls++
            candidate(layer, i, j, old[j])
        }
    }
    return LayeredDpResult(previous, plans, calls)
}
