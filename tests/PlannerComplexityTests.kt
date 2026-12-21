import java.math.BigInteger

fun main() {
    checkMatrixMinimaWorkModel()
    checkPolynomialWorkModel()
    checkGraphPathWorkModel()
    println("Planner complexity tests passed")
}

private fun checkMatrixMinimaWorkModel() {
    val exhaustive = planMatrixMinima(5, 7, MatrixMinimaLaw.NONE)
    check(exhaustive.workModel(5, 7).quantity == BigInteger.valueOf(35))

    val leftmost = planMatrixMinima(100, 50, MatrixMinimaLaw.MONOTONE_LEFTMOST_MINIMA)
    val expectedLeftmost = BigInteger.valueOf(100) + BigInteger.valueOf(50L * complexityLog2Ceil(101))
    check(leftmost.workModel(100, 50).quantity == expectedLeftmost)

    val smawk = planMatrixMinima(1000, 2000, MatrixMinimaLaw.TOTALLY_MONOTONE)
    check(smawk.workModel(1000, 2000).quantity == BigInteger.valueOf(3000))

    check(planMatrixMinima(0, 0, MatrixMinimaLaw.NONE).workModel(0, 0).quantity == BigInteger.ZERO)
    check(planMatrixMinima(0, 9, MatrixMinimaLaw.MONGE).workModel(0, 9).quantity == BigInteger.ZERO)

    check(runCatching { exhaustive.workModel(-1, 7) }.exceptionOrNull() is IllegalArgumentException)
}

private fun checkPolynomialWorkModel() {
    val empty = planPolynomialProduct(0, 5, 1_000_000_007)
    check(empty.workModel(0, 5).quantity == BigInteger.ZERO)

    val schoolbook = planPolynomialProduct(10, 20, 1_000_000_007)
    check(schoolbook.workModel(10, 20).quantity == BigInteger.valueOf(200))
    check(runCatching { schoolbook.workModel(11, 20) }.exceptionOrNull() is IllegalArgumentException)

    val ntt = planPolynomialProduct(1000, 1000, NTT_MOD)
    check(ntt.backend == PolynomialBackend.NTT)
    val expectedNtt = BigInteger.valueOf(ntt.transformSize.toLong()) *
        BigInteger.valueOf(complexityLog2Ceil(ntt.transformSize.toLong()).toLong())
    check(ntt.workModel(1000, 1000).quantity == expectedNtt)
}

private fun checkGraphPathWorkModel() {
    val bfs = GraphPathPlan(GraphPathBackend.BFS, "unit", "O(V+E)")
    check(bfs.workModel(10, 20).quantity == BigInteger.valueOf(30))
    check(runCatching { bfs.workModel(-1, 0) }.exceptionOrNull() is IllegalArgumentException)

    val zeroOne = GraphPathPlan(GraphPathBackend.ZERO_ONE_BFS, "binary", "O(V+E)")
    check(zeroOne.workModel(10, 20).quantity == BigInteger.valueOf(30))

    val dag = GraphPathPlan(GraphPathBackend.DAG, "dag", "O(V+E)")
    check(dag.workModel(10, 20).quantity == BigInteger.valueOf(30))

    val dijkstra = GraphPathPlan(GraphPathBackend.DIJKSTRA, "nonnegative", "O(V+E log(E+1))")
    val expectedDijkstra = BigInteger.valueOf(10) +
        BigInteger.valueOf(20) * BigInteger.valueOf(complexityLog2Ceil(21).toLong())
    check(dijkstra.workModel(10, 20).quantity == expectedDijkstra)

    // adjacencyEntries == Long.MAX_VALUE is the only input where (adjacencyEntries + 1)
    // would overflow; the implementation special-cases it to avoid feeding a negative
    // value into complexityLog2Ceil.
    val overflowGuardExpected = BigInteger.ONE +
        BigInteger.valueOf(Long.MAX_VALUE).multiply(BigInteger.valueOf(63))
    check(dijkstra.workModel(1, Long.MAX_VALUE).quantity == overflowGuardExpected)

    val bellmanFord = GraphPathPlan(GraphPathBackend.BELLMAN_FORD, "signed", "O(V+VE)")
    check(bellmanFord.workModel(5, 10).quantity == BigInteger.valueOf(5) + BigInteger.valueOf(50))
}
