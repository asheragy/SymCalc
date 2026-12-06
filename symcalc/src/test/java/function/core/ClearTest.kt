package org.cerion.symcalc.function.core

import org.cerion.symcalc.EvalContext
import org.cerion.symcalc.constant.Null
import org.cerion.symcalc.expression.Expr
import org.cerion.symcalc.expression.ListExpr
import org.cerion.symcalc.expression.VarExpr
import org.cerion.symcalc.function.UserFunctionExpr
import org.cerion.symcalc.function.arithmetic.Plus
import org.cerion.symcalc.function.arithmetic.Power
import org.cerion.symcalc.function.list.Table
import org.cerion.symcalc.function.trig.Sin
import org.cerion.symcalc.number.Integer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ClearTest {

    private val x = VarExpr("x")
    private val y = VarExpr("y")
    private val fName = VarExpr("f")

    private fun f(vararg e: Any) = UserFunctionExpr("f", *e)

    @Test
    fun variable() {
        val ctx = EvalContext()
        Set(x, Integer(5)).eval(ctx)

        assertEquals(Null(), Clear(x).eval(ctx))
        assertEquals(x, x.eval(ctx))
    }

    @Test
    fun delayedVariable() {
        val ctx = EvalContext()
        SetDelayed(x, Plus(y, 1)).eval(ctx)
        Clear(x).eval(ctx)

        assertEquals(x, x.eval(ctx))

        // The delayed mark is gone too, a later Set is an ordinary value
        Set(x, Integer(2)).eval(ctx)
        assertEquals(Integer(2), x.eval(ctx))
    }

    @Test
    fun function() {
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)
        assertEquals(Integer(9), f(3).eval(ctx))

        assertEquals(Null(), Clear(fName).eval(ctx))
        assertEquals<Expr>(f(3), f(3).eval(ctx))
    }

    @Test
    fun functionCanBeRedefined() {
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)
        Clear(fName).eval(ctx)
        Set(f(x), Plus(x, 1)).eval(ctx)

        assertEquals(Integer(4), f(3).eval(ctx))
    }

    @Test
    fun variableAndFunctionWithSameName() {
        val ctx = EvalContext()
        Set(fName, Integer(5)).eval(ctx)
        Set(f(x), Power(x, 2)).eval(ctx)
        Clear(fName).eval(ctx)

        assertEquals(fName, fName.eval(ctx))
        assertEquals<Expr>(f(3), f(3).eval(ctx))
    }

    @Test
    fun multipleNames() {
        val ctx = EvalContext()
        Set(x, Integer(1)).eval(ctx)
        Set(y, Integer(2)).eval(ctx)
        Set(f(x), Power(x, 2)).eval(ctx)

        Clear(x, y, fName).eval(ctx)
        assertEquals(x, x.eval(ctx))
        assertEquals(y, y.eval(ctx))
        assertEquals<Expr>(f(3), f(3).eval(ctx))
    }

    @Test
    fun othersUntouched() {
        val ctx = EvalContext()
        Set(x, Integer(1)).eval(ctx)
        Set(y, Integer(2)).eval(ctx)
        Clear(x).eval(ctx)

        assertEquals(Integer(2), y.eval(ctx))
    }

    @Test
    fun undefinedNameIsIgnored() {
        assertEquals(Null(), Clear(x).eval())
        assertEquals(Null(), Clear().eval())
    }

    @Test
    fun functionClearedInsideScoper() {
        // Definitions are global, so clearing inside a scoper removes the global one
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)
        Table(Clear(fName), ListExpr(VarExpr("i"), 1)).eval(ctx)

        assertEquals<Expr>(f(3), f(3).eval(ctx))
    }

    @Test
    fun argumentMustBeName() {
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)

        assertTrue(Clear(Integer(1)).eval(ctx).isError)
        assertTrue(Clear(f(x)).eval(ctx).isError)
        assertTrue(Clear(Sin(x)).eval(ctx).isError)
        assertTrue(Clear(x, Integer(1)).eval(ctx).isError)

        // Nothing was cleared by the failed calls
        assertEquals(Integer(9), f(3).eval(ctx))
    }
}
