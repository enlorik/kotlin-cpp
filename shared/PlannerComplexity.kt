/**
 * Normalized asymptotic work models, not exact upper bounds or elapsed time.
 * Dimensions must describe the same input used to construct the plan.
 */
fun MatrixMinimaPlan.workModel(rows: Int, columns: Int): ComplexityEstimate {
    require(rows >= 0 && columns >= 0 && (rows == 0 || columns > 0))
    val u = ComplexityUnit.ORACLE_CALLS
    val r = rows.toLong()
    val c = columns.toLong()
    if (r == 0L) return ComplexityEstimate.of(u, 0)
    return when (backend) {
        MatrixMinimaBackend.EXHAUSTIVE -> ComplexityEstimate.product(u, r, c)
        MatrixMinimaBackend.DIVIDE_AND_CONQUER ->
            ComplexityEstimate.of(u, r) + ComplexityEstimate.product(u, c, complexityLog2Ceil(r + 1).toLong())
        MatrixMinimaBackend.SMAWK -> ComplexityEstimate.of(u, r + c)
    }
}

fun PolynomialPlan.workModel(n: Int, m: Int): ComplexityEstimate {
    require(n >= 0 && m >= 0)
    require(planPolynomialProduct(n, m, modulus) == this)
    val u = ComplexityUnit.MODEL_STEPS
    return when (backend) {
        PolynomialBackend.EMPTY -> ComplexityEstimate.of(u, 0)
        PolynomialBackend.SCHOOLBOOK -> ComplexityEstimate.product(u, n.toLong(), m.toLong())
        PolynomialBackend.NTT -> ComplexityEstimate.product(u, transformSize.toLong(), complexityLog2Ceil(transformSize.toLong()).toLong())
    }
}

fun GraphPathPlan.workModel(vertices: Int, adjacencyEntries: Long): ComplexityEstimate {
    require(vertices >= 0 && adjacencyEntries >= 0)
    val u = ComplexityUnit.MODEL_STEPS
    val v = ComplexityEstimate.of(u, vertices.toLong())
    val e = ComplexityEstimate.of(u, adjacencyEntries)
    return when (backend) {
        GraphPathBackend.BFS, GraphPathBackend.ZERO_ONE_BFS, GraphPathBackend.DAG -> v + e
        GraphPathBackend.DIJKSTRA -> v + e.repeated(if (adjacencyEntries == Long.MAX_VALUE) 63 else complexityLog2Ceil(adjacencyEntries + 1).toLong())
        GraphPathBackend.BELLMAN_FORD -> v + e.repeated(vertices.toLong())
    }
}
