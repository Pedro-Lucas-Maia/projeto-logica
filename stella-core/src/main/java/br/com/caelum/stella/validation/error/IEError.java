package br.com.caelum.stella.validation.error;

import br.com.caelum.stella.validation.InvalidValue;

/**
 * 
 * Representa possíveis erros durante validação de uma inscrição estadual
 * 
 * @author Leonardo Bessa
 */
//@ pure
public enum IEError implements InvalidValue {
    INVALID_CHECK_DIGITS, INVALID_DIGITS, INVALID_FORMAT, UNDEFINED_STATE;

    //@ public invariant this.name() != null;
    //@ public static invariant INVALID_CHECK_DIGITS != null;
    //@ public static invariant INVALID_DIGITS != null;
    //@ public static invariant INVALID_FORMAT != null;
    //@ public static invariant UNDEFINED_STATE != null;
}
