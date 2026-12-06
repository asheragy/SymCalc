package org.cerion.symcalc.function.core

import org.cerion.symcalc.constant.Null
import org.cerion.symcalc.exception.ValidationException
import org.cerion.symcalc.expression.Expr
import org.cerion.symcalc.expression.VarExpr
import org.cerion.symcalc.function.Attribute
import org.cerion.symcalc.function.FunctionExpr
import kotlin.collections.Set

/**
 * Clear(x, f, ...) removes the value of each name and the definition of any user function with
 * that name. A name with neither is ignored.
 */
class Clear(vararg e: Expr) : FunctionExpr(*e) {

    override fun evaluate(): Expr {
        for (arg in args) {
            val name = (arg as VarExpr).value
            ctx.unset(name)
            ctx.unsetFunction(name)
        }

        return Null()
    }

    override fun validate() {
        // Arguments are held, so a name is still a name here even when it has a value
        args.forEachIndexed { i, arg ->
            if (arg !is VarExpr)
                throw ValidationException("parameter $i must be a name")
        }
    }

    override val attributes: Set<Attribute>
        get() = setOf(Attribute.HoldAll)
}
