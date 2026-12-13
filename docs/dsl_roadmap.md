# DSL roadmap: problem logic in main, reusable algorithms in library

**Principle:** the contest `main()` owns input-specific decisions and query
dispatch. General algorithms and mechanics belong in reusable library APIs.
Do not hide a 200-line one-off solver in another class to make `main()` look
shorter. Express the mathematics through honest capabilities, then optimize
each backend without changing its promises.

## Completed in this change

- [x] Unboxed `IntArray.blockAssignSum()`: O(sqrt(n)) interval assignments
      and sums, with batched `replace()` for local changes.
- [x] `String.paintedString()`: lazy substring assignment and O(1) char reads.
- [x] `String.boundedPalindromes(k)`: reusable dynamic short-palindrome index
      that owns the Manacher/local-boundary algorithm.
- [x] Timus 2042 example, brute-force tests, official sample, CI integration,
      and one-file contest submission support.

## Next priorities

- [x] Explicitly named `LongSumMonoid`, `LongAddAction` and `LongAssignAction`
      select an unboxed Long-sum lazy tree for `rangeIndex` and
      `onlineLongSum` without guessing arbitrary lambda behavior.
- [x] Capability-selected unboxed static and mutable indexes for named
      SUM, MIN, MAX, GCD, XOR Long monoids, while arbitrary lambdas retain the
      generic fallback; noncommutative user monoids preserve order.
- [x] **Online range-program DSL** returning query answers immediately with
      ordinary Kotlin control flow, point assignments and lawful lazy updates;
      the existing deferred `rangeProgram` remains unchanged.
- [x] Primitive Long range-add and range-assign using an unboxed lazy tree.
- [x] `BlockAssignSum.recompute` and `setMany`: rebuild only touched blocks
      once, instead of per-position tree operations.
- [x] Query planner `LongArray.optimize { aggregate(...); support {...} }`
      selects lawful backend from declared operations.
- [x] Persistent range add/assign via path copying, version branching and rollback.
- [x] Segment Tree Beats range chmin/chmax/add and sum/min/max, with oracle tests.
- [x] Seeded planner-vs-generic point/lazy benchmarks with correctness checks and
      CI severe-slowdown alarm (not an absolute Timus TLE guarantee).
- [ ] Generalize bounded **local contributions** only when another genuinely
      different contest problem demonstrates the same abstraction; otherwise
      it is overfitting disguised as an API.
- [ ] Verify actual Timus acceptance and investigate remaining JVM/judge costs;
      time estimates from a local machine are not a verdict.

## Advanced algorithm expansion

- [x] Signed Int Wavelet Matrix: range kth, frequencies and predecessor/successor.
- [x] Dynamic Li Chao min/max line envelopes, including segment insertion.
- [x] Iterative Heavy-Light path/subtree aggregation with noncommutative ordering
      and primitive Long-sum specialization, plus SparseGraph integration.
- [x] Randomized brute-force oracles, large-chain stack test and standalone bundling.
- [x] Generic order-preserving rerooting DP and primitive tree distance sums.
- [x] Rollback DSU with multiset-aware offline dynamic connectivity.
- [x] Online suffix automaton and palindromic tree (eertree).

- [x] Monotone split DP, monotone convex hull, Sprague-Grundy, retrograde games and alpha-beta with randomized oracles.

- [x] Exact integer geometry: convex hull, polygon and segment predicates, rotating calipers and O(n log n) closest pair.

- [x] Exact modular arithmetic, deterministic 64-bit primality, Pollard–Rho factoring, CRT and NTT modular convolution.

- [x] KMP, Z-function and Aho–Corasick dictionary matching with randomized naive oracles.

- [x] Knuth interval DP, SOS/Mobius transforms and fast OR/AND convolutions with randomized brute-force oracles.

## Architecture rule

`monoid()` describes a lawful way to combine values; `action()` describes
a lawful way to update aggregates. Neither magically determines the fastest
machine representation. Explicit specialized implementations can coexist
with those mathematical APIs without pretending all lambdas are equivalent.

## Explainable planning

