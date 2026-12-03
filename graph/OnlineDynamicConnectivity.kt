/** Online undirected multigraph connectivity using a link-cut spanning forest.
 * Queries and forest updates amortized O(log n); deleting a spanning edge
 * scans non-tree edges until a replacement is found: O(m log n) amortized
 * upper bound per deletion (not a polylogarithmic general graph algorithm).
 * O(n+m) storage. Parallel edges and self loops supported.
 */
class OnlineDynamicConnectivity(val vertices: Int) {
    init { require(vertices >= 0) }
    private data class Edge(val a: Int,val b: Int)
    private val forest = LinkCutForest(List(vertices){Unit},monoid(Unit){_,_->Unit})
    private val counts = HashMap<Edge,Int>()
    private val tree = HashSet<Edge>()
    private val extra = LinkedHashSet<Edge>()
    var components = vertices
        private set
    private fun edge(a: Int,b: Int): Edge {
        require(a in 0 until vertices && b in 0 until vertices)
        return Edge(minOf(a,b),maxOf(a,b))
    }
    fun connected(a: Int,b: Int): Boolean {
        edge(a,b)
        return forest.connected(a,b)
    }
    fun add(a: Int,b: Int) {
        val e = edge(a,b)
        val count = counts[e] ?: 0
        counts[e] = Math.addExact(count,1)
        if (count != 0) return
        if (forest.link(e.a,e.b)) { tree.add(e); components-- }
        else extra.add(e)
    }
    /** Returns false for an absent edge. Removes one copy otherwise. */
    fun remove(a: Int,b: Int): Boolean {
        val e = edge(a,b)
        val count = counts[e] ?: return false
        if (count > 1) { counts[e] = count-1; return true }
        counts.remove(e)
        if (extra.remove(e)) return true
        check(tree.remove(e))
        check(forest.cut(e.a,e.b))
        components++
        val it = extra.iterator()
        while (it.hasNext()) {
            val candidate = it.next()
            if (forest.link(candidate.a,candidate.b)) {
                it.remove()
                tree.add(candidate)
                components--
                break
            }
        }
        return true
    }
}
/** Explicit topology contract: forests reject cycles; general graphs repair them.
 * Both expose the same online connectivity interface.
 */
enum class DynamicTopology { FOREST, GENERAL_GRAPH }
class DynamicConnectivity(vertices: Int, val topology: DynamicTopology) {
    init { require(vertices >= 0) }
    private val forest = if (topology == DynamicTopology.FOREST)
        LinkCutForest(List(vertices){Unit},monoid(Unit){_,_->Unit}) else null
    private val graph = if (topology == DynamicTopology.GENERAL_GRAPH)
        OnlineDynamicConnectivity(vertices) else null
    private var forestComponents = vertices
    val components: Int get() = graph?.components ?: forestComponents
    fun connected(a: Int,b: Int): Boolean = graph?.connected(a,b) ?: forest!!.connected(a,b)
    /** False for cycle-forming forest insertion; general graph accepts duplicates. */
    fun add(a: Int,b: Int): Boolean {
        if (graph != null) { graph.add(a,b); return true }
        if (!forest!!.link(a,b)) return false
        forestComponents--
        return true
    }
    fun remove(a: Int,b: Int): Boolean {
        if (graph != null) return graph.remove(a,b)
        if (!forest!!.cut(a,b)) return false
        forestComponents++
        return true
    }
}
