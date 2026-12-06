package org.cerion.symcalc

import org.cerion.symcalc.expression.ErrorExpr
import org.cerion.symcalc.expression.Expr
import org.cerion.symcalc.expression.VarExpr

/**
 * Definition of a user function, f(x, y) = body. Stored in EvalContext under its name.
 * It is not an expression: the call f(1, 2) is (UserFunctionExpr), this is what the call looks up.
 */
class UserFunction(val name: String, val params: List<VarExpr>, val body: Expr) {

    /** Bind the parameters in a child of the caller's context and evaluate the body there. */
    fun apply(args: Array<out Expr>, ctx: EvalContext): Expr {
        if (args.size != params.size)
            return ErrorExpr("$name called with ${args.size} parameters, expected ${params.size}")

        val frame = ctx.child()
        for (i in params.indices)
            frame[params[i].value] = args[i]

        return body.eval(frame)
    }

    override fun toString(): String = "$name[${params.joinToString(", ")}] = $body"
}
