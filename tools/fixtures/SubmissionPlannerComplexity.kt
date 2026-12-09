fun main() {
    val matrixPlan = planMatrixMinima(100, 50, MatrixMinimaLaw.TOTALLY_MONOTONE)
    check(matrixPlan.backend == MatrixMinimaBackend.SMAWK)
    check(matrixPlan.workModel(100, 50).quantity.toLong() == 150L)

    val polyPlan = planPolynomialProduct(10, 20, 1_000_000_007)
    check(polyPlan.backend == PolynomialBackend.SCHOOLBOOK)
    check(polyPlan.workModel(10, 20).quantity.toLong() == 200L)

    val graphPlan = GraphPathPlan(GraphPathBackend.BFS, "unit weights", "O(V+E)")
    check(graphPlan.workModel(10, 20).quantity.toLong() == 30L)
}
