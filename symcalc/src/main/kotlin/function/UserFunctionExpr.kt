package org.cerion.symcalc.function

import org.cerion.symcalc.expression.Expr
import org.cerion.symcalc.expression.SymbolExpr
import org.cerion.symcalc.expression.VarExpr

/**
 * Call of a head that is not a built-in, f(1, 2). Whether f is defined is decided at evaluation
 * time by looking in the context; an undefined call evaluates to itself.
 */
class UserFunctionExpr(override val name: String, vararg e: Any) : FunctionExpr(*e) {

    override fun evaluate(): Expr {
        ctx.lookupFunction(name)?.let { return it.apply(args, ctx) }

        // No function has this name. After g = f the variable g holds a function name, so g(3) calls f.
        // A variable that names itself is skipped, it would redirect here forever.
        val value = VarExpr(name).eval(ctx)
        if (value is SymbolExpr || (value is VarExpr && value.value != name))
            return applyFunction(value, *args)

        return this
    }

    // Any number of arguments, the definition checks the count
    override fun validate() {
    }

    override fun copy(newArgs: List<Expr>): FunctionExpr = UserFunctionExpr(name, *newArgs.toTypedArray())

    // FunctionExpr compares class and arguments, calls of different heads share the class
    override fun equals(e: Expr): Boolean = e is UserFunctionExpr && e.name == name && super.equals(e)
}
