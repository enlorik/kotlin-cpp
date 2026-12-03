/** Caller promises, not properties inferred from an arbitrary cost lambda. */
enum class MatrixMinimaLaw { NONE, MONOTONE_LEFTMOST_MINIMA, TOTALLY_MONOTONE, MONGE }
enum class MatrixMinimaBackend { EXHAUSTIVE, DIVIDE_AND_CONQUER, SMAWK }
data class MatrixMinimaPlan(val backend: MatrixMinimaBackend,val reason: String,val oracleComplexity: String)
data class MatrixMinimaResult(val columns: IntArray,val plan: MatrixMinimaPlan,val oracleCalls: Long)
class MatrixMinimaSpec {
    var law: MatrixMinimaLaw = MatrixMinimaLaw.NONE
    private var oracle: ((Int,Int)->Long)? = null
    fun cost(value: (Int,Int)->Long) { oracle = value }
    internal fun value() = requireNotNull(oracle) { "Declare a cost oracle" }
}
/** Plan only: does not evaluate the cost function. */
fun planMatrixMinima(rows: Int,columns: Int,law: MatrixMinimaLaw): MatrixMinimaPlan {
    require(rows >= 0 && columns >= 0 && (rows == 0 || columns > 0))
    return when(law) {
        MatrixMinimaLaw.NONE -> MatrixMinimaPlan(MatrixMinimaBackend.EXHAUSTIVE,"No structural promise; inspect every candidate.","O(rows * columns)")
        MatrixMinimaLaw.MONOTONE_LEFTMOST_MINIMA -> MatrixMinimaPlan(MatrixMinimaBackend.DIVIDE_AND_CONQUER,"Leftmost optimal columns are nondecreasing; restrict recursive search intervals.","O(rows + columns * log(rows + 1))")
        MatrixMinimaLaw.TOTALLY_MONOTONE, MatrixMinimaLaw.MONGE -> MatrixMinimaPlan(MatrixMinimaBackend.SMAWK,"Declared law implies total monotonicity of leftmost row minima.","O(rows + columns)")
    }
}
/** Rectangular implicit matrix, exact Long comparisons, leftmost ties.
 * Cost must be pure and stable. Declared laws are caller promises.
 */
fun matrixMinima(rows: Int,columns: Int,configure: MatrixMinimaSpec.()->Unit): MatrixMinimaResult {
    val spec = MatrixMinimaSpec().apply(configure)
    val plan = planMatrixMinima(rows,columns,spec.law)
    val cost = spec.value()
    var calls = 0L
    fun value(r: Int,c: Int): Long { calls++; return cost(r,c) }
    val result = IntArray(rows)
    fun best(r: Int,l: Int,h: Int): Int {
        var b=l; var v=value(r,l)
        for(c in l+1..h) { val x=value(r,c); if(x<v){b=c;v=x} }
        return b
    }
    fun divide(lo: Int,hi: Int,l: Int,h: Int) {
        if(lo>=hi)return
        val mid=lo+(hi-lo)/2
        val b=best(mid,l,h);result[mid]=b
        divide(lo,mid,l,b);divide(mid+1,hi,b,h)
    }
    when(plan.backend) {
        MatrixMinimaBackend.EXHAUSTIVE -> for(r in 0 until rows)result[r]=best(r,0,columns-1)
        MatrixMinimaBackend.DIVIDE_AND_CONQUER -> divide(0,rows,0,columns-1)
        MatrixMinimaBackend.SMAWK -> return MatrixMinimaResult(smawkRowMinima(rows,columns,::value),plan,calls)
    }
    return MatrixMinimaResult(result,plan,calls)
}
