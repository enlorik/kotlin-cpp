import kotlin.random.Random

fun main() {
    val random = Random(681)
    val contracts = listOf(
        Triple(GraphWeightContract.UNIT, GraphTopologyContract.GENERAL, GraphPathBackend.BFS),
        Triple(GraphWeightContract.ZERO_ONE, GraphTopologyContract.GENERAL, GraphPathBackend.ZERO_ONE_BFS),
        Triple(GraphWeightContract.NONNEGATIVE, GraphTopologyContract.GENERAL, GraphPathBackend.DIJKSTRA),
        Triple(GraphWeightContract.SIGNED, GraphTopologyContract.DIRECTED_ACYCLIC, GraphPathBackend.DAG),
        Triple(GraphWeightContract.SIGNED, GraphTopologyContract.GENERAL, GraphPathBackend.BELLMAN_FORD)
    )
    for ((weights, topology, backend) in contracts) repeat(100) {
        val n = random.nextInt(1, 15)
        val graph = SparseGraph(n, true)
        val oracle = Array(n) { u -> LongArray(n) { v -> if (u == v) 0L else GRAPH_INF } }
        val potential = LongArray(n) { random.nextLong(-10, 11) }
        repeat(n * n) {
            val u = random.nextInt(n)
            val v = random.nextInt(n)
            if (topology == GraphTopologyContract.DIRECTED_ACYCLIC && u >= v) return@repeat
            val w = when (weights) {
                GraphWeightContract.UNIT -> 1L
                GraphWeightContract.ZERO_ONE -> random.nextLong(2)
                GraphWeightContract.NONNEGATIVE -> random.nextLong(20)
                GraphWeightContract.SIGNED -> random.nextLong(10) + potential[v] - potential[u]
            }
            graph.addEdge(u, v, w)
            oracle[u][v] = minOf(oracle[u][v], w)
        }
        for (k in 0 until n) for (u in 0 until n) for (v in 0 until n) {
            if (oracle[u][k] != GRAPH_INF && oracle[k][v] != GRAPH_INF)
                oracle[u][v] = minOf(oracle[u][v], oracle[u][k] + oracle[k][v])
        }
        val source = random.nextInt(n)
        val actual = graph.plannedShortestPaths(source, weights, topology)
        check(actual.plan.backend == backend)
        check(actual.result.dist.contentEquals(oracle[source]))
        for (v in 0 until n) {
            if (oracle[source][v] == GRAPH_INF) {
                check(actual.result.prev[v] == -1)
            } else if (v != source) {
                val p = actual.result.prev[v]
                check(p in 0 until n)
                check(graph.g[p].any { it.to == v && actual.result.dist[p] + it.w == actual.result.dist[v] })
            }
        }
    }
    val bad = SparseGraph(3, true)
    bad.addEdge(1, 2, -2)
    bad.addEdge(2, 1, 1)
    check(runCatching { bad.plannedShortestPaths(0, GraphWeightContract.NONNEGATIVE) }.exceptionOrNull() is IllegalArgumentException)
    check(runCatching { bad.plannedShortestPaths(0, GraphWeightContract.SIGNED, GraphTopologyContract.DIRECTED_ACYCLIC) }.exceptionOrNull() is IllegalArgumentException)
    check(bad.plannedShortestPaths(0, GraphWeightContract.SIGNED).result.dist[1] == GRAPH_INF)
    check(runCatching { bad.plannedShortestPaths(1, GraphWeightContract.SIGNED) }.exceptionOrNull() is IllegalStateException)
    val huge = SparseGraph(2, true)
    huge.addEdge(0, 1, GRAPH_INF)
    check(runCatching { huge.plannedShortestPaths(0, GraphWeightContract.NONNEGATIVE) }.exceptionOrNull() is IllegalArgumentException)
    val n = 100000
    val chain = SparseGraph(n, true)
    for (u in 0 until n-1) chain.addEdge(u, u+1, -1)
    check(chain.plannedShortestPaths(0, GraphWeightContract.SIGNED, GraphTopologyContract.DIRECTED_ACYCLIC).result.dist[n-1] == -(n-1).toLong())
    println("Graph planner tests passed")
}
