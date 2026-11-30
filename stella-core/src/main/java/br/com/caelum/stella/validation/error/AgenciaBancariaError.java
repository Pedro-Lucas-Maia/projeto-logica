package br.com.caelum.stella.validation.error;

import br.com.caelum.stella.validation.InvalidValue;

//@ pure
public enum AgenciaBancariaError implements InvalidValue {
	INVALID_CHECK_DIGIT, CHECK_DIGIT_NOT_FOUND, INVALID_FORMAT;

	//@ public invariant this.name() != null;
	//@ public static invariant INVALID_CHECK_DIGIT != null;
	//@ public static invariant CHECK_DIGIT_NOT_FOUND != null;
	//@ public static invariant INVALID_FORMAT != null;
}
