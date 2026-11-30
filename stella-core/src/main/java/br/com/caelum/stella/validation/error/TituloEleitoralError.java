package br.com.caelum.stella.validation.error;

import br.com.caelum.stella.validation.InvalidValue;

/**
 * 
 * Representa possíveis erros do Titulo de Eleitor.
 * 
 * @author Leonardo Bessa
 */
//@ pure
public enum TituloEleitoralError implements InvalidValue {
    INVALID_CHECK_DIGITS, INVALID_FORMAT, INVALID_DIGITS, INVALID_CODIGO_DE_ESTADO;

    //@ public invariant this.name() != null;
    //@ public static invariant INVALID_CHECK_DIGITS != null;
    //@ public static invariant INVALID_FORMAT != null;
    //@ public static invariant INVALID_DIGITS != null;
    //@ public static invariant INVALID_CODIGO_DE_ESTADO != null;
}
