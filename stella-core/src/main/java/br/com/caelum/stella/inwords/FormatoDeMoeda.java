package br.com.caelum.stella.inwords;

import java.util.Locale;

/**
 * Representa o formato para números utilizando a moeda de acordo com o país
 * passado por parâmetro.
 *
 * @author <a href="mailto:hprange@gmail.com">Henrique Prange</a>
 */
public class FormatoDeMoeda implements FormatoDeExtenso {
	private final /*@ spec_public @*/ FormatoDeExtenso formato;

	//@ public invariant this.formato != null;
	//@ public invariant (this.formato instanceof FormatoDeDolar) || (this.formato instanceof FormatoDeReal);

	/*@
	  @ public behavior
	  @   requires locale != null;
	  @   requires isLocaleUS(locale);
	  @   assignable \nothing;
	  @   ensures this.formato instanceof FormatoDeDolar;
	  @   signals_only RuntimeException;
	  @ also
	  @ public behavior
	  @   requires locale != null;
	  @   requires !isLocaleUS(locale);
	  @   requires isLocalePtBR(locale);
	  @   assignable \nothing;
	  @   ensures this.formato instanceof FormatoDeReal;
	  @   signals_only RuntimeException;
	  @ also
	  @ public exceptional_behavior
	  @   requires locale == null;
	  @   assignable \nothing;
	  @   signals_only IllegalArgumentException;
	  @ also
	  @ public exceptional_behavior
	  @   requires locale != null;
	  @   requires !isLocaleUS(locale) && !isLocalePtBR(locale);
	  @   assignable \nothing;
	  @   signals_only RuntimeException;
	  @*/
	public FormatoDeMoeda(/*@ nullable @*/ Locale locale) {
		if (locale == null) {
			throw new IllegalArgumentException("Não foi possível determinar a moeda para um locale nulo");
		}
		if (isLocaleUS(locale)) {
			formato = new FormatoDeDolar();
		} else if (isLocalePtBR(locale)) {
			formato = new FormatoDeReal();
		} else {
			String pais = locale.getDisplayCountry(Messages.LOCALE_PT_BR);

			throw new IllegalArgumentException("Não foi possível determinar a moeda para o país " + pais);
		}
	}

	/*@
	  @ private normal_behavior
	  @   requires locale == Locale.US;
	  @   assignable \nothing;
	  @   ensures \result;
	  @ also
	  @ private behavior
	  @   requires locale != null;
	  @   assignable \nothing;
	  @   ensures (locale == Locale.US) ==> \result;
	  @   signals_only RuntimeException;
	  @*/
	//@ spec_pure
	private static /*@ spec_public @*/ boolean isLocaleUS(Locale locale) {
		if (locale == Locale.US) {
			return true;
		}
		return "en".equals(locale.getLanguage())
				&& "US".equals(locale.getCountry())
				&& locale.getVariant().isEmpty();
	}

	/*@
	  @ private normal_behavior
	  @   requires locale == Messages.LOCALE_PT_BR;
	  @   assignable \nothing;
	  @   ensures \result;
	  @ also
	  @ private behavior
	  @   requires locale != null;
	  @   assignable \nothing;
	  @   ensures (locale == Messages.LOCALE_PT_BR) ==> \result;
	  @   signals_only RuntimeException;
	  @*/
	//@ spec_pure
	private static /*@ spec_public @*/ boolean isLocalePtBR(Locale locale) {
		if (locale == Messages.LOCALE_PT_BR) {
			return true;
		}
		return "pt".equals(locale.getLanguage())
				&& "BR".equals(locale.getCountry())
				&& locale.getVariant().isEmpty();
	}

	/*@
	  @ also
	  @ public normal_behavior
	  @   ensures \result != null;
	  @   ensures (this.formato instanceof FormatoDeDolar) ==> \result.equals("cent");
	  @   ensures !(this.formato instanceof FormatoDeDolar) ==> \result.equals("centavo");
	  @*/
	//@ spec_pure
	@Override
	public String getUnidadeDecimalNoSingular() {
		if (formato instanceof FormatoDeDolar) {
			return ((FormatoDeDolar) formato).getUnidadeDecimalNoSingular();
		}
		return ((FormatoDeReal) formato).getUnidadeDecimalNoSingular();
	}

	/*@
	  @ also
	  @ public normal_behavior
	  @   ensures \result != null;
	  @   ensures (this.formato instanceof FormatoDeDolar) ==> \result.equals("cents");
	  @   ensures !(this.formato instanceof FormatoDeDolar) ==> \result.equals("centavos");
	  @*/
	//@ spec_pure
	@Override
	public String getUnidadeDecimalNoPlural() {
		if (formato instanceof FormatoDeDolar) {
			return ((FormatoDeDolar) formato).getUnidadeDecimalNoPlural();
		}
		return ((FormatoDeReal) formato).getUnidadeDecimalNoPlural();
	}

	/*@
	  @ also
	  @ public normal_behavior
	  @   ensures \result != null;
	  @   ensures (this.formato instanceof FormatoDeDolar) ==> \result.equals("dollar");
	  @   ensures !(this.formato instanceof FormatoDeDolar) ==> \result.equals("real");
	  @*/
	//@ spec_pure
	@Override
	public String getUnidadeInteiraNoSingular() {
		if (formato instanceof FormatoDeDolar) {
			return ((FormatoDeDolar) formato).getUnidadeInteiraNoSingular();
		}
		return ((FormatoDeReal) formato).getUnidadeInteiraNoSingular();
	}

	/*@
	  @ also
	  @ public normal_behavior
	  @   ensures \result != null;
	  @   ensures (this.formato instanceof FormatoDeDolar) ==> \result.equals("dollars");
	  @   ensures !(this.formato instanceof FormatoDeDolar) ==> \result.equals("reais");
	  @*/
	//@ spec_pure
	@Override
	public String getUnidadeInteiraNoPlural() {
		if (formato instanceof FormatoDeDolar) {
			return ((FormatoDeDolar) formato).getUnidadeInteiraNoPlural();
		}
		return ((FormatoDeReal) formato).getUnidadeInteiraNoPlural();
	}

	/*@
	  @ also
	  @ public normal_behavior
	  @   ensures \result == 2;
	  @*/
	//@ pure
	@Override
	public int getCasasDecimais() {
		if (formato instanceof FormatoDeDolar) {
			return ((FormatoDeDolar) formato).getCasasDecimais();
		}
		return ((FormatoDeReal) formato).getCasasDecimais();
	}
}
