import kotlin.random.Random
fun main() {
    val rng=Random(519)
    repeat(400) {
        val n=rng.nextInt(1,40);val m=rng.nextInt(1,40)
        val a=LongArray(n){rng.nextLong(-100,101)}.sorted()
        val b=LongArray(m){rng.nextLong(-100,101)}.sorted()
        fun cost(i:Int,j:Int):Long {val d=a[i]-b[j];return d*d}
        val expected=IntArray(n){i->(0 until m).minByOrNull{cost(i,it)}!!}
        for(l in MatrixMinimaLaw.values()){
            val result=matrixMinima(n,m){law=l;cost(::cost)}
            check(result.columns.contentEquals(expected))
            if(l==MatrixMinimaLaw.NONE)check(result.oracleCalls==n.toLong()*m)
        }
        val arbitrary=Array(n){LongArray(m){rng.nextLong()}}
        check(matrixMinima(n,m){cost{i,j->arbitrary[i][j]}}.columns.contentEquals(IntArray(n){i->(0 until m).minByOrNull{arbitrary[i][it]}!!}))
    }
    val big=matrixMinima(10000,10000){law=MatrixMinimaLaw.MONGE;cost{i,j->val d=i.toLong()-j;d*d}}
    check(big.columns.contentEquals(IntArray(10000){it}))
    check(big.oracleCalls<200000)
    check(matrixMinima(0,0){cost{_,_->error("empty")}}.oracleCalls==0L)
    check(matrixMinima(5,5){law=MatrixMinimaLaw.TOTALLY_MONOTONE;cost{_,_->0L}}.columns.all{it==0})
    println("PASS: explainable matrix minima planner")
}
