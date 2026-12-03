fun main() {
    val f=LinkCutForest(listOf("a","b","c"),monoid(""){a,b->a+b})
    check(f.link(0,1)&&f.link(1,2))
    check(f.path(2,0)=="cba")
    check(f.cut(1,2)&&!f.connected(0,2))
}
