package br.com.caelum.stella.validation.error;

import br.com.caelum.stella.validation.InvalidValue;

/**
 * Representa possíveis erros na validação do Renavam
 * 
 * @author Rafael Carvalho
 */
//@ pure
public enum RenavamError implements InvalidValue {

    INVALID_FORMAT, INVALID_CHECK_DIGIT, INVALID_DIGITS;

    //@ public invariant this.name() != null;
    //@ public static invariant INVALID_FORMAT != null;
    //@ public static invariant INVALID_CHECK_DIGIT != null;
    //@ public static invariant INVALID_DIGITS != null;
}
