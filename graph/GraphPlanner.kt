enum class GraphWeightContract { UNIT, ZERO_ONE, NONNEGATIVE, SIGNED }
enum class GraphTopologyContract { GENERAL, DIRECTED_ACYCLIC }
enum class GraphPathBackend { BFS, ZERO_ONE_BFS, DAG, DIJKSTRA, BELLMAN_FORD }

data class GraphPathPlan(val backend: GraphPathBackend, val reason: String, val time: String)
data class PlannedGraphPaths(val plan: GraphPathPlan, val result: ShortestPathResult)

/**
 * Validates declared contracts against current adjacency, then computes paths.
 * No graph mutation during execution. E counts adjacency entries.
 * Conservative numeric contract: every relaxation sum must fit Long and
 * remain strictly below GRAPH_INF; checked on every weighted relaxation.
 * Rejects reachable negative cycles, not unreachable ones.
 */
fun SparseGraph.plannedShortestPaths(
    source: Int, weights: GraphWeightContract,
    topology: GraphTopologyContract = GraphTopologyContract.GENERAL
): PlannedGraphPaths {
    require(source in 0 until n)
    for (edges in g) for (e in edges) {
        require(e.to in 0 until n)
        require(when (weights) {
            GraphWeightContract.UNIT -> e.w == 1L
            GraphWeightContract.ZERO_ONE -> e.w in 0L..1L
            GraphWeightContract.NONNEGATIVE -> e.w >= 0L
            GraphWeightContract.SIGNED -> true
        }) { "Edge violates declared weight contract" }
    }
    val order = if (topology == GraphTopologyContract.DIRECTED_ACYCLIC) {
        require(directed)
        requireNotNull(topoSort()) { "Declared DAG contains a cycle" }
    } else null
    val plan = when {
        weights == GraphWeightContract.UNIT -> GraphPathPlan(GraphPathBackend.BFS, "Unit weights", "O(V+E)")
        weights == GraphWeightContract.ZERO_ONE -> GraphPathPlan(GraphPathBackend.ZERO_ONE_BFS, "Binary weights", "O(V+E)")
        order != null -> GraphPathPlan(GraphPathBackend.DAG, "Validated topological order", "O(V+E)")
        weights == GraphWeightContract.NONNEGATIVE -> GraphPathPlan(GraphPathBackend.DIJKSTRA, "Nonnegative weights", "O(V+E log(E+1))")
        else -> GraphPathPlan(GraphPathBackend.BELLMAN_FORD, "Signed weights without DAG guarantee", "O(V+VE)")
    }
    val dist = LongArray(n) { GRAPH_INF }
    val prev = IntArray(n) { -1 }
    dist[source] = 0
    fun relax(u: Int, e: Edge): Boolean {
        if (dist[u] == GRAPH_INF) return false
        val candidate = Math.addExact(dist[u], e.w)
        require(candidate < GRAPH_INF) { "Distance exceeds supported sentinel range" }
        if (candidate >= dist[e.to]) return false
        dist[e.to] = candidate
        prev[e.to] = u
        return true
    }
    val result = when (plan.backend) {
        GraphPathBackend.BFS -> bfs(source)
        GraphPathBackend.ZERO_ONE_BFS -> zeroOneBfs(source)
        GraphPathBackend.DAG -> {
            for (u in order!!) for (e in g[u]) relax(u, e)
            ShortestPathResult(dist, prev)
        }
        GraphPathBackend.DIJKSTRA -> {
            val queue = java.util.PriorityQueue<Pair<Long, Int>>(compareBy { it.first })
            queue.add(0L to source)
            while (queue.isNotEmpty()) {
                val (d, u) = queue.poll()
                if (d != dist[u]) continue
                for (e in g[u]) if (relax(u, e)) queue.add(dist[e.to] to e.to)
            }
            ShortestPathResult(dist, prev)
        }
        GraphPathBackend.BELLMAN_FORD -> {
            for (iteration in 0 until n) {
                var changed = false
                for (u in 0 until n) for (e in g[u]) if (relax(u, e)) changed = true
                if (!changed) break
                check(iteration != n - 1) { "Reachable negative cycle" }
            }
            ShortestPathResult(dist, prev)
        }
    }
    return PlannedGraphPaths(plan, result)
}
