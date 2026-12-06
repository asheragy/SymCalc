package org.cerion.symcalc.function.list

import org.cerion.symcalc.EvalContext
import org.cerion.symcalc.constant.Pi
import org.cerion.symcalc.expression.ListExpr
import org.cerion.symcalc.expression.SymbolExpr
import org.cerion.symcalc.expression.VarExpr
import org.cerion.symcalc.function.UserFunctionExpr
import org.cerion.symcalc.function.arithmetic.Plus
import org.cerion.symcalc.function.arithmetic.Power
import org.cerion.symcalc.function.arithmetic.Times
import org.cerion.symcalc.function.core.Set
import org.cerion.symcalc.number.Integer
import org.cerion.symcalc.number.Rational
import kotlin.test.Test
import kotlin.test.assertEquals

class MapTest {

    private val x = VarExpr("x")
    private val fName = VarExpr("f")
    private val gName = VarExpr("g")

    private fun f(vararg e: Any) = UserFunctionExpr("f", *e)

    @Test
    fun basic() {
        val list = ListExpr(Integer.ZERO, Times(Pi(), Rational(1,2)), Pi(), Times(Pi(), Rational(3,2)))
        assertEquals(ListExpr(0, 1, 0, -1), Map(SymbolExpr("Sin"), list).eval())
    }

    @Test
    fun userFunction() {
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)

        assertEquals(ListExpr(1, 4, 9), Map(fName, ListExpr(1, 2, 3)).eval(ctx))
    }

    @Test
    fun userFunction_argumentsEvaluated() {
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)

        assertEquals(ListExpr(9, 16), Map(fName, ListExpr(Plus(1, 2), Plus(2, 2))).eval(ctx))
    }

    @Test
    fun undefinedFunction() {
        // No definition for f, each call evaluates to itself
        assertEquals(ListExpr(f(1), f(2)), Map(fName, ListExpr(1, 2)).eval())
        assertEquals(ListExpr(f(x)), Map(fName, ListExpr(x)).eval())
    }

    @Test
    fun undefinedFunction_definedLater() {
        val ctx = EvalContext()
        val result = Map(fName, ListExpr(1, 2, 3)).eval(ctx)

        Set(f(x), Plus(x, 1)).eval(ctx)
        assertEquals(ListExpr(2, 3, 4), result.eval(ctx))
    }

    @Test
    fun variableHoldingFunction() {
        // g = f, then Map(g, list) applies f
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)
        Set(gName, fName).eval(ctx)

        assertEquals(ListExpr(1, 4, 9), Map(gName, ListExpr(1, 2, 3)).eval(ctx))
    }
}
