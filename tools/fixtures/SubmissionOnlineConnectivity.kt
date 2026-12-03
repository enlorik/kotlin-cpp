fun main() {
    val g=DynamicConnectivity(3,DynamicTopology.GENERAL_GRAPH)
    g.add(0,1);g.add(1,2);g.add(0,2)
    check(g.remove(0,1)&&g.connected(0,1))
    check(g.remove(1,2)&&!g.connected(0,1))
}
