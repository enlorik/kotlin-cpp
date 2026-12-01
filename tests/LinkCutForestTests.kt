import kotlin.random.Random
fun main() {
    val rng = Random(98231)
    repeat(150) {
        val n = rng.nextInt(1,30)
        val values = MutableList(n) { ('a'+it%26).toString() }
        val forest = LinkCutForest(values,monoid("") { a,b -> a+b })
        val edges = Array(n) { mutableSetOf<Int>() }
        fun path(a: Int,b: Int): List<Int>? {
            val p = IntArray(n){-1}; p[a]=a
            val q = ArrayDeque<Int>(); q.add(a)
            while(q.isNotEmpty()) {
                val v=q.removeFirst()
                for(u in edges[v]) if(p[u]<0) { p[u]=v; q.add(u) }
            }
            if(p[b]<0) return null
            val result=mutableListOf(b)
            while(result.last()!=a) result.add(p[result.last()])
            return result.asReversed()
        }
        repeat(400) {
            val a=rng.nextInt(n); val b=rng.nextInt(n)
            when(rng.nextInt(5)) {
                0 -> { val ok=path(a,b)==null; check(forest.link(a,b)==ok); if(ok){edges[a].add(b);edges[b].add(a)} }
                1 -> { val ok=edges[a].remove(b); if(ok)edges[b].remove(a); check(forest.cut(a,b)==ok) }
                2 -> { values[a]=rng.nextInt(100).toString()+","; forest.set(a,values[a]) }
                3 -> check(forest.connected(a,b)==(path(a,b)!=null))
                else -> { val p=path(a,b); if(p==null)check(runCatching{forest.path(a,b)}.isFailure) else check(forest.path(a,b)==p.joinToString(""){values[it]}) }
            }
        }
    }
    val n=100000
    val f=LinkCutForest(List(n){1L},monoid(0L){a,b->a+b})
    for(i in 1 until n)check(f.link(i-1,i))
    check(f.path(0,n-1)==n.toLong())
    check(f.cut(n/2-1,n/2))
    check(!f.connected(0,n-1))
    println("PASS: dynamic forest and ordered monoid paths")
}
