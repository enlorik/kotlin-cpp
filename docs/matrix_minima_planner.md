# Explainable matrix minima planner

```kotlin
val result = matrixMinima(rows, columns) {
    law = MatrixMinimaLaw.MONGE
    cost { i, j -> transitionCost(i,j) }
}
println(result.plan.reason)
```

Finds leftmost row minima of a rectangular implicit Long matrix. No law
means exhaustive search; monotone leftmost minima permits divide and conquer;
total monotonicity or Monge permits SMAWK. The plan exposes the backend,
reason and asymptotic oracle complexity, and execution counts oracle calls.
These are caller promises, not inferred or validated by the planner.
Costs must be pure and stable. Complexity describes oracle calls, not
wall-clock runtime. This is a matrix transition primitive, not a general
recurrence solver; triangular or state-dependent transitions need separate
contracts. Standalone module: matrix-minima-planner.
