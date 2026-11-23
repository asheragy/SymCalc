package org.cerion.symcalc.function.core

import org.cerion.symcalc.constant.Null
import org.cerion.symcalc.expression.Expr
import org.cerion.symcalc.expression.VarExpr
import org.cerion.symcalc.function.Attribute
import org.cerion.symcalc.function.FunctionExpr
import kotlin.collections.Set

/** x := expr. Stores the right side unevaluated; it is evaluated each time x is read. */
class SetDelayed(vararg e: Expr) : FunctionExpr(*e) {

    override fun evaluate(): Expr {
        val v = get(0) as VarExpr

        ctx.assignDelayed(v.value, get(1))

        return Null()
    }

    override fun validate() {
        validateParameterCount(2)
        validateParameterType(0, ExprType.VARIABLE)
    }

    override val attributes: Set<Attribute>
        get() = setOf(Attribute.HoldAll, Attribute.SequenceHold)
}
