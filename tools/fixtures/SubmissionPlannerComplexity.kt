fun main() {
    check(planMatrixMinima(8, 16, MatrixMinimaLaw.values().first()).workModel(8, 16).quantity.signum() > 0)
    check(planPolynomialProduct(3, 5, 7).workModel(3, 5) ==
        ComplexityEstimate.of(ComplexityUnit.MODEL_STEPS, 15))
    check(GraphPathPlan(GraphPathBackend.BFS, "", "").workModel(5, 6) ==
        ComplexityEstimate.of(ComplexityUnit.MODEL_STEPS, 11))
}
