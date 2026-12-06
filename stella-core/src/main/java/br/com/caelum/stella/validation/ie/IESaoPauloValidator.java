package br.com.caelum.stella.validation.ie;

import java.util.ArrayList;
import java.util.List;

import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.SimpleMessageProducer;
import br.com.caelum.stella.ValidationMessage;
import br.com.caelum.stella.validation.InvalidStateException;
import br.com.caelum.stella.validation.LogicOrComposedValidator;
import br.com.caelum.stella.validation.Validator;
import br.com.caelum.stella.validation.error.IEError;

public class IESaoPauloValidator implements Validator<String> {

	private final /*@ spec_public @*/ LogicOrComposedValidator<String> baseValidator;

	//@ public invariant this.baseValidator != null;

	/**
	 * Este considera, por padrão, que as cadeias estão formatadas e utiliza um
	 * {@linkplain SimpleMessageProducer} para geração de mensagens.
	 */
	/*@
	  @ public behavior
	  @   assignable \everything;
	  @   ensures this.baseValidator != null;
	  @   signals_only RuntimeException;
	  @*/
	public IESaoPauloValidator() {
		this(true);
	}

	/**
	 * O validador utiliza um {@linkplain SimpleMessageProducer} para geração de
	 * mensagens.
	 * 
	 * @param isFormatted
	 *            considerar cadeia formatada quando <code>true</code>
	 */
	/*@
	  @ public behavior
	  @   assignable \everything;
	  @   ensures this.baseValidator != null;
	  @   signals_only RuntimeException;
	  @*/
	public IESaoPauloValidator(boolean isFormatted) {
		this(new SimpleMessageProducer(), isFormatted);
	}

	/*@
	  @ public behavior
	  @   requires messageProducer != null;
	  @   assignable \everything;
	  @   ensures this.baseValidator != null;
	  @   ensures this.baseValidator.messageProducer == messageProducer;
	  @   ensures this.baseValidator.invalidFormat == IEError.INVALID_FORMAT;
	  @   signals_only RuntimeException;
	  @*/
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public IESaoPauloValidator(MessageProducer messageProducer, boolean isFormatted) {
		Class[] validatorClasses = { IESaoPauloComercioIndustriaValidator.class,
				IESaoPauloProdutorRuralValidator.class };
		this.baseValidator = new LogicOrComposedValidator<String>(messageProducer, isFormatted, validatorClasses);
		this.baseValidator.setInvalidFormat(IEError.INVALID_FORMAT);
	}

	/*@
	  @ also
	  @ public normal_behavior
	  @   requires value == null;
	  @   assignable \nothing;
	  @ also
	  @ public behavior
	  @   requires value != null;
	  @   assignable \everything;
	  @   signals (InvalidStateException e) e.getInvalidMessages() != null;
	  @   signals_only RuntimeException;
	  @*/
	@Override
	public void assertValid(/*@ nullable @*/ String value) {
		if (value != null) {
			baseValidator.assertValid(value);
		}
	}

	/*@
	  @ also
	  @ public normal_behavior
	  @   requires value == null;
	  @   assignable \nothing;
	  @   ensures \result != null;
	  @   ensures \result.isEmpty();
	  @ also
	  @ public behavior
	  @   requires value != null;
	  @   assignable \everything;
	  @   ensures \result != null;
	  @   signals_only RuntimeException;
	  @*/
	@Override
	public List<ValidationMessage> invalidMessagesFor(/*@ nullable @*/ String value) {
		List<ValidationMessage> result;
		if (value != null) {
			result = baseValidator.invalidMessagesFor(value);
		} else {
			result = new ArrayList<ValidationMessage>();
		}
		return result;
	}

	/*@
	  @ also
	  @ public behavior
	  @   requires object != null;
	  @   assignable \everything;
	  @   signals_only RuntimeException;
	  @*/
	@Override
	public boolean isEligible(/*@ nullable @*/ String object) {
		return baseValidator.isEligible(object);
	}

	/**
	 * @see Validator#generateRandomValid()
	 * @see LogicOrComposedValidator#generateRandomValid()
	 * @return uma inscrição estadual de comércio e indústria válida
	 */
	/*@
	  @ also
	  @ public behavior
	  @   assignable \everything;
	  @   ensures \result != null;
	  @   signals_only RuntimeException;
	  @*/
	@Override
	public String generateRandomValid() {
		return baseValidator.generateRandomValid();
	}
}
