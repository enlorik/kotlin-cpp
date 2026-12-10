import kotlin.random.Random

fun main() {
    var calls = 0
    verifyDifferential(
        trials = 2000, seed = 71,
        generate = { r -> IntArray(r.nextInt(0, 40)) { r.nextInt(-100, 101) } },
        copyInput = { it.copyOf() },
        oracle = { a ->
            // Independent insertion-sort oracle for small inputs.
            for (i in 1 until a.size) {
                val value = a[i]
                var j = i
                while (j > 0 && a[j - 1] > value) {
                    a[j] = a[j - 1]
                    j--
                }
                a[j] = value
            }
            a
        },
        candidate = { a -> calls++; a.sort(); a },
        equivalent = { a, b -> a.contentEquals(b) },
        describeInput = { it.contentToString() },
        describeOutput = { it.contentToString() }
    )
    check(calls == 2000)
    fun failure(): DifferentialMismatch {
        val error = runCatching {
            verifyDifferential(100, 71, { r -> r.nextInt(100) }, { it },
                { it }, { if (it >= 50) it + 1 else it })
        }.exceptionOrNull()
        return error as? DifferentialMismatch
            ?: throw AssertionError("Expected DifferentialMismatch", error)
    }
    val first = failure()
    val second = failure()
    check(first.seed == 71 && first.trial == second.trial)
    check(first.inputDescription == second.inputDescription)
    check(first.expectedDescription != first.actualDescription)
    val expectedInput = Random(71).let { r ->
        var value = 0
        repeat(first.trial + 1) { value = r.nextInt(100) }
        value
    }
    check(first.inputDescription == expectedInput.toString())
    verifyDifferential(100000, 42, { it.nextInt(-1000, 1000) }, { it },
        { it.toLong() * it }, { val n = it.toLong(); n * n })
    verifyDifferential(0, generate = { error("unexpected generation") },
        copyInput = { x: Int -> x }, oracle = { it }, candidate = { it })
    check(runCatching {
        verifyDifferential(-1, generate = { 0 }, copyInput = { it },
            oracle = { it }, candidate = { it })
    }.exceptionOrNull() is IllegalArgumentException)
    val marker = IllegalStateException("oracle failure")
    check(runCatching {
        verifyDifferential(1, generate = { 0 }, copyInput = { it },
            oracle = { throw marker }, candidate = { it })
    }.exceptionOrNull() === marker)
    println("Differential verification tests passed")
}
