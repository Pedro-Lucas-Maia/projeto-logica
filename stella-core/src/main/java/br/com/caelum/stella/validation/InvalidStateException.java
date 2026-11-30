package br.com.caelum.stella.validation;

import java.util.Arrays;
import java.util.List;

import br.com.caelum.stella.ValidationMessage;

/**
 * Sinaliza uma ocorrência de um valor inválido.
 * 
 * @author leobessa
 * 
 */
public class InvalidStateException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final /*@ spec_public @*/ List<ValidationMessage> validationMessages;

    //@ public invariant this.validationMessages != null;

    /*@
      @ public behavior
      @   requires validationMessage != null;
      @   assignable \nothing;
      @   ensures this.validationMessages != null;
      @   ensures this.validationMessages.size() == 1;
      @   ensures !this.validationMessages.isEmpty();
      @   signals_only RuntimeException;
      @*/
    public InvalidStateException(final ValidationMessage validationMessage) {
        this(Arrays.asList(validationMessage));
    }

    /*@
      @ public behavior
      @   requires validationMessages != null;
      @   assignable \nothing;
      @   ensures this.validationMessages == validationMessages;
      @   signals_only RuntimeException;
      @*/
    public InvalidStateException(List<ValidationMessage> validationMessages) {
        super("Validation errors: " + validationMessages);
        this.validationMessages = validationMessages;
    }

    /*@
      @ public normal_behavior
      @   ensures \result != null;
      @   ensures \result == this.validationMessages;
      @*/
    //@ spec_pure
    public List<ValidationMessage> getInvalidMessages() {
        return validationMessages;
    }
}
