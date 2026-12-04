fun main(){
    val result=matrixMinima(5,5){law=MatrixMinimaLaw.MONGE;cost{i,j->val d=i.toLong()-j;d*d}}
    check(result.columns.contentEquals(IntArray(5){it}))
    check(result.plan.backend==MatrixMinimaBackend.SMAWK)
}
