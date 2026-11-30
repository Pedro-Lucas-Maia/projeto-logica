package br.com.caelum.stella.inwords;

/**
 * Representa o formato utilizado para os números serem transformados em
 * extenso.
 * 
 * @author Victor dos Santos Pereira
 * @author Leonardo Bessa
 * 
 */
public interface FormatoDeExtenso {

    /**
     * @return A unidade no singular da parte inteira do número .
     */
    /*@
      @ public normal_behavior
      @   ensures \result != null;
      @*/
    //@ spec_pure
    String getUnidadeInteiraNoSingular();

    /**
     * @return A unidade no plural da parte inteira do número.
     */
    /*@
      @ public normal_behavior
      @   ensures \result != null;
      @*/
    //@ spec_pure
    String getUnidadeInteiraNoPlural();

    /**
     * @return A unidade no singular da parte decimal do número.
     */
    /*@
      @ public normal_behavior
      @   ensures \result != null;
      @*/
    //@ spec_pure
    String getUnidadeDecimalNoSingular();

    /**
     * @return A unidade no plural da parte decimal do número.
     */
    /*@
      @ public normal_behavior
      @   ensures \result != null;
      @*/
    //@ spec_pure
    String getUnidadeDecimalNoPlural();

    /**
     * @return A quantidade de casas decimais a serem consideradas na
     *         transfomação em extenso.
     */
    /*@
      @ public normal_behavior
      @   ensures \result >= 0;
      @*/
    //@ pure
    int getCasasDecimais();

}
