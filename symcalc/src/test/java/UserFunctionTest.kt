package org.cerion.symcalc

import org.cerion.symcalc.expression.VarExpr
import org.cerion.symcalc.function.arithmetic.Plus
import org.cerion.symcalc.number.Integer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UserFunctionTest {

    private val x = VarExpr("x")
    private val y = VarExpr("y")

    @Test
    fun basic_substitution() {
        val uf = UserFunction("foo", listOf(x), x)
        val ctx = EvalContext()

        assertEquals(x, uf.apply(arrayOf(x), ctx))
        assertEquals(Integer(5), uf.apply(arrayOf(Integer(5)), ctx))
        assertEquals(y, uf.apply(arrayOf(y), ctx))
    }

    @Test
    fun addition() {
        val uf = UserFunction("foo", listOf(x), Plus(x, x))
        val ctx = EvalContext()

        assertEquals(Integer(10), uf.apply(arrayOf(Integer(5)), ctx))
        assertEquals(Integer(2), uf.apply(arrayOf(Integer(1)), ctx))
    }

    @Test
    fun bodySeesCallersVariables() {
        val uf = UserFunction("foo", listOf(x), Plus(x, y))
        val ctx = EvalContext()
        ctx.assign("y", Integer(5))

        assertEquals(Integer(6), uf.apply(arrayOf(Integer(1)), ctx))
    }

    @Test
    fun parametersDoNotLeak() {
        val uf = UserFunction("foo", listOf(x), x)
        val ctx = EvalContext()
        uf.apply(arrayOf(Integer(1)), ctx)

        assertEquals(x, x.eval(ctx))
    }

    @Test
    fun wrongParameterCount() {
        val uf = UserFunction("foo", listOf(x), x)
        assertTrue(uf.apply(arrayOf(Integer(1), Integer(2)), EvalContext()).isError)
    }
}
