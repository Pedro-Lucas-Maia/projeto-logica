package br.com.caelum.stella.validation;

import java.util.ArrayList;
import java.util.List;

import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.ValidationMessage;
import br.com.caelum.stella.validation.error.LengthError;

/**
 * Validador para aceitar cadeias de tamanho pré-definido. A cadeia verificada
 * por este validador é a retornada pelo método {@code toString()} do objeto em
 * questão.
 * 
 * @author leonardobessa
 * 
 */
public class LengthValidator implements Validator<Object> {

    private final /*@ spec_public @*/ int validLength;
    private final /*@ spec_public @*/ BaseValidator base;

    //@ public invariant this.validLength >= 0;
    //@ public invariant this.base != null;

    /**
     * @param validLength
     *            quantidade de caracteres das cadeias a serem aceitas.
     */
    /*@
      @ public normal_behavior
      @   requires validLength >= 0;
      @   assignable \nothing;
      @   ensures this.validLength == validLength;
      @   ensures this.base != null;
      @*/
    //@ pure
    public LengthValidator(int validLength) {
        this.validLength = validLength;
        base = new BaseValidator();
    }

    /**
     * @param messageProducer
     *            produto de mensagens.
     * @param validLength
     *            quantidade de caracteres das cadeias a serem aceitas.
     * 
     */
    /*@
      @ public normal_behavior
      @   requires messageProducer != null;
      @   requires validLength >= 0;
      @   assignable \nothing;
      @   ensures this.validLength == validLength;
      @   ensures this.base != null;
      @   ensures this.base.messageProducer == messageProducer;
      @*/
    //@ pure
    public LengthValidator(MessageProducer messageProducer, int validLength) {
        base = new BaseValidator(messageProducer);
        this.validLength = validLength;
    }

    /*@
      @ also
      @ public behavior
      @   requires object != null;
      @   assignable \everything;
      @   signals (InvalidStateException e) e.getInvalidMessages() != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public void assertValid(/*@ nullable @*/ Object object) {
        base.assertValid(getInvalidValuesFor(object));
    }

    /*@
      @ private behavior
      @   requires object != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   ensures \result.size() == 0 || \result.size() == 1;
      @   ensures (\forall \bigint k; 0 <= k && k < \result.values.length; \result.values[k] != null);
      @   signals_only RuntimeException;
      @*/
    private List<InvalidValue> getInvalidValuesFor(Object object) {
        String text = object.toString();
        List<InvalidValue> messages = new ArrayList<InvalidValue>();
        if (text.length() != validLength) {
            messages.add(new LengthError(validLength));
        }
        return messages;
    }

    /*@
      @ also
      @ public behavior
      @   requires object != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public List<ValidationMessage> invalidMessagesFor(/*@ nullable @*/ Object object) {
        return base.generateValidationMessages(getInvalidValuesFor(object));
    }

    /*@
      @ also
      @ public normal_behavior
      @   assignable \nothing;
      @   ensures \result;
      @*/
    //@ pure
    @Override
    public boolean isEligible(/*@ nullable @*/ Object object) {
        return true;
    }

    /*@
      @ also
      @ public exceptional_behavior
      @   assignable \nothing;
      @   signals_only UnsupportedOperationException;
      @*/
    @Override
    public Object generateRandomValid() {
        throw new UnsupportedOperationException("Operação não suportada por este validador");
    }
}
