package br.com.caelum.stella.validation.error;

import br.com.caelum.stella.validation.InvalidValue;

/**
 * Representa possíveis erros na validação do tamanho de dígitos.
 * 
 * @author Leonardo Bessa
 */
public class LengthError implements InvalidValue {

    private final /*@ spec_public @*/ int validLength;

    //@ public invariant this.validLength >= 0;
    //-RAC@ public represents theHashCode = \java_math(31 + this.validLength);

    /**
     * @param validLength
     *            tamanho esperado para considerar válida a cadeia.
     */
    /*@
      @ public normal_behavior
      @   requires validLength >= 0;
      @   ensures this.validLength == validLength;
      @*/
    //@ pure
    public LengthError(int validLength) {
        this.validLength = validLength;
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result == \java_math(31 + this.validLength);
      @*/
    //@ pure
    //@ code_java_math
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + validLength;
        return result;
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures obj == this ==> \result;
      @   ensures !(obj instanceof LengthError) ==> !\result;
      @   ensures (obj != null && \erasure(\typeof(this)) != \erasure(\typeof(obj))) ==> !\result;
      @   ensures obj instanceof LengthError
      @             ==> (\result ==> this.validLength == ((LengthError) obj).validLength);
      @   ensures (obj != null && \typeof(this) == \typeof(obj))
      @             ==> (\result <==> this.validLength == ((LengthError) obj).validLength);
      @*/
    //@ pure
    @Override
    public boolean equals(/*@ nullable @*/ Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        LengthError other = (LengthError) obj;
        if (validLength != other.validLength) {
            return false;
        }
        return true;
    }

    /**
     * @return tamanho esperado para considerar válida a cadeia.
     */
    /*@
      @ public normal_behavior
      @   ensures \result == this.validLength;
      @*/
    //@ pure
    public int getValidLength() {
        return validLength;
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("INVALID_LENGTH");
      @*/
    //@ spec_pure
    public String name() {
        return "INVALID_LENGTH";
    }


}
