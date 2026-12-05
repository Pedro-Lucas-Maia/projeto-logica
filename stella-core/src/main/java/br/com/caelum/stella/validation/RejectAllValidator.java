package br.com.caelum.stella.validation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.ValidationMessage;

public class RejectAllValidator<T> implements Validator<T> {

    private final /*@ spec_public @*/ MessageProducer messageProducer;

    private final /*@ spec_public @*/ List<InvalidValue> invalidValues;

    //@ public invariant this.messageProducer != null;
    //@ public invariant this.invalidValues != null;

    /*@
      @ public normal_behavior
      @   requires messageProducer != null;
      @   requires invalidValues != null;
      @   requires \nonnullelements(invalidValues);
      @   assignable \nothing;
      @   ensures this.messageProducer == messageProducer;
      @   ensures this.invalidValues != null;
      @   ensures this.invalidValues.size() == invalidValues.length;
      @   ensures (\forall int k; 0 <= k && k < invalidValues.length;
      @             this.invalidValues.values[k] == invalidValues[k]);
      @*/
    //@ pure
    public RejectAllValidator(MessageProducer messageProducer, InvalidValue... invalidValues) {
        this.messageProducer = messageProducer;
        this.invalidValues = Arrays.asList(invalidValues);
    }

    /*@
      @ also
      @ public normal_behavior
      @   requires this.invalidValues.isEmpty();
      @   assignable \nothing;
      @ also
      @ public exceptional_behavior
      @   requires this.invalidValues.size() > 0;
      @   requires (\forall \bigint k; 0 <= k && k < this.invalidValues.values.length;
      @              this.invalidValues.values[k] != null);
      @   assignable \everything;
      @   signals (InvalidStateException e) e.getInvalidMessages() != null;
      @   signals_only RuntimeException;
      @ also
      @ public behavior
      @   assignable \everything;
      @   signals (InvalidStateException e) e.getInvalidMessages() != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public void assertValid(/*@ nullable @*/ T value) {
        List<InvalidValue> errors = this.invalidValues;
        if (!errors.isEmpty()) {
            throw new InvalidStateException(generateValidationMessages(errors));
        }
    }

    /*@
      @ also
      @ public normal_behavior
      @   requires this.invalidValues.isEmpty();
      @   assignable \nothing;
      @   ensures \result != null;
      @   ensures \result.isEmpty();
      @ also
      @ public behavior
      @   requires this.invalidValues.size() > 0;
      @   requires (\forall \bigint k; 0 <= k && k < this.invalidValues.values.length;
      @              this.invalidValues.values[k] != null);
      @   assignable \everything;
      @   ensures \result != null;
      @   ensures !\result.isEmpty();
      @   signals_only RuntimeException;
      @ also
      @ public behavior
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public List<ValidationMessage> invalidMessagesFor(/*@ nullable @*/ T object) {
        return generateValidationMessages(this.invalidValues);
    }

    /*@
      @ also
      @ public normal_behavior
      @   assignable \nothing;
      @   ensures \result;
      @*/
    //@ pure
    @Override
    public boolean isEligible(/*@ nullable @*/ T object) {
        return true;
    }

    /*@
      @ private normal_behavior
      @   requires invalidValues != null;
      @   requires invalidValues.isEmpty();
      @   assignable \nothing;
      @   ensures \result != null;
      @   ensures \result.isEmpty();
      @ also
      @ private behavior
      @   requires invalidValues != null;
      @   requires invalidValues.size() >= 0;
      @   requires (\forall \bigint k; 0 <= k && k < invalidValues.values.length; invalidValues.values[k] != null);
      @   assignable \everything;
      @   ensures \result != null;
      @   ensures \old(invalidValues.isEmpty()) <==> \result.isEmpty();
      @   signals_only RuntimeException;
      @ also
      @ private behavior
      @   requires invalidValues != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private List<ValidationMessage> generateValidationMessages(List<InvalidValue> invalidValues) {
        List<ValidationMessage> messages = new ArrayList<ValidationMessage>();
        if (invalidValues.isEmpty()) {
            return messages;
        }
        final int size = invalidValues.size();
        if (size <= 0) {
            return messages;
        }
        /*@
          @ loop_invariant 0 <= i && i <= size;
          @ loop_invariant messages != null;
          @ loop_invariant (i == 0) ==> (invalidValues.size() == size && messages.isEmpty());
          @ loop_invariant (i > 0) ==> !messages.isEmpty();
          @ loop_assignable \everything;
          @ decreases size - i;
          @*/
        for (int i = 0; i < size && i < invalidValues.size(); i++) {
            /*@ nullable @*/ InvalidValue invalidValue = invalidValues.get(i);
            if (invalidValue == null) {
                throw new NullPointerException("InvalidValue nulo na lista de erros");
            }
            ValidationMessage message = messageProducer.getMessage(invalidValue);
            messages.add(message);
        }
        return messages;
    }

    /*@
      @ also
      @ public exceptional_behavior
      @   assignable \nothing;
      @   signals_only UnsupportedOperationException;
      @*/
    @Override
    public T generateRandomValid() {
        throw new UnsupportedOperationException("Operação não suportada pelo validador");
    }

}
