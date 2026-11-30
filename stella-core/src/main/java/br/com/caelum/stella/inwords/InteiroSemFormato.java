package br.com.caelum.stella.inwords;

/**
 * Representa o formato para um número inteiro por extenso, sem tipo de unidade.
 * Ou seja, números são escritos simplesmente como "dois", "vinte e três" ou
 * "um mil quatrocentos e noventa e dois"
 * 
 * 
 * @author Leonardo Garcia Fischer
 * 
 */
public class InteiroSemFormato implements FormatoDeExtenso {

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.isEmpty();
      @*/
    //@ spec_pure
    public String getUnidadeDecimalNoPlural() {
        return "";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.isEmpty();
      @*/
    //@ spec_pure
    public String getUnidadeDecimalNoSingular() {
        return "";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.isEmpty();
      @*/
    //@ spec_pure
    public String getUnidadeInteiraNoSingular() {
        return "";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.isEmpty();
      @*/
    //@ spec_pure
    public String getUnidadeInteiraNoPlural() {
        return "";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result == 1;
      @*/
    //@ pure
    public int getCasasDecimais() {
        return 1;
    }

}
