package br.com.caelum.stella.inwords;

/**
 * @author Victor dos Santos Pereira
 * @author Leonardo Bessa
 * 
 */
public class FormatoDeReal implements FormatoDeExtenso {

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("centavos");
      @*/
    //@ spec_pure
    public String getUnidadeDecimalNoPlural() {
        return "centavos";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("centavo");
      @*/
    //@ spec_pure
    public String getUnidadeDecimalNoSingular() {
        return "centavo";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("real");
      @*/
    //@ spec_pure
    public String getUnidadeInteiraNoSingular() {
        return "real";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("reais");
      @*/
    //@ spec_pure
    public String getUnidadeInteiraNoPlural() {
        return "reais";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result == 2;
      @*/
    //@ pure
    public int getCasasDecimais() {
        return 2;
    }

}
