package org.cerion.symcalc.function.core

import org.cerion.symcalc.EvalContext
import org.cerion.symcalc.constant.Null
import org.cerion.symcalc.expression.ErrorExpr
import org.cerion.symcalc.expression.VarExpr
import org.cerion.symcalc.function.arithmetic.Plus
import org.cerion.symcalc.number.Integer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SetDelayedTest {

    private val x = VarExpr("x")
    private val y = VarExpr("y")

    @Test
    fun returnsNull() {
        assertEquals(Null(), SetDelayed(x, Integer(1)).eval(EvalContext()))
    }

    @Test
    fun rhsIsEvaluatedOnEachRead() {
        val ctx = EvalContext()
        Set(y, Integer(1)).eval(ctx)
        SetDelayed(x, Plus(y, Integer(1))).eval(ctx)
        assertEquals(Integer(2), x.eval(ctx))

        Set(y, Integer(5)).eval(ctx)
        assertEquals(Integer(6), x.eval(ctx))
    }

    @Test
    fun rhsIsStoredUnevaluated() {
        val ctx = EvalContext()
        Set(y, Integer(1)).eval(ctx)
        SetDelayed(x, Plus(y, Integer(1))).eval(ctx)
        assertEquals(Plus(y, Integer(1)), ctx.lookup("x"))
    }

    @Test
    fun redefine() {
        // Requires the left side to be held, same as Set
        val ctx = EvalContext()
        SetDelayed(x, Integer(1)).eval(ctx)
        SetDelayed(x, Integer(2)).eval(ctx)
        assertEquals(Integer(2), x.eval(ctx))
    }

    @Test
    fun setReplacesDelayed() {
        val ctx = EvalContext()
        Set(y, Integer(1)).eval(ctx)
        SetDelayed(x, y).eval(ctx)
        Set(x, y).eval(ctx)

        Set(y, Integer(5)).eval(ctx)
        assertEquals(Integer(1), x.eval(ctx))
    }

    @Test
    fun delayedReplacesSet() {
        val ctx = EvalContext()
        Set(y, Integer(1)).eval(ctx)
        Set(x, y).eval(ctx)
        SetDelayed(x, y).eval(ctx)

        Set(y, Integer(5)).eval(ctx)
        assertEquals(Integer(5), x.eval(ctx))
    }

    @Test
    fun readFromChildFrame() {
        val ctx = EvalContext()
        SetDelayed(x, Plus(y, Integer(1))).eval(ctx)

        val child = ctx.child()
        child["y"] = Integer(3)
        assertEquals(Integer(4), x.eval(child))
    }

    @Test
    fun nonVariableLhs() {
        assertTrue(SetDelayed(Integer(1), Integer(2)).eval(EvalContext()) is ErrorExpr)
    }
}
