package org.cerion.symcalc.function

import org.cerion.symcalc.expression.Expr

/**
 * Call of a head that is not a built-in, f(1, 2). Whether f is defined is decided at evaluation
 * time by looking in the context; an undefined call evaluates to itself.
 */
class UserFunctionExpr(override val name: String, vararg e: Any) : FunctionExpr(*e) {

    override fun evaluate(): Expr = ctx.lookupFunction(name)?.apply(args, ctx) ?: this

    // Any number of arguments, the definition checks the count
    override fun validate() {
    }

    override fun copy(newArgs: List<Expr>): FunctionExpr = UserFunctionExpr(name, *newArgs.toTypedArray())

    // FunctionExpr compares class and arguments, calls of different heads share the class
    override fun equals(e: Expr): Boolean = e is UserFunctionExpr && e.name == name && super.equals(e)
}
