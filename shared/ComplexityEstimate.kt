import java.math.BigInteger

/** A modeled work quantity, not elapsed time or a measured operation count.
 * Different units cannot be added: oracle calls are not graph relaxations.
 * Values are exact and never silently overflow.
 */
enum class ComplexityUnit { ORACLE_CALLS, MODEL_STEPS, STORAGE_SLOTS }

data class ComplexityEstimate(val unit: ComplexityUnit, val quantity: BigInteger) {
    init { require(quantity.signum() >= 0) }

    operator fun plus(other: ComplexityEstimate): ComplexityEstimate {
        require(unit == other.unit) { "Cannot combine unlike cost units" }
        return copy(quantity = quantity.add(other.quantity))
    }

    fun repeated(times: Long): ComplexityEstimate {
        require(times >= 0)
        return copy(quantity = quantity.multiply(BigInteger.valueOf(times)))
    }

    /** Peak of two non-overlapping phases, not simultaneous storage. */
    fun peak(other: ComplexityEstimate): ComplexityEstimate {
        require(unit == other.unit)
        return copy(quantity = quantity.max(other.quantity))
    }

    companion object {
        fun of(unit: ComplexityUnit, count: Long): ComplexityEstimate =
            ComplexityEstimate(unit, BigInteger.valueOf(count))

        fun product(unit: ComplexityUnit, vararg factors: Long): ComplexityEstimate {
            require(factors.all { it >= 0 })
            return ComplexityEstimate(unit, factors.fold(BigInteger.ONE) { acc, factor ->
                acc.multiply(BigInteger.valueOf(factor))
            })
        }
    }
}

/** Integer ceil(log2(n)), with zero and one both mapped to zero. */
fun complexityLog2Ceil(n: Long): Int {
    require(n >= 0)
    return if (n <= 1) 0 else 64 - java.lang.Long.numberOfLeadingZeros(n - 1)
}
