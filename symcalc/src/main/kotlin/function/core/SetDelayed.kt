package org.cerion.symcalc.function.core

import org.cerion.symcalc.UserFunction
import org.cerion.symcalc.constant.Null
import org.cerion.symcalc.expression.ErrorExpr
import org.cerion.symcalc.expression.Expr
import org.cerion.symcalc.expression.VarExpr
import org.cerion.symcalc.function.Attribute
import org.cerion.symcalc.function.FunctionExpr
import org.cerion.symcalc.function.UserFunctionExpr
import kotlin.collections.Set

/**
 * x := expr stores the right side unevaluated; it is evaluated each time x is read.
 * f(x, y) := expr defines a user function whose body is stored unevaluated.
 */
class SetDelayed(vararg e: Expr) : FunctionExpr(*e) {

    override fun evaluate(): Expr {
        val lhs = get(0)
        val rhs = get(1) // held

        return when {
            lhs is VarExpr -> {
                ctx.assignDelayed(lhs.value, rhs)
                Null()
            }
            lhs is UserFunctionExpr && lhs.args.all { it is VarExpr } -> {
                ctx.assignFunction(UserFunction(lhs.name, lhs.args.map { it as VarExpr }, rhs))
                Null()
            }
            lhs is UserFunctionExpr -> ErrorExpr("parameters of ${lhs.name} must be variables")
            lhs is FunctionExpr -> ErrorExpr("${lhs.name} is a built-in function and cannot be redefined")
            else -> ErrorExpr("cannot assign to $lhs")
        }
    }

    override fun validate() {
        validateParameterCount(2)
    }

    override val attributes: Set<Attribute>
        get() = setOf(Attribute.HoldAll, Attribute.SequenceHold)
}
