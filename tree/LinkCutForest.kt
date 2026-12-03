/** Dynamic forest with vertex values and ordered monoid path aggregates.
 * Amortized O(log n) operations, O(n) storage, assuming O(1) combine.
 * Not thread-safe. Monoid values must be immutable. No subtree aggregates.
 */
class LinkCutForest<T>(values: List<T>, private val op: Monoid<T>) {
    private inner class Node(val id: Int,var value: T) {
        var left: Node? = null
        var right: Node? = null
        var parent: Node? = null
        var reverse = false
        var forward = value
        var backward = value
    }
    private val nodes = values.mapIndexed { i,v -> Node(i,v) }
    private fun auxiliaryRoot(x: Node): Boolean {
        val p = x.parent ?: return true
        return p.left !== x && p.right !== x
    }
    private fun pull(x: Node) {
        x.forward = op.combine(op.combine(x.left?.forward ?: op.identity,x.value),x.right?.forward ?: op.identity)
        x.backward = op.combine(op.combine(x.right?.backward ?: op.identity,x.value),x.left?.backward ?: op.identity)
    }
    private fun flip(x: Node) {
        val l = x.left; x.left = x.right; x.right = l
        val f = x.forward; x.forward = x.backward; x.backward = f
        x.reverse = !x.reverse
    }
    private fun push(x: Node) {
        if (x.reverse) {
            x.left?.let { flip(it) }; x.right?.let { flip(it) }
            x.reverse = false
        }
    }
    private fun rotate(x: Node) {
        val p = x.parent!!; val g = p.parent
        if (!auxiliaryRoot(p)) {
            if (g!!.left === p) g.left = x else g.right = x
        }
        x.parent = g
        if (p.left === x) {
            p.left = x.right; p.left?.parent = p; x.right = p
        } else {
            p.right = x.left; p.right?.parent = p; x.left = p
        }
        p.parent = x; pull(p); pull(x)
    }
    private fun splay(x: Node) {
        val stack = ArrayList<Node>()
        var y = x; stack.add(y)
        while (!auxiliaryRoot(y)) { y = y.parent!!; stack.add(y) }
        for (i in stack.indices.reversed()) push(stack[i])
        while (!auxiliaryRoot(x)) {
            val p = x.parent!!
            if (!auxiliaryRoot(p)) {
                val g = p.parent!!
                if ((g.left === p) == (p.left === x)) rotate(p) else rotate(x)
            }
            rotate(x)
        }
    }
    private fun access(x: Node) {
        var y: Node? = x
        var last: Node? = null
        while (y != null) {
            splay(y)
            y.right = last; last?.parent = y
            pull(y); last = y; y = y.parent
        }
        splay(x)
    }
    private fun makeRoot(x: Node) { access(x); flip(x) }
    private fun findRoot(x: Node): Node {
        access(x)
        var y = x; push(y)
        while (y.left != null) { y = y.left!!; push(y) }
        splay(y); return y
    }
    fun connected(a: Int,b: Int): Boolean = findRoot(nodes[a]) === findRoot(nodes[b])
    /** False if the edge would create a cycle. */
    fun link(a: Int,b: Int): Boolean {
        val x = nodes[a]; val y = nodes[b]
        makeRoot(x)
        if (findRoot(y) === x) return false
        x.parent = y; return true
    }
    /** False if a,b are not adjacent in the represented forest. */
    fun cut(a: Int,b: Int): Boolean {
        val x = nodes[a]; val y = nodes[b]
        makeRoot(x); access(y)
        if (y.left !== x || x.right != null) return false
        y.left = null; x.parent = null; pull(y); return true
    }
    fun set(vertex: Int,value: T) {
        val x = nodes[vertex]; access(x); x.value = value; pull(x)
    }
    /** Ordered aggregate from a to b; rejects disconnected endpoints. */
    fun path(a: Int,b: Int): T {
        val x = nodes[a]; val y = nodes[b]
        makeRoot(x)
        require(findRoot(y) === x) { "Disconnected path" }
        access(y); return y.forward
    }
}
