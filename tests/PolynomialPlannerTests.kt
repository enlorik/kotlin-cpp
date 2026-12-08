import java.math.BigInteger
import kotlin.random.Random

private fun polynomialOracle(a: IntArray, b: IntArray, modulus: Int): IntArray {
    if (a.isEmpty() || b.isEmpty()) return intArrayOf()
    val mod = BigInteger.valueOf(modulus.toLong())
    val sums = Array(a.size + b.size - 1) { BigInteger.ZERO }
    for (i in a.indices) for (j in b.indices)
        sums[i+j] = sums[i+j].add(BigInteger.valueOf(a[i].toLong()).multiply(BigInteger.valueOf(b[j].toLong())))
    return IntArray(sums.size) { sums[it].mod(mod).toInt() }
}

fun main() {
    val random = Random(671)
    val moduli = intArrayOf(1, 2, 12, 998244353, 1000000007, Int.MAX_VALUE)
    repeat(240) { trial ->
        val modulus = moduli[trial % moduli.size]
        val a = IntArray(random.nextInt(0, 85)) { random.nextInt() }
        val b = IntArray(random.nextInt(0, 85)) { random.nextInt() }
        val beforeA = a.copyOf()
        val beforeB = b.copyOf()
        val result = polynomialProduct(a, b, modulus)
        check(result.coefficients.contentEquals(polynomialOracle(a, b, modulus))) { "trial $trial modulus $modulus" }
        check(a.contentEquals(beforeA) && b.contentEquals(beforeB))
        check(result.plan == planPolynomialProduct(a.size, b.size, modulus))
    }
    check(polynomialProduct(intArrayOf(Int.MIN_VALUE), intArrayOf(Int.MAX_VALUE), Int.MAX_VALUE).coefficients.contentEquals(intArrayOf(0)))
    check(planPolynomialProduct(0, 100, 1).backend == PolynomialBackend.EMPTY)
    check(planPolynomialProduct(31, 100, 998244353).backend == PolynomialBackend.SCHOOLBOOK)
    check(planPolynomialProduct(32, 32, 998244353).backend == PolynomialBackend.NTT)
    check(planPolynomialProduct(32, 32, 12).backend == PolynomialBackend.SCHOOLBOOK)
    check(planPolynomialProduct(32, 1 shl 23, 998244353).backend == PolynomialBackend.SCHOOLBOOK)
    check(runCatching { planPolynomialProduct(-1, 1, 2) }.exceptionOrNull() is IllegalArgumentException)
    check(runCatching { planPolynomialProduct(1, 1, 0) }.exceptionOrNull() is IllegalArgumentException)
    check(runCatching { planPolynomialProduct(Int.MAX_VALUE, 2, 2) }.exceptionOrNull() is IllegalArgumentException)
    val n = 1 shl 15
    val stress = polynomialProduct(IntArray(n) { 1 }, IntArray(n) { 1 }, 998244353)
    check(stress.plan.backend == PolynomialBackend.NTT)
    check(stress.plan.transformSize == 2*n)
    check(stress.coefficients.size == 2*n-1)
    for (i in stress.coefficients.indices) check(stress.coefficients[i] == minOf(i+1, 2*n-1-i))
    println("Polynomial planner tests passed")
}
