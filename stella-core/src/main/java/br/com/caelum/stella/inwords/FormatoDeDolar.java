package br.com.caelum.stella.inwords;

/**
 * Representa o formato para números em dólares com até duas casas decimais.
 *
 * @author <a href="mailto:hprange@gmail.com">Henrique Prange</a>
 */
public class FormatoDeDolar implements FormatoDeExtenso {
    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("dollar");
      @*/
    //@ spec_pure
	@Override
    public String getUnidadeInteiraNoSingular() {
        return "dollar";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("dollars");
      @*/
    //@ spec_pure
	@Override
    public String getUnidadeInteiraNoPlural() {
        return "dollars";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("cent");
      @*/
    //@ spec_pure
	@Override
    public String getUnidadeDecimalNoSingular() {
        return "cent";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result.equals("cents");
      @*/
    //@ spec_pure
	@Override
	public String getUnidadeDecimalNoPlural() {
        return "cents";
    }

    /*@
      @ also
      @ public normal_behavior
      @   ensures \result == 2;
      @*/
    //@ pure
	@Override
    public int getCasasDecimais() {
        return 2;
    }
}
