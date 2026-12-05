package br.com.caelum.stella.validation.ie;

import java.util.regex.Pattern;

import br.com.caelum.stella.DigitoGenerator;
import br.com.caelum.stella.DigitoPara;
import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.SimpleMessageProducer;

/**
 * <p>
 * Documentação de referência:
 * </p>
 * <a href="http://www.pfe.fazenda.sp.gov.br/consist_ie.shtm">Secretaria da
 * Fazenda do Estado de São Paulo</a>
 * <a href="http://www.sintegra.gov.br/Cad_Estados/cad_MA.html">SINTEGRA -
 * ROTEIRO DE CRÍTICA DA INSCRIÇÃO ESTADUAL </a>
 * 
 * @author Leonardo Bessa
 * 
 */
public class IEMaranhaoValidator extends AbstractIEValidator {

	/*
	 * Formato: 8 dígitos (empresa)+1 dígito verificador Exemplo:
	 */

	public static final /*@ non_null @*/ Pattern FORMATED;

	public static final /*@ non_null @*/ Pattern UNFORMATED;

	/*@
	  @ ensures FORMATED != null;
	  @ ensures UNFORMATED != null;
	  @ static_initializer
	  @*/
	static {
		FORMATED = Pattern.compile("12\\.\\d{3}\\.?\\d{3}-\\d{1}");
		UNFORMATED = Pattern.compile("(12)\\d{7}");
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
	public IEMaranhaoValidator() {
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
	public IEMaranhaoValidator(boolean isFormatted) {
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
	public IEMaranhaoValidator(MessageProducer messageProducer, boolean isFormatted) {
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
		String iESemDigito = unformattedIE.substring(0, unformattedIE.length() - 1);
		String digito = unformattedIE.substring(unformattedIE.length() - 1);

		String digitoCalculado = calculaDigito(iESemDigito);

		return digito.equals(digitoCalculado);
	}

	/*@
	  @ private behavior
	  @   requires iESemDigito != null;
	  @   assignable \everything;
	  @   ensures \result != null;
	  @   signals_only RuntimeException;
	  @*/
	private String calculaDigito(String iESemDigito) {
		DigitoPara digitoPara = new DigitoPara(iESemDigito);
		digitoPara.complementarAoModulo().trocandoPorSeEncontrar("0", 10, 11);

		return digitoPara.calcula();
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
		final String ieSemDigito = "12" + new DigitoGenerator().generate(6);
		final String ieComDigito = ieSemDigito + calculaDigito(ieSemDigito);
		if (isFormatted) {
			return super.format(ieComDigito, "##.###.###-#");
		}
		return ieComDigito;
	}
}
