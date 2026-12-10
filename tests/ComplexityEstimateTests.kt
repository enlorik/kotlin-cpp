import java.math.BigInteger
import kotlin.random.Random

fun main() {
    val unit = ComplexityUnit.MODEL_STEPS
    val random = Random(6901)
    repeat(2000) {
        val a = random.nextLong(0, 1000000)
        val b = random.nextLong(0, 1000000)
        val c = random.nextLong(0, 1000000)
        val x = ComplexityEstimate.of(unit, a)
        val y = ComplexityEstimate.of(unit, b)
        check((x + y).quantity == BigInteger.valueOf(a + b))
        check(x.repeated(c).quantity == BigInteger.valueOf(a * c))
        check(x.peak(y).quantity == BigInteger.valueOf(maxOf(a, b)))
        check(ComplexityEstimate.product(unit, a, b).quantity == BigInteger.valueOf(a * b))
        val n = random.nextLong(0, Long.MAX_VALUE)
        val expected = if (n <= 1) 0 else BigInteger.valueOf(n - 1).bitLength()
        check(complexityLog2Ceil(n) == expected)
    }
    val max = BigInteger.valueOf(Long.MAX_VALUE)
    check(ComplexityEstimate.product(unit, Long.MAX_VALUE, Long.MAX_VALUE).quantity == max.pow(2))
    check(complexityLog2Ceil(Long.MAX_VALUE) == 63)
    check(complexityLog2Ceil(0) == 0)
    check(complexityLog2Ceil(1) == 0)
    check(runCatching { ComplexityEstimate.of(unit, -1) }.exceptionOrNull() is IllegalArgumentException)
    check(runCatching { ComplexityEstimate.of(unit, 1).repeated(-1) }.exceptionOrNull() is IllegalArgumentException)
    check(runCatching { ComplexityEstimate.product(unit, 0, -1) }.exceptionOrNull() is IllegalArgumentException)
    check(runCatching { ComplexityEstimate.of(unit, 1) + ComplexityEstimate.of(ComplexityUnit.ORACLE_CALLS, 1) }.exceptionOrNull() is IllegalArgumentException)
    var total = ComplexityEstimate.of(unit, 0)
    repeat(100000) { total += ComplexityEstimate.of(unit, Long.MAX_VALUE) }
    check(total.quantity == max.multiply(BigInteger.valueOf(100000)))

    // Exercise every planner backend, including empty inputs and overflow.
    for (law in MatrixMinimaLaw.values()) {
        val plan = planMatrixMinima(8, 16, law)
        val expected = when (plan.backend) {
            MatrixMinimaBackend.EXHAUSTIVE -> 128L
            MatrixMinimaBackend.DIVIDE_AND_CONQUER -> 72L
            MatrixMinimaBackend.SMAWK -> 24L
        }
        check(plan.workModel(8, 16) == ComplexityEstimate.of(ComplexityUnit.ORACLE_CALLS, expected))
        check(plan.workModel(0, 0).quantity == BigInteger.ZERO)
    }
    check(planPolynomialProduct(0, 10, 7).workModel(0, 10).quantity == BigInteger.ZERO)
    check(planPolynomialProduct(3, 5, 7).workModel(3, 5).quantity == BigInteger.valueOf(15))
    check(planPolynomialProduct(32, 32, NTT_MOD).workModel(32, 32).quantity == BigInteger.valueOf(384))
    for (backend in GraphPathBackend.values()) {
        val plan = GraphPathPlan(backend, "", "")
        val expected = when (backend) {
            GraphPathBackend.DIJKSTRA -> 23L
            GraphPathBackend.BELLMAN_FORD -> 35L
            else -> 11L
        }
        check(plan.workModel(5, 6).quantity == BigInteger.valueOf(expected))
        check(plan.workModel(5, 0).quantity == BigInteger.valueOf(5))
    }
    check(GraphPathPlan(GraphPathBackend.DIJKSTRA, "", "").workModel(1, Long.MAX_VALUE).quantity ==
        max.multiply(BigInteger.valueOf(63)).add(BigInteger.ONE))
    println("Complexity estimate tests passed")
}
