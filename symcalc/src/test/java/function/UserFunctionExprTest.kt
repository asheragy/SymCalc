package org.cerion.symcalc.function

import org.cerion.symcalc.EvalContext
import org.cerion.symcalc.constant.Null
import org.cerion.symcalc.constant.Pi
import org.cerion.symcalc.expression.Expr
import org.cerion.symcalc.expression.ListExpr
import org.cerion.symcalc.expression.SymbolExpr
import org.cerion.symcalc.expression.VarExpr
import org.cerion.symcalc.function.arithmetic.Plus
import org.cerion.symcalc.function.arithmetic.Power
import org.cerion.symcalc.function.arithmetic.Times
import org.cerion.symcalc.function.core.N
import org.cerion.symcalc.function.core.Set
import org.cerion.symcalc.function.core.SetDelayed
import org.cerion.symcalc.function.list.Table
import org.cerion.symcalc.function.trig.Sin
import org.cerion.symcalc.number.Integer
import org.cerion.symcalc.number.RealDouble
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class UserFunctionExprTest {

    private val x = VarExpr("x")
    private val y = VarExpr("y")

    private fun f(vararg e: Any) = UserFunctionExpr("f", *e)
    private fun g(vararg e: Any) = UserFunctionExpr("g", *e)

    @Test
    fun undefinedEvaluatesToItself() {
        assertEquals(f(1), f(1).eval())
        assertEquals("f[1]", f(1).eval().toString())

        // Arguments are still evaluated
        assertEquals(f(3), f(Plus(1, 2)).eval())
    }

    @Test
    fun equality() {
        assertEquals<Expr>(f(1), f(1))
        assertNotEquals<Expr>(f(1), g(1))
        assertNotEquals<Expr>(f(1), f(2))
        assertNotEquals<Expr>(f(1), f(1, 2))
        assertEquals(f(1).hashCode(), f(1).hashCode())
    }

    @Test
    fun likeTermsCombine() {
        assertEquals(Times(2, f(1)), Plus(f(1), f(1)).eval())
        assertEquals(Plus(f(1), g(1)), Plus(f(1), g(1)).eval())
    }

    @Test
    fun define() {
        val ctx = EvalContext()
        assertEquals(Power(x, 2), Set(f(x), Power(x, 2)).eval(ctx))

        assertEquals(Integer(9), f(3).eval(ctx))
        assertEquals(Power(y, 2), f(y).eval(ctx))
        assertEquals(Integer(16), f(Plus(x, 1)).eval(ctx.child().also { it["x"] = Integer(3) }))
    }

    @Test
    fun multipleParameters() {
        val ctx = EvalContext()
        Set(f(x, y), Plus(x, Times(2, y))).eval(ctx)

        assertEquals(Integer(7), f(1, 3).eval(ctx))
        assertTrue(f(1).eval(ctx).isError)
    }

    @Test
    fun redefine() {
        val ctx = EvalContext()
        Set(f(x), x).eval(ctx)
        Set(f(x), Plus(x, 1)).eval(ctx)

        assertEquals(Integer(4), f(3).eval(ctx))
    }

    @Test
    fun nested() {
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)
        Set(g(x), Plus(x, 1)).eval(ctx)

        assertEquals(Integer(4), f(g(1)).eval(ctx))
        assertEquals(Integer(5), g(f(2)).eval(ctx))
        assertEquals(Integer(16), f(f(2)).eval(ctx))
    }

    @Test
    fun bodyCallsAnotherFunction() {
        val ctx = EvalContext()
        Set(g(x), Plus(x, 1)).eval(ctx)
        SetDelayed(f(x), Times(2, g(x))).eval(ctx)

        assertEquals(Integer(8), f(3).eval(ctx))
    }

    @Test
    fun setEvaluatesBodyAtDefinition() {
        val ctx = EvalContext()
        Set(y, Integer(5)).eval(ctx)
        Set(f(x), Plus(x, y)).eval(ctx)

        Set(y, Integer(10)).eval(ctx)
        assertEquals(Integer(6), f(1).eval(ctx))
    }

    @Test
    fun setDelayedEvaluatesBodyAtCall() {
        val ctx = EvalContext()
        Set(y, Integer(5)).eval(ctx)
        assertEquals(Null(), SetDelayed(f(x), Plus(x, y)).eval(ctx))
        assertEquals(Integer(6), f(1).eval(ctx))

        Set(y, Integer(10)).eval(ctx)
        assertEquals(Integer(11), f(1).eval(ctx))
    }

    @Test
    fun variableAndFunctionShareName() {
        val ctx = EvalContext()
        val fVar = VarExpr("f")
        Set(fVar, Integer(5)).eval(ctx)
        Set(f(x), Power(x, 2)).eval(ctx)

        assertEquals(Integer(5), fVar.eval(ctx))
        assertEquals(Integer(9), f(3).eval(ctx))
    }

    @Test
    fun variableHoldingFunction() {
        // g = f, then g(3) calls f
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)
        Set(VarExpr("g"), VarExpr("f")).eval(ctx)

        assertEquals(Integer(9), g(3).eval(ctx))
        assertEquals(Power(y, 2), g(y).eval(ctx))
    }

    @Test
    fun variableHoldingFunction_delayed() {
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)
        SetDelayed(VarExpr("g"), VarExpr("f")).eval(ctx)

        assertEquals(Integer(9), g(3).eval(ctx))
    }

    @Test
    fun variableHoldingFunction_chain() {
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)
        Set(VarExpr("g"), VarExpr("f")).eval(ctx)
        Set(VarExpr("h"), VarExpr("g")).eval(ctx)

        assertEquals(Integer(9), UserFunctionExpr("h", 3).eval(ctx))
    }

    @Test
    fun variableHoldingFunction_undefined() {
        // g = f with no definition for f, the call is rewritten to f and stays unevaluated
        val ctx = EvalContext()
        Set(VarExpr("g"), VarExpr("f")).eval(ctx)

        assertEquals<Expr>(f(3), g(3).eval(ctx))
    }

    @Test
    fun variableHoldingFunction_builtIn() {
        val ctx = EvalContext()
        Set(VarExpr("g"), SymbolExpr("Sin")).eval(ctx)

        assertEquals(Integer(0), g(0).eval(ctx))
        assertEquals<Expr>(Sin(x), g(x).eval(ctx))
    }

    @Test
    fun variableHoldingFunction_ownDefinitionWins() {
        // g has its own definition, the variable g is not consulted
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)
        Set(g(x), Plus(x, 1)).eval(ctx)
        Set(VarExpr("g"), VarExpr("f")).eval(ctx)

        assertEquals(Integer(4), g(3).eval(ctx))
    }

    @Test
    fun variableHoldingNonFunction() {
        // g = 5 is not a function name, g(3) stays as it is
        val ctx = EvalContext()
        Set(VarExpr("g"), Integer(5)).eval(ctx)

        assertEquals<Expr>(g(3), g(3).eval(ctx))
    }

    @Test
    fun variableNamingItself() {
        val ctx = EvalContext()
        ctx.assign("g", VarExpr("g"))

        assertEquals<Expr>(g(3), g(3).eval(ctx))
    }

    @Test
    fun definedInsideScoperIsGlobal() {
        val ctx = EvalContext()
        Table(Set(f(x), Plus(x, 1)), ListExpr(VarExpr("i"), 1)).eval(ctx)

        assertEquals(Integer(3), f(2).eval(ctx))
    }

    @Test
    fun calledInsideScoper() {
        val ctx = EvalContext()
        Set(f(x), Power(x, 2)).eval(ctx)

        assertEquals(ListExpr(1, 4, 9), Table(f("i"), ListExpr(VarExpr("i"), 3)).eval(ctx))
    }

    @Test
    fun builtInCannotBeRedefined() {
        val ctx = EvalContext()
        assertTrue(Set(Sin(x), Integer(0)).eval(ctx).isError)
        assertTrue(SetDelayed(Sin(x), Integer(0)).eval(ctx).isError)
        assertEquals(Sin(x), Sin(x).eval(ctx))
    }

    @Test
    fun parametersMustBeVariables() {
        val ctx = EvalContext()
        assertTrue(Set(f(1), Integer(0)).eval(ctx).isError)
        assertTrue(SetDelayed(f(Plus(x, 1)), Integer(0)).eval(ctx).isError)
        assertEquals(f(1), f(1).eval(ctx))
    }

    @Test
    fun numericEvaluation() {
        val ctx = EvalContext()

        // Undefined head keeps its name
        assertEquals(f(RealDouble(Math.PI)), N(f(Pi())).eval(ctx))

        Set(f(x), Times(2, x)).eval(ctx)
        assertEquals(RealDouble(2 * Math.PI), N(f(Pi())).eval(ctx))
    }

    @Test
    fun parse() {
        assertEquals(f(1), Expr.parse("f(1)"))
        assertEquals(f(x, 2), Expr.parse("f(x, 2)"))
        assertEquals(f(g(1)), Expr.parse("f(g(1))"))
        assertEquals(Plus(f(1), Sin(x)), Expr.parse("f(1) + Sin(x)"))
        assertEquals(x, Expr.parse("x"))
        assertTrue(Expr.parse("f(1").isError)
    }

    @Test
    fun parseAndEvaluate() {
        val ctx = EvalContext()
        Set(Expr.parse("f(x)"), Expr.parse("x^2")).eval(ctx)

        assertEquals(Integer(9), Expr.parse("f(3)").eval(ctx))
        assertEquals(Integer(10), Expr.parse("f(3) + 1").eval(ctx))
    }
}
