import kotlin.random.Random

/** A reproducible disagreement, not a proof of correctness. */
class DifferentialMismatch(
    val seed: Int,
    val trial: Int,
    val inputDescription: String,
    val expectedDescription: String,
    val actualDescription: String
) : IllegalStateException(
    "Differential mismatch: seed=$seed trial=$trial input=$inputDescription expected=$expectedDescription actual=$actualDescription"
)

/**
 * Compare independently evaluated implementations on generated inputs.
 * generate must be deterministic for its Random; copyInput must isolate all
 * mutable state. Both implementations must be deterministic and return stable
 * results. Exceptions from callbacks propagate; they are not treated as equality.
 * Cost is the sum of generation, copying, oracle, candidate and comparison costs.
 */
fun <I, O> verifyDifferential(
    trials: Int,
    seed: Int = 0,
    generate: (Random) -> I,
    copyInput: (I) -> I,
    oracle: (I) -> O,
    candidate: (I) -> O,
    equivalent: (O, O) -> Boolean = { a, b -> a == b },
    describeInput: (I) -> String = { it.toString() },
    describeOutput: (O) -> String = { it.toString() }
) {
    require(trials >= 0)
    val random = Random(seed)
    repeat(trials) { trial ->
        val input = generate(random)
        val expected = oracle(copyInput(input))
        val actual = candidate(copyInput(input))
        if (!equivalent(expected, actual)) {
            throw DifferentialMismatch(seed, trial, describeInput(input),
                describeOutput(expected), describeOutput(actual))
        }
    }
}
