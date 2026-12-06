package org.cerion.symcalc.function.core

import org.cerion.symcalc.UserFunction
import org.cerion.symcalc.expression.ErrorExpr
import org.cerion.symcalc.expression.Expr
import org.cerion.symcalc.expression.VarExpr
import org.cerion.symcalc.function.Attribute
import org.cerion.symcalc.function.FunctionExpr
import org.cerion.symcalc.function.UserFunctionExpr
import kotlin.collections.Set

/** x = expr assigns a variable, f(x, y) = expr defines a user function. */
class Set(vararg e: Expr) : FunctionExpr(*e) {

    override fun evaluate(): Expr {
        val lhs = get(0) // held
        val rhs = get(1)

        return when {
            lhs is VarExpr -> {
                // Assign NOT set so its global
                ctx.assign(lhs.value, rhs)
                rhs
            }
            lhs is UserFunctionExpr && lhs.args.all { it is VarExpr } -> {
                ctx.assignFunction(UserFunction(lhs.name, lhs.args.map { it as VarExpr }, rhs))
                rhs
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
        get() = setOf(Attribute.HoldFirst, Attribute.SequenceHold)
}
