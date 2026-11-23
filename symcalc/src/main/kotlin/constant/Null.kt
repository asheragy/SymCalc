package org.cerion.symcalc.constant

import org.cerion.symcalc.expression.ConstExpr

/** Result of an expression that has no value, such as SetDelayed. */
class Null : ConstExpr() {
    override fun toString(): String = "Null"
}
