package org.cerion.symcalc.function.list

import org.cerion.symcalc.expression.Expr
import org.cerion.symcalc.expression.ListExpr
import org.cerion.symcalc.function.FunctionExpr

class Map(vararg e: Expr) : FunctionExpr(*e) {

    override fun evaluate(): Expr {
        val list = args[1].eval(ctx) as ListExpr

        return ListExpr(list.args.map { applyFunction(args[0], it) })
    }

    override fun validate() {
        validateParameterFunction(0)
        validateParameterType(1, ExprType.LIST)
    }
}
