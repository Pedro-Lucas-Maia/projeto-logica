package br.com.caelum.stella.validation;

import br.com.caelum.stella.DigitoGenerator;
import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.SimpleMessageProducer;
import br.com.caelum.stella.ValidationMessage;
import br.com.caelum.stella.validation.error.AgenciaBancariaError;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Representa um validador de agencia bancária.
 * 
 * @author Thiago Nascimento
 */
public class AgenciaBancariaValidator implements Validator<String> {

	public static final /*@ non_null @*/ Pattern COM_DV;
    public static final /*@ non_null @*/ Pattern SEM_DV;

	/*@
	  @ ensures COM_DV != null;
	  @ ensures SEM_DV != null;
	  @ static_initializer
	  @*/
	static {
		COM_DV = Pattern.compile("(\\d+)\\-([\\dX])");
		SEM_DV = Pattern.compile("\\d+");
	}
	
    private final /*@ spec_public @*/ boolean isComDigito;
    private final /*@ spec_public @*/ MessageProducer messageProducer;

	//@ public invariant this.messageProducer != null;
    
	/*@
	  @ public normal_behavior
	  @   assignable \nothing;
	  @   ensures this.isComDigito;
	  @   ensures this.messageProducer != null;
	  @   ensures this.messageProducer instanceof SimpleMessageProducer;
	  @*/
	//@ pure
    public AgenciaBancariaValidator() {
    	this(true);
	}
    
	/*@
	  @ public normal_behavior
	  @   assignable \nothing;
	  @   ensures this.isComDigito == isComDigito;
	  @   ensures this.messageProducer != null;
	  @   ensures this.messageProducer instanceof SimpleMessageProducer;
	  @*/
	//@ pure
	public AgenciaBancariaValidator(boolean isComDigito) {
		this.messageProducer = new SimpleMessageProducer();
		this.isComDigito = isComDigito;
	}

	/*@
	  @ also
	  @ public behavior
	  @   assignable \everything;
	  @   signals (InvalidStateException e) e.getInvalidMessages() != null;
	  @   signals_only RuntimeException;
	  @*/
	@Override
	public void assertValid(/*@ nullable @*/ String agencia) {
		
		List<ValidationMessage> errors = this.invalidMessagesFor(agencia);
		
		if (!errors.isEmpty()) {
			throw new InvalidStateException(errors);
	    }
	}

	/*@
	  @ also
	  @ public behavior
	  @   assignable \everything;
	  @   ensures \result != null;
	  @   signals_only RuntimeException;
	  @*/
	@Override
	public List<ValidationMessage> invalidMessagesFor(/*@ nullable @*/ String agencia) {
		
		List<ValidationMessage> errors = new ArrayList<ValidationMessage>();
		
		if (agencia != null && this.isEligible(agencia)) {
			
			if (this.isComDigito) {
				
				Matcher matcher = COM_DV.matcher(agencia);
				
				if (!matcher.find()) {
					throw new InvalidStateException(this.messageProducer.getMessage(AgenciaBancariaError.INVALID_FORMAT));
				}
				
				/*@ nullable @*/ String grupoAgencia = matcher.group(1);
				/*@ nullable @*/ String dvInformado = matcher.group(2);
				if (grupoAgencia == null || dvInformado == null) {
					throw new InvalidStateException(this.messageProducer.getMessage(AgenciaBancariaError.INVALID_FORMAT));
				}
				String dvComputado = this.computarDigitoVerificador(grupoAgencia);
				
				if (!dvInformado.equals(dvComputado)) {
					errors.add(this.messageProducer.getMessage(AgenciaBancariaError.INVALID_CHECK_DIGIT));	
				}
				
			} else {
				errors.add(this.messageProducer.getMessage(AgenciaBancariaError.CHECK_DIGIT_NOT_FOUND));
			}
			
		} else {
			errors.add(this.messageProducer.getMessage(AgenciaBancariaError.INVALID_FORMAT));
		}
		
		return errors;
	}

