import kotlin.random.Random
fun main() {
    val rng = Random(92317)
    repeat(200) {
        val n = rng.nextInt(1,25)
        val g = DynamicConnectivity(n,DynamicTopology.GENERAL_GRAPH)
        val counts = Array(n){IntArray(n)}
        fun labels(): IntArray {
            val label = IntArray(n){-1}
            for (s in 0 until n) if(label[s]<0) {
                val q = ArrayDeque<Int>(); q.add(s); label[s]=s
                while(q.isNotEmpty()) {
                    val v=q.removeFirst()
                    for(u in 0 until n) if(counts[v][u]>0 && label[u]<0) { label[u]=s;q.add(u) }
                }
            }
            return label
        }
        repeat(300) {
            val a=rng.nextInt(n);val b=rng.nextInt(n)
            when(rng.nextInt(3)) {
                0 -> { check(g.add(a,b)); counts[a][b]++;if(a!=b)counts[b][a]++ }
                1 -> { val ok=counts[a][b]>0;check(g.remove(a,b)==ok);if(ok){counts[a][b]--;if(a!=b)counts[b][a]--} }
                else -> { val l=labels();check(g.connected(a,b)==(l[a]==l[b])) }
            }
            val l=labels()
            check(g.components==l.toSet().size)
            val x=rng.nextInt(n);val y=rng.nextInt(n)
            check(g.connected(x,y)==(l[x]==l[y]))
        }
    }
    val g=DynamicConnectivity(3,DynamicTopology.GENERAL_GRAPH)
    g.add(0,1);g.add(1,2);g.add(2,0);g.add(0,1)
    check(g.remove(0,1)&&g.remove(0,1)&&g.connected(0,1))
    check(g.remove(1,2)&&!g.connected(0,1))
    val f=DynamicConnectivity(3,DynamicTopology.FOREST)
    check(f.add(0,1)&&f.add(1,2)&&!f.add(2,0))
    check(!f.remove(0,2)&&f.remove(0,1)&&f.components==2)
    val n=100000
    val chain=OnlineDynamicConnectivity(n)
    for(i in 1 until n)chain.add(i-1,i)
    chain.add(0,n-1)
    check(chain.remove(n/2-1,n/2)&&chain.components==1)
    check(chain.remove(0,n-1)&&chain.components==2)
    println("PASS: online dynamic connectivity")
}
