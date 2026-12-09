fun main() {
    val a = ComplexityEstimate.of(ComplexityUnit.MODEL_STEPS, 10)
    val b = ComplexityEstimate.of(ComplexityUnit.MODEL_STEPS, 5)
    check((a + b).quantity.toLong() == 15L)
    check(a.repeated(3).quantity.toLong() == 30L)
    check(a.peak(b).quantity.toLong() == 10L)
    check(complexityLog2Ceil(9) == 4)
}