	/*@
	  @ also
	  @ public normal_behavior
	  @   requires value == null;
	  @   assignable \nothing;
	  @   ensures !\result;
	  @ also
	  @ public behavior
	  @   requires value != null;
	  @   assignable \everything;
	  @   signals_only RuntimeException;
	  @*/
	@Override
	public boolean isEligible(/*@ nullable @*/ String value) {
		
		if (value == null || value.trim().isEmpty()) {
			return false;
		}
		
		return this.isComDigito ? 
				COM_DV.matcher(value).matches() : SEM_DV.matcher(value).matches();
	}

	/*@
	  @ also
	  @ public normal_behavior
	  @   assignable DigitoGenerator.RANDOM.content;
	  @   ensures \result != null;
	  @   ensures \result.length() == 6;
	  @   ensures \result.charAt(4) == '-';
	  @*/
	@Override
	public String generateRandomValid() {
		final String agenciaSemDigitos = new DigitoGenerator().generate(4);
		final String dv = this.computarDigitoVerificador(agenciaSemDigitos);
		return agenciaSemDigitos + "-" + dv;
	}
	
	/*@
	  @ public normal_behavior
	  @   requires agenciaSemDV != null;
	  @   requires 1 <= agenciaSemDV.length() && agenciaSemDV.length() <= 9;
	  @   requires (agenciaSemDV.length() > 0) ==> ('0' <= agenciaSemDV.charAt(0) && agenciaSemDV.charAt(0) <= '9');
	  @   requires (agenciaSemDV.length() > 1) ==> ('0' <= agenciaSemDV.charAt(1) && agenciaSemDV.charAt(1) <= '9');
	  @   requires (agenciaSemDV.length() > 2) ==> ('0' <= agenciaSemDV.charAt(2) && agenciaSemDV.charAt(2) <= '9');
	  @   requires (agenciaSemDV.length() > 3) ==> ('0' <= agenciaSemDV.charAt(3) && agenciaSemDV.charAt(3) <= '9');
	  @   requires (agenciaSemDV.length() > 4) ==> ('0' <= agenciaSemDV.charAt(4) && agenciaSemDV.charAt(4) <= '9');
	  @   requires (agenciaSemDV.length() > 5) ==> ('0' <= agenciaSemDV.charAt(5) && agenciaSemDV.charAt(5) <= '9');
	  @   requires (agenciaSemDV.length() > 6) ==> ('0' <= agenciaSemDV.charAt(6) && agenciaSemDV.charAt(6) <= '9');
	  @   requires (agenciaSemDV.length() > 7) ==> ('0' <= agenciaSemDV.charAt(7) && agenciaSemDV.charAt(7) <= '9');
	  @   requires (agenciaSemDV.length() > 8) ==> ('0' <= agenciaSemDV.charAt(8) && agenciaSemDV.charAt(8) <= '9');
	  @   assignable \nothing;
	  @   ensures \result != null;
	  @   ensures \result.length() == 1;
	  @   ensures \result.equals("X") || ('0' <= \result.charAt(0) && \result.charAt(0) <= '9');
	  @ also
	  @ public behavior
	  @   requires agenciaSemDV != null;
	  @   assignable \nothing;
	  @   ensures \result != null;
	  @   signals_only RuntimeException;
	  @*/
	public String computarDigitoVerificador(String agenciaSemDV) {
		if (agenciaSemDV.isEmpty() || agenciaSemDV.length() > 9) {
			throw new NumberFormatException("Agência sem dígito deve ter entre 1 e 9 dígitos");
		}
		final int length = agenciaSemDV.length();
		int multiplier = 9;
		int sum = 0;
		
		/*@
		  @ loop_invariant -1 <= index && index < length;
		  @ loop_invariant multiplier == 9 - (length - 1 - index);
		  @ loop_invariant 0 <= sum && sum <= (length - 1 - index) * 81;
		  @ loop_assignable index, multiplier, sum;
		  @ decreases index + 1;
		  @*/
		for (int index = length - 1; index >= 0; --index) {
			char ch = agenciaSemDV.charAt(index);
			if (ch < '0' || ch > '9') {
				throw new NumberFormatException("Caractere inválido na agência");
			}
			int digit = ch - '0';
			sum = sum + digit * multiplier;
			multiplier = multiplier - 1;
		}
		
		int rest = sum % 11;
		return rest == 10 ? "X" : String.valueOf((char) ('0' + rest));
	}

}
