enum class PolynomialBackend { EMPTY, SCHOOLBOOK, NTT }

data class PolynomialPlan(val backend: PolynomialBackend, val modulus: Int,
                          val outputSize: Int, val transformSize: Int,
                          val reason: String)

/** Exact convolution in Z/modulus Z, not integer convolution.
 * Any positive Int modulus is supported; coefficients may be signed.
 * Schoolbook uses O(n*m) time and O(n+m) output space.
 * NTT uses O(L log L) time and O(L) space for padded length L.
 */
fun planPolynomialProduct(n: Int, m: Int, modulus: Int): PolynomialPlan {
    require(n >= 0 && m >= 0 && modulus > 0)
    if (n == 0 || m == 0)
        return PolynomialPlan(PolynomialBackend.EMPTY, modulus, 0, 0, "Empty operand")
    val size = n.toLong() + m - 1
    require(size <= Int.MAX_VALUE)
    if (modulus == NTT_MOD && size <= (1 shl 23) && minOf(n, m) >= 32) {
        var length = 1
        while (length < size) length = length shl 1
        return PolynomialPlan(PolynomialBackend.NTT, modulus, size.toInt(), length,
            "Supported NTT prime and transform length; both operands non-small")
    }
    return PolynomialPlan(PolynomialBackend.SCHOOLBOOK, modulus, size.toInt(), 0,
        "Exact modular fallback; no unsupported transform assumptions")
}

data class PolynomialProduct(val coefficients: IntArray, val plan: PolynomialPlan)

fun polynomialProduct(a: IntArray, b: IntArray, modulus: Int): PolynomialProduct {
    val plan = planPolynomialProduct(a.size, b.size, modulus)
    val result = when (plan.backend) {
        PolynomialBackend.EMPTY -> intArrayOf()
        PolynomialBackend.NTT -> convolution998244353(a, b)
        PolynomialBackend.SCHOOLBOOK -> {
            val out = IntArray(plan.outputSize)
            val mod = modulus.toLong()
            val left = LongArray(a.size) { ((a[it].toLong() % mod) + mod) % mod }
            val right = LongArray(b.size) { ((b[it].toLong() % mod) + mod) % mod }
            for (i in left.indices) for (j in right.indices)
                out[i+j] = ((out[i+j].toLong() + left[i]*right[j]) % mod).toInt()
            out
        }
    }
    return PolynomialProduct(result, plan)
}
