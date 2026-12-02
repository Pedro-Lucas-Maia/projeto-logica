package br.com.caelum.stella.tinytype;

import br.com.caelum.stella.format.CEPFormatter;

/**
 * @author Edenir Norberto Anschau
 *
 */
public class CEP {

    private final /*@ spec_public @*/ String numero; //@ in objectState;
    //@ maps numero.privateState \into privateState;

    private final /*@ spec_public @*/ String numeroFormatado; //@ in objectState;

    //@ public invariant this.numero != null;
    //@ public invariant this.numeroFormatado != null;
    //@ public represents modelString = this.numeroFormatado.chars;
    //-RAC@ public represents theHashCode = \java_math(31 + this.numero.theHashCode);

    /*@
      @ public behavior
      @   requires numero != null;
      @   assignable \everything;
      @   ensures this.numero != null;
      @   ensures this.numeroFormatado != null;
      @   ensures (this.numeroFormatado == numero) || (this.numero == numero);
      @   signals_only RuntimeException;
      @*/
    public CEP(String numero) {
        CEPFormatter formatador = new CEPFormatter();
        if (formatador.isFormatted(numero)) {
            this.numero = formatador.unformat(numero);
            this.numeroFormatado = numero;
        } else if (formatador.canBeFormatted(numero)) {
            this.numero = numero;
            this.numeroFormatado = formatador.format(numero);
        } else {
            this.numero = this.numeroFormatado = numero;
        }
    }

    /*@
      @ public normal_behavior
      @   ensures \result == this.numero;
      @*/
    //@ pure
    public String getNumero() {
        return numero;
    }

    /*@
      @ public normal_behavior
      @   ensures \result == this.numeroFormatado;
      @*/
    //@ pure
    public String getNumeroFormatado() {
        return numeroFormatado;
    }

    /*@
      @ also
      @ public normal_behavior
      @   assignable privateState;
      @   ensures \result == \java_math(31 + this.numero.theHashCode);
      @*/
    //@ code_java_math
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + numero.hashCode();
        return result;
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures obj == this ==> \result;
      @   ensures !(obj instanceof CEP) ==> !\result;
      @   ensures (obj != null && \erasure(\typeof(this)) != \erasure(\typeof(obj))) ==> !\result;
      @   ensures (obj != null && \typeof(this) == \typeof(obj))
      @             ==> (\result <==> this.numero.equals(((CEP) obj).numero));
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
        final CEP other = (CEP) obj;
        if (!numero.equals(other.numero)) {
            return false;
        }
        return true;
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result == this.numeroFormatado;
      @*/
    //@ pure
    @Override
    public String toString() {
        return getNumeroFormatado();
    }

}