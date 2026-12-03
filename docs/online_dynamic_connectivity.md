# Online dynamic connectivity

```kotlin
val g = DynamicConnectivity(n, DynamicTopology.GENERAL_GRAPH)
g.add(u,v)
g.remove(u,v)
println(g.connected(u,v))
println(g.components)
```

Choose FOREST only when insertions must preserve acyclicity; cycle-forming
insertions return false. GENERAL_GRAPH accepts parallel edges and self loops.
It maintains a spanning forest with link-cut trees, stores non-tree edges,
and scans those edges for a replacement after deleting a spanning edge.
Connectivity and ordinary forest updates are amortized O(log n).
General graph spanning-edge deletion costs O((m+1) log n) amortized in
the worst scan case; storage O(n+m). This is an exact online baseline,
not the advanced polylogarithmic fully dynamic connectivity algorithm.
Topology is an explicit caller contract, not inferred from past updates.
Standalone module: online-dynamic-connectivity.