- [x] Matrix minima planner (merged in PR #64; all five workflows passed).
- [x] Layered DP recurrence planner with explicit dependency contracts (merged in PR #66; all five workflows passed).
- [x] Polynomial operation planner with exactness and modulus contracts (merged in PR #67; all five workflows passed).
- [x] Graph planner with explicit weight and topology contracts (merged in PR #68; all five workflows passed).
- [x] Game composition DSL (merged in PR #69).
- [x] Unified complexity estimation (merged in PR #70).
- [x] Automatic differential verification (merged in PR #71; all five workflows passed on the PR head).


## Phase II — Mathematical problem engine

**Goal:** move from independently useful planners to composable, explainable
problem specifications with lawful algorithm selection, resource estimates,
and independently checkable answers. The following is a proposed sequential
backlog; inspect existing implementations and tests before each slice, reuse
them rather than duplicate them, and split a milestone into smaller PRs where
appropriate. None of these boxes is a claim of existing implementation.

### A. Missing mathematical building blocks

- [ ] **Flow and cut DSL:** directed capacitated networks, Dinic max flow,
  residual edges, min-cut witness and original edge flows; validate
  nonnegative capacities and overflow, compare to exhaustive small cuts.
- [ ] **Matching and assignment planner:** bipartite maximum matching
  (Hopcroft–Karp), weighted rectangular assignment (Hungarian), explicit
  cardinality versus cost objectives and infeasibility; brute-force matchings.
- [ ] **Costed flow and circulation:** exact min-cost flow and lower-bound
  feasibility reduction, explicit negative-cycle policy and checked cost
  arithmetic; exhaustive tiny feasible-flow enumeration.
- [ ] **Constraint and implication DSL:** reuse SCC for 2-SAT, with a returned
  assignment or unsatisfiability, plus difference constraints using a
  correct negative-cycle witness; test against enumeration and Bellman–Ford.
- [ ] **Linear algebra and semiring matrix engine:** modular Gaussian
  elimination over a declared prime field, rank/solve/inverse where lawful,
  and semiring matrix products/powers for path counting and min-plus;
  document cubic baseline and numeric contracts, test against small oracles.
- [ ] **Recurrence and advanced polynomial toolkit:** Berlekamp–Massey over a
  declared prime field, nth-term evaluation, polynomial division and
  multipoint evaluation using existing exact convolution where appropriate;
  explicit degree, modulus and invertibility limits.
- [ ] **Advanced state-space DP:** profile/frontier, digit-automaton and
  subset partition DP as separate reusable kernels; keep state, transition
  and pruning contracts explicit and compare to enumeration.
- [ ] **String query planner:** reuse existing exact matchers, suffix indexes
  and automata; choose by explicitly declared online/offline operations,
  text/pattern ownership and exactness requirements, with naive oracles.
- [ ] **Spatial query toolkit:** coordinate-compressed offline 2D dominance
  and rectangle queries, then static orthogonal range reporting if warranted;
  explicit boundary, multiplicity and overflow semantics; enumerate points.

### B. Compose algorithms rather than merely collecting them

- [ ] **Composable problem-plan representation:** typed, immutable plan nodes
  for a bounded set of existing range, DP, graph and polynomial operations;
  explicit dependencies, validation, execution order, and inspectable reasons.
  No general arbitrary-Kotlin compiler or guessed lambda laws.
- [ ] **Time and memory budget planner:** extend existing complexity metadata
  with parameterized estimates, preprocessing/query tradeoffs and configurable
  memory limits; reject unsupported or over-budget plans honestly rather than
  promise judge speed. Include measured primitive/generic workload baselines.
- [ ] **Witness and certificate verification:** independently validate paths,
  cuts/flows, assignments and supported DP reconstructions; keep feasibility
  separate from optimality, and return meaningful counterexamples.
- [ ] **Differential testing with shrinking:** build on the current seeded
  verifier using caller-provided lawful shrinkers, deterministic replay and
  bounded reduction of failing inputs; add metamorphic checks for explicit laws.

### C. Contest usability and performance

- [ ] **Primitive graph execution:** reusable CSR or equivalent compact
  representation, primitive queues/heaps and migration of selected hot
  algorithms; preserve existing SparseGraph APIs, measure memory and runtime
  separately and differential-test against existing implementations.
- [ ] **Standalone packaging audit:** explicit dependency manifest, compile
  every advertised module alone and selected combinations, deterministic
  source deduplication, and actionable missing-dependency diagnostics;
  do not infer dependencies from arbitrary Kotlin syntax.
- [ ] **Reproducible performance and numeric audit:** fix demonstrated
  overflow, sentinel, stack, allocation and complexity issues; compare
  matching Kotlin/C++ workloads with seed/checksum, JVM warm-up, versions and
  environment recorded; distinguish observed results from asymptotic bounds.
- [ ] **End-to-end integration examples and API audit:** demonstrate several
  distinct problem families with compact main functions, inspectable plans,
  standalone bundles, brute-force and stress validation; document limitations,
  preserve compatibility and update the README/module catalog.

### Execution and acceptance

Process A then B then C in listed order unless a documented dependency requires
a smaller prerequisite PR first. Each milestone may span several PRs; check it
only after every promised slice is merged and verified on its applicable exact
head, with links to the implementation and evidence. Keep one coherent
unfinished implementation stream; resume existing work before duplicating it.

Each code slice must include mathematical/domain and numeric contracts,
honest time and memory complexity, deterministic randomized brute-force
oracles, boundary/adversarial tests, appropriate stress tests, standalone
submission registration/compile tests and documentation. Respect applicable
CI and branch rules; docs-only changes need only actually applicable/required
checks. Maintain main compatibility and keep problem-specific logic in main.
When a candidate capability is already implemented, verify its coverage and
fill only actual gaps rather than build a competing duplicate.

The earlier local-contributions generalization and actual Timus acceptance
remain open, conditional/joint tasks, not autonomous prerequisites. Reserve
the three joint hard Timus problems and Timus 2042 judge submission for the
owner. Never claim Accepted without judge evidence. Stop autonomous Phase II
work once all its milestones are merged and verified; report remaining
limitations and any explicitly reserved joint work.
