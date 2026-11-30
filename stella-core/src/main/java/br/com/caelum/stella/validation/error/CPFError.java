package br.com.caelum.stella.validation.error;

import br.com.caelum.stella.validation.InvalidValue;

/**
 * Representa possíveis erros na validação do CPF
 * 
 * @author Leonardo Bessa
 * @author Fabio Kung
 */
//@ pure
public enum CPFError implements InvalidValue {
    INVALID_CHECK_DIGITS, INVALID_DIGITS, REPEATED_DIGITS, INVALID_FORMAT;

    //@ public invariant this.name() != null;
    //@ public static invariant INVALID_CHECK_DIGITS != null;
    //@ public static invariant INVALID_DIGITS != null;
    //@ public static invariant REPEATED_DIGITS != null;
    //@ public static invariant INVALID_FORMAT != null;
}
