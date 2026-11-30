package br.com.caelum.stella.inwords;

/**
 * Representa o formato de para números inteiros com precisão de miléssimos.
 * 
 * 
 * @author Victor dos Santos Pereira
 * @author Leonardo Bessa
 * 
 */
public class FormatoDeInteiro implements FormatoDeExtenso {

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("milésimos");
      @*/
    //@ spec_pure
    public String getUnidadeDecimalNoPlural() {
        return "milésimos";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("milésimo");
      @*/
    //@ spec_pure
    public String getUnidadeDecimalNoSingular() {
        return "milésimo";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("inteiro");
      @*/
    //@ spec_pure
    public String getUnidadeInteiraNoSingular() {
        return "inteiro";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("inteiros");
      @*/
    //@ spec_pure
    public String getUnidadeInteiraNoPlural() {
        return "inteiros";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result == 3;
      @*/
    //@ pure
    public int getCasasDecimais() {
        return 3;
    }

}
