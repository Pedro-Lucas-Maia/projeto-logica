package br.com.caelum.stella.validation.ie;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.swing.text.MaskFormatter;

import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.ValidationMessage;
import br.com.caelum.stella.validation.BaseValidator;
import br.com.caelum.stella.validation.InvalidStateException;
import br.com.caelum.stella.validation.InvalidValue;
import br.com.caelum.stella.validation.Validator;
import br.com.caelum.stella.validation.error.IEError;

public abstract class AbstractIEValidator implements Validator<String> {

	protected final /*@ spec_public @*/ boolean isFormatted;
	private final /*@ spec_public @*/ BaseValidator baseValidator;

	//@ public invariant this.baseValidator != null;

	/*@
	  @ public normal_behavior
	  @   assignable \nothing;
	  @   ensures this.isFormatted;
	  @   ensures this.baseValidator != null;
	  @*/
	//@ pure
	public AbstractIEValidator() {
		this(true);
	}

	/*@
	  @ public normal_behavior
	  @   assignable \nothing;
	  @   ensures this.isFormatted == isFormatted;
	  @   ensures this.baseValidator != null;
	  @*/
	//@ pure
	public AbstractIEValidator(boolean isFormatted) {
		this.isFormatted = isFormatted;
		this.baseValidator = new BaseValidator();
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
	public AbstractIEValidator(MessageProducer messageProducer, boolean isFormatted) {
		this.baseValidator = new BaseValidator(messageProducer);
		this.isFormatted = isFormatted;
	}

	/*@
	  @ private normal_behavior
	  @   requires IE == null;
	  @   assignable \nothing;
	  @   ensures \result != null;
	  @   ensures \result.isEmpty();
	  @ also
	  @ private behavior
	  @   assignable \everything;
	  @   ensures \result != null;
	  @   ensures \result.size() >= 0;
	  @   ensures (\forall \bigint k; 0 <= k && k < \result.values.length; \result.values[k] != null);
	  @   signals_only RuntimeException;
	  @*/
	private List<InvalidValue> getInvalidValues(/*@ nullable @*/ String IE) {
		if (IE == null) {
			return new ArrayList<InvalidValue>();
		}
		List<InvalidValue> formatErrors = new ArrayList<InvalidValue>();
		String unformattedIE = checkForCorrectFormat(IE, formatErrors);
		if (!formatErrors.isEmpty()) {
			List<InvalidValue> result = new ArrayList<InvalidValue>();
			result.add(this.isFormatted ? IEError.INVALID_FORMAT : IEError.INVALID_DIGITS);
			return result;
		}
		boolean validDigits = hasValidCheckDigits(unformattedIE);
		List<InvalidValue> result = new ArrayList<InvalidValue>();
		if (!validDigits) {
			result.add(IEError.INVALID_CHECK_DIGITS);
		}
		return result;
	}

	/*@
	  @ protected behavior
	  @   requires ie != null;
	  @   requires errors != null;
	  @   assignable \everything;
	  @   ensures \result != null;
	  @   signals_only RuntimeException;
	  @*/
	protected String checkForCorrectFormat(String ie, List<InvalidValue> errors) {
		String unformatedIE;
		if (isFormatted) {
			if (!(getFormattedPattern().matcher(ie).matches())) {
				errors.add(IEError.INVALID_FORMAT);
			}
			unformatedIE = ie.replaceAll("\\D", "");
		} else {
			if (!getUnformattedPattern().matcher(ie).matches()) {
				errors.add(IEError.INVALID_DIGITS);
			}
			unformatedIE = ie;
		}
		return unformatedIE;
	}

	/*@
	  @ protected normal_behavior
	  @   assignable \nothing;
	  @   ensures \result != null;
	  @*/
	//@ spec_pure
	protected abstract Pattern getUnformattedPattern();

	/*@
	  @ protected normal_behavior
	  @   assignable \nothing;
	  @   ensures \result != null;
	  @*/
	//@ spec_pure
	protected abstract Pattern getFormattedPattern();

	/*@
	  @ also
	  @ public behavior
	  @   requires value != null;
	  @   assignable \everything;
	  @   signals_only RuntimeException;
	  @*/
	@Override
	public boolean isEligible(/*@ nullable @*/ String value) {
		boolean result;
		if (isFormatted) {
			result = getFormattedPattern().matcher(value).matches();
		} else {
			result = getUnformattedPattern().matcher(value).matches();
		}
		return result;
	}

	/*@
	  @ also
	  @ public normal_behavior
	  @   requires IE == null;
	  @   assignable \nothing;
	  @ also
	  @ public behavior
	  @   requires IE != null;
	  @   assignable \everything;
	  @   signals (InvalidStateException e) e.getInvalidMessages() != null;
	  @   signals_only RuntimeException;
	  @*/
	@Override
	public void assertValid(/*@ nullable @*/ String IE) {
		baseValidator.assertValid(getInvalidValues(IE));
	}

	/*@
	  @ also
	  @ public normal_behavior
	  @   requires IE == null;
	  @   assignable \nothing;
	  @   ensures \result != null;
	  @   ensures \result.isEmpty();
	  @ also
	  @ public behavior
	  @   requires IE != null;
	  @   assignable \everything;
	  @   ensures \result != null;
	  @   signals_only RuntimeException;
	  @*/
	@Override
	public List<ValidationMessage> invalidMessagesFor(/*@ nullable @*/ String IE) {
		return baseValidator.generateValidationMessages(getInvalidValues(IE));
	}

	/*@
	  @ protected behavior
	  @   requires value != null;
	  @   assignable \everything;
	  @   signals_only RuntimeException;
	  @*/
	protected abstract boolean hasValidCheckDigits(String value);

	/*@
	  @ protected behavior
	  @   requires value != null;
	  @   requires pattern != null;
	  @   requires validCharacters != null;
	  @   assignable \everything;
	  @   ensures \result != null;
	  @   signals_only RuntimeException;
	  @*/
	protected String format(String value, String pattern, String validCharacters) {
		try {
			final MaskFormatter formatador = new MaskFormatter(pattern);
			formatador.setValidCharacters(validCharacters);
			formatador.setValueContainsLiteralCharacters(false);
			/*@ nullable @*/ String formatted = formatador.valueToString(value);
			if (formatted == null) {
				throw new RuntimeException("Valor gerado não bate com o padrão: " + value);
			}
			return formatted;
		} catch (ParseException e) {
			throw new RuntimeException("Valor gerado não bate com o padrão: " + value, e);
		}
	}

	/*@
	  @ protected behavior
	  @   requires value != null;
	  @   requires pattern != null;
	  @   assignable \everything;
	  @   ensures \result != null;
	  @   signals_only RuntimeException;
	  @*/
	protected String format(String value, String pattern) {
		return this.format(value, pattern, "1234567890");
	}
}