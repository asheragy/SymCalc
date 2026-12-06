package org.cerion.symcalc.function.list

import org.cerion.symcalc.EvalContext
import org.cerion.symcalc.expression.ListExpr
import org.cerion.symcalc.expression.VarExpr
import org.cerion.symcalc.function.UserFunctionExpr
import org.cerion.symcalc.function.core.SetDelayed
import org.cerion.symcalc.function.integer.EvenQ
import org.cerion.symcalc.number.Integer
import kotlin.test.Test
import kotlin.test.assertEquals

class SelectTest {

    @Test
    fun basicTest() {
        val list = ListExpr(Integer.ZERO, Integer.ONE, Integer.TWO, Integer(3))
        val expected = ListExpr(Integer.ZERO, Integer.TWO)

        val e = Select(list, EvenQ().symbol)
        assertEquals(expected, e.eval())
    }

    @Test
    fun userFunction() {
        val x = VarExpr("x")
        val ctx = EvalContext()
        // Delayed, EvenQ(x) with a symbolic x would evaluate to False at definition
        SetDelayed(UserFunctionExpr("f", x), EvenQ(x)).eval(ctx)

        val list = ListExpr(0, 1, 2, 3)
        assertEquals(ListExpr(0, 2), Select(list, VarExpr("f")).eval(ctx))
    }

    @Test
    fun undefinedFunction() {
        // f(n) stays unevaluated, so nothing is selected
        assertEquals(ListExpr(), Select(ListExpr(0, 1, 2), VarExpr("f")).eval())
    }
}
