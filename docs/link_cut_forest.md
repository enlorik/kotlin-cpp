# Link-cut forest

```kotlin
val forest = LinkCutForest(values, monoid(0L) { a,b -> a+b })
forest.link(u,v)
forest.path(u,v)
forest.set(u,newValue)
forest.cut(u,v)
```

Dynamic vertex-valued forests, with amortized O(log n) link, cut, connectivity,
point update and ordered path aggregation when monoid combine costs O(1).
O(n) storage. Forward and backward aggregates support noncommutative monoids.
Link rejects cycles; cut rejects nonedges; disconnected paths throw.
Values must be immutable and monoid laws must hold. Not thread-safe.
This is a forest backend, not yet general graph connectivity with replacement
edges. Standalone module: link-cut-forest.
