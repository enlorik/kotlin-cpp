fun main() {
    val graph = SparseGraph(3, true)
    graph.addEdge(0, 1, -2)
    graph.addEdge(1, 2, 3)
    val paths = graph.plannedShortestPaths(0, GraphWeightContract.SIGNED, GraphTopologyContract.DIRECTED_ACYCLIC)
    check(paths.plan.backend == GraphPathBackend.DAG)
    check(paths.result.dist.contentEquals(longArrayOf(0, -2, 1)))
}
