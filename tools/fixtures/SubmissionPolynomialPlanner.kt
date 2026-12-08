fun main() {
    val small = polynomialProduct(intArrayOf(-1, 2), intArrayOf(3, 4), 12)
    check(small.coefficients.contentEquals(intArrayOf(9, 2, 8)))
    check(small.plan.backend == PolynomialBackend.SCHOOLBOOK)
    val large = polynomialProduct(IntArray(32) { 1 }, IntArray(32) { 1 }, NTT_MOD)
    check(large.plan.backend == PolynomialBackend.NTT)
    check(large.coefficients.contentEquals(IntArray(63) { minOf(it + 1, 63 - it) }))
}
