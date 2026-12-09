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
    println("Complexity estimate tests passed")
}
