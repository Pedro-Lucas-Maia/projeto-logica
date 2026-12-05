package br.com.caelum.stella.tinytype;

import br.com.caelum.stella.format.CNPJFormatter;
import br.com.caelum.stella.validation.CNPJValidator;

/**
 * Representa um Cadastro Nacional da Pessoa Jurídica - CNPJ.
 *
 * @author leobessa
 */
public final class CNPJ {

    /**
     * Número do CNPJ. Possui apenas os caracteres numéricos.
     */
    private final /*@ spec_public @*/ String numero; //@ in objectState;
    //@ maps numero.privateState \into privateState;

    /**
     * Número do CNPJ. No formato dd.ddd.ddd/dddd-dd .
     */
    private final /*@ spec_public @*/ String numeroFormatado; //@ in objectState;

    //@ public invariant this.numero != null;
    //@ public invariant this.numeroFormatado != null;
    //@ public represents modelString = this.numeroFormatado.chars;
    //-RAC@ public represents theHashCode = \java_math(31 + this.numero.theHashCode);

    /**
     * Constrói um CPF com o número especificado. Se o número contiver 
     * apenas caracteres numéricos ou estiver no formato dd.ddd.ddd/dddd-dd,
     * ele é guardado com e sem formatação nos respectivos atributos.
     * Caso contrário, ele guarda o parâmetro como passado em ambos os atributos.
     * 
     * @param numero número do CPF.
     */
    /*@
      @ public behavior
      @   requires numero != null;
      @   assignable \everything;
      @   ensures this.numero != null;
      @   ensures this.numeroFormatado != null;
      @   ensures (this.numeroFormatado == numero) || (this.numero == numero);
      @   signals_only RuntimeException;
      @*/
    public CNPJ(String numero) {
        CNPJFormatter formatador = new CNPJFormatter();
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

    /**
     * Retorna o número do CNPJ apenas com os caracteres numéricos.
     * 
     * @return número do CNPJ.
     */
    /*@
      @ public normal_behavior
      @   ensures \result == this.numero;
      @*/
    //@ pure
    public String getNumero() {
        return numero;
    }

    /**
     * Retorna o número do CNPJ no formato dd.ddd.ddd/dddd-dd .
     * 
     * @return número do CNPJ no formato dd.ddd.ddd/dddd-dd .
     */
    /*@
      @ public normal_behavior
      @   ensures \result == this.numeroFormatado;
      @*/
    //@ pure
    public String getNumeroFormatado() {
        return numeroFormatado;
    }

    /**
     * Retorna se o número do CNPJ é válido. O resultado é <code>true</code>
     * se os dígitos verificadores estão de acordo com a regra de cálculo.
     * 
     * @return se o número do CNPJ é valido.
     * 
     * @see CNPJValidator
     */
    /*@
      @ public behavior
      @   assignable \everything;
      @   signals_only RuntimeException;
      @*/
    public boolean isValid() {
        return new CNPJValidator().invalidMessagesFor(numero).isEmpty();
    }

    /**
     * Retorna uma representação em string desse CNPJ. A intenção desse método
     * é ser usado para impressão e retorna o número no formato dd.ddd.ddd/dddd-dd .
     * 
     * @return número do CNPJ no formato dd.ddd.ddd/dddd-dd .
     */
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

    /**
     * Retorna um hash code para esse CPNJ.
     * 
     * @return um valor de hash code para esse objeto.
     */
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

    /**
     * Compara esse <code>CNPJ</code> ao <code>Object</code> 
     * especificado.  O resultado é <code>true</code> se e só se
     * o argumento é um objeto <code>CNPJ</code> com o mesmo número.
     * 
     * @param obj o objeto a ser comparado
     * @return <code>true</code> se esse objeto é igual a <code>obj</code>;
     * <code>false</code> caso contrário.
     */
    /*@
      @ also
      @ public normal_behavior
      @   ensures obj == this ==> \result;
      @   ensures !(obj instanceof CNPJ) ==> !\result;
      @   ensures (obj != null && \erasure(\typeof(this)) != \erasure(\typeof(obj))) ==> !\result;
      @   ensures (obj != null && \typeof(this) == \typeof(obj))
      @             ==> (\result <==> this.numero.equals(((CNPJ) obj).numero));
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
        final CNPJ other = (CNPJ) obj;
        if (!numero.equals(other.numero)) {
            return false;
        }
        return true;
    }

}
