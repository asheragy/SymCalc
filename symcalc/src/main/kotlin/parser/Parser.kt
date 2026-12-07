package org.cerion.symcalc.parser

import org.cerion.symcalc.expression.*
import org.cerion.symcalc.function.FunctionExpr
import org.cerion.symcalc.function.UserFunctionExpr
import org.cerion.symcalc.function.arithmetic.Divide
import org.cerion.symcalc.function.arithmetic.Plus
import org.cerion.symcalc.function.arithmetic.Power
import org.cerion.symcalc.function.arithmetic.Subtract
import org.cerion.symcalc.function.arithmetic.Times
import org.cerion.symcalc.function.combinatorial.Factorial
import org.cerion.symcalc.number.Integer
import org.cerion.symcalc.number.NumberExpr

class ParseException(message: String?) : Exception(message)

class Parser(private val lex: Lexer, start: Expr? = null) {

    var e: Expr

    private var token: Char = ' '
    private var tokval: String = ""

    init {
        if (start != null) {
            token = '%'
            e = start
        }
        else
            getNext() //start input

        try {
            this.e = expr()
            if (token != 0.toChar())
                throw ParseException("Unexpected input $token")
        }
        catch(ex: Exception) {
            this.e = ErrorExpr(ex.toString())
        }
    }

    /*
	  expr = factor
	       | expr + expr2
	       | expr - expr2

	 expr2 = expr3
	       | term * expr3
	       | term / expr3
	       | term expr3      (implicit multiplication)

     expr3 = expr4
           | expr4 ^ expr3

     expr4 = factor
           | expr!

	factor = integer
	       |  x
	       | - expr3
	       | foo(expr)
	       | (expr)
	       | % - Value passed in for start
	*/
    private fun expr(): Expr {
        var e = expr2()

        while (true) {
            e = when(token) {
                '+' -> {
                    getNext()
                    Plus(e, expr2())
                }
                '-' -> {
                    getNext()
                    Subtract(e, expr2())
                }
                else -> return e
            }
        }
    }

    private fun expr2(): Expr {
        var e = expr3()

        while (true) {
            e = when (token) {
                '*' -> {
                    getNext()
                    Times(e, expr3())
                }
                '/' -> {
                    getNext()
                    Divide(e, expr3())
                }
                // Implicit multiplication when another value follows directly: 2(3+4), 2Pi, (1+2)(3+4)
                '(', NUMBER, CONST, FUNC, 'v' -> Times(e, expr3())
                else -> return e
            }
        }
    }

    private fun expr3(): Expr {
        val e = expr4()

        // Right associative: 2^3^2 = 2^(3^2)
        if (token == '^') {
            getNext()
            return Power(e, expr3())
        }

        return e
    }

    private fun expr4(): Expr {
        var e = factor()

        while (true) {
            e = when(token) {
                '!' -> {
                    getNext()
                    Factorial(e)
                }
                else -> return e
            }
        }
    }

    private fun factor(): Expr {
        when (token) {
            NUMBER -> {
                // Read before advancing, the next token may replace tokval
                val number = tokval
                getNext()
                return NumberExpr.parse(number)
            }
            //Complex 1
            'i' -> {
                getNext()
                return NumberExpr.parse("i")
            }
            // Variable
            'v' -> {
                val ident = tokval
                getNext()
                // A name the factory does not know followed by ( is a call of a user function
                if (token == '(')
                    return UserFunctionExpr(ident, *callArgs().toTypedArray())

                return VarExpr(ident)
            }
            // Initial input is passed in Expr
            '%' -> {
                getNext()
                return e
            }
            // Negate
            '-' -> {
                getNext()
                // Binds looser than ^ and !: -3^2 = -(3^2)
                var next = expr3()
                //if number just negate it
                if (next is NumberExpr)
                    next = next.unaryMinus()
                else
                    next = Times(Integer("-1"), next)

                return next
            }
            // Lists
            '{' -> {
                getNext()
                val items = mutableListOf(expr())

                while (token == ',') {
                    getNext()
                    items.add(expr())
                }
                if (token != '}')
                    println("Edit: missing }")
                getNext()
                return ListExpr(items)
            }
            // Function
            FUNC -> {
                val ident = tokval
                getNext()
                if (token != '(')
                    println("missing ident (")

                return FunctionExpr.createFunction(ident, *callArgs().toTypedArray())
            }
            CONST -> {
                val name = tokval
                getNext()
                return ConstExpr.getConstant(name)
            }
            '(' -> {
                getNext()
                val e = expr()
                if (token == ')') {
                    getNext()
                    return e
                }
                else
                    throw ParseException("Missing closing ')'")
            }
            else -> throw ParseException("Incomplete expression")
        }
    }

    /** Arguments of a call. The current token is the opening bracket. */
    private fun callArgs(): List<Expr> {
        getNext()
        val functionArgs = mutableListOf(expr())

        //Add additional parameters
        while (token == ',') {
            getNext()
            functionArgs.add(expr())
        }

        if (token != ')')
            throw ParseException("Function missing closing ')'")

        getNext()
        return functionArgs
    }

    private fun getNext() {
        token = lex.token
        tokval = lex.tokval
    }

    companion object {
        const val NUMBER = '0'
        const val CONST = 'c'
        const val FUNC = 'f'
    }
}
