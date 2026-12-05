package br.com.caelum.stella.validation.ie;

import java.util.regex.Pattern;

import br.com.caelum.stella.DigitoGenerator;
import br.com.caelum.stella.DigitoPara;
import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.SimpleMessageProducer;

class IEPernambucoNovaValidator extends AbstractIEValidator {

	// 0321418-40
	public static final /*@ non_null @*/ Pattern FORMATED;

	public static final /*@ non_null @*/ Pattern UNFORMATED;

	/*@
	  @ ensures FORMATED != null;
	  @ ensures UNFORMATED != null;
	  @ static_initializer
	  @*/
	static {
		FORMATED = Pattern.compile("(\\d{7})[-](\\d{2})");
		UNFORMATED = Pattern.compile("(\\d{7})(\\d{2})");
	}

	/**
	 * Este considera, por padrão, que as cadeias estão formatadas e utiliza um
	 * {@linkplain SimpleMessageProducer} para geração de mensagens.
	 */
	/*@
	  @ public normal_behavior
	  @   assignable \nothing;
	  @   ensures this.isFormatted;
	  @   ensures this.baseValidator != null;
	  @*/
	//@ pure
	public IEPernambucoNovaValidator() {
		super(true);
	}

	/**
	 * O validador utiliza um {@linkplain SimpleMessageProducer} para geração de
	 * mensagens.
	 * 
	 * @param isFormatted
	 *            considerar cadeia formatada quando <code>true</code>
	 */
	/*@
	  @ public normal_behavior
	  @   assignable \nothing;
	  @   ensures this.isFormatted == isFormatted;
	  @   ensures this.baseValidator != null;
	  @*/
	//@ pure
	public IEPernambucoNovaValidator(boolean isFormatted) {
		super(isFormatted);
	}

	/*@
	  @ public normal_behavior
	  @   requires messageProducer != null;
	  @   assignable \nothing;
	  @   ensures this.isFormatted == isFormatted;
	  @   ensures this.baseValidator != null;
	  @   ensures this.baseValidator.messageProducer == messageProducer;
	  @*/
	//@ pure
	public IEPernambucoNovaValidator(MessageProducer messageProducer, boolean isFormatted) {
		super(messageProducer, isFormatted);
	}

	/*@
	  @ also
	  @ protected normal_behavior
	  @   assignable \nothing;
	  @   ensures \result == UNFORMATED;
	  @*/
	//@ spec_pure
	@Override
	protected Pattern getUnformattedPattern() {
		return UNFORMATED;
	}

	/*@
	  @ also
	  @ protected normal_behavior
	  @   assignable \nothing;
	  @   ensures \result == FORMATED;
	  @*/
	//@ spec_pure
	@Override
	protected Pattern getFormattedPattern() {
		return FORMATED;
	}

	/*@
	  @ also
	  @ protected behavior
	  @   requires unformattedIE != null;
	  @   assignable \everything;
	  @   signals_only RuntimeException;
	  @*/
	@Override
	protected boolean hasValidCheckDigits(String unformattedIE) {
		String iESemDigito = unformattedIE.substring(0, unformattedIE.length() - 2);
		String digitos = unformattedIE.substring(unformattedIE.length() - 2);
		String digitosCalculados = calculaDigitos(iESemDigito);

		return digitos.equals(digitosCalculados);
	}

	/*@
	  @ private behavior
	  @   requires iESemDigito != null;
	  @   assignable \everything;
	  @   ensures \result != null;
	  @   signals_only RuntimeException;
	  @*/
	private String calculaDigitos(String iESemDigito) {
		DigitoPara digitoPara = new DigitoPara(iESemDigito);
		digitoPara.complementarAoModulo().trocandoPorSeEncontrar("0", 10, 11);

		String digito1 = digitoPara.calcula();
		digitoPara.addDigito(digito1);
		String digito2 = digitoPara.calcula();

		return digito1 + digito2;
	}

	/*@
	  @ also
	  @ public behavior
	  @   assignable \everything;
	  @   ensures \result != null;
	  @   signals_only RuntimeException;
	  @*/
	@Override
	public String generateRandomValid() {
		final String ieSemDigitos = new DigitoGenerator().generate(7);
		final String ieComDigitos = ieSemDigitos + calculaDigitos(ieSemDigitos);
		if (isFormatted) {
			return super.format(ieComDigitos, "#######-##");
		}
		return ieComDigitos;
	}
}
