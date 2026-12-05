package br.com.caelum.stella.validation;

import java.util.ArrayList;
import java.util.List;

import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.SimpleMessageProducer;
import br.com.caelum.stella.ValidationMessage;

/**
 * <p>
 * Esta classe serve como base para validadores utilizados no Caelum Stella
 * Core. Ela é responsável por extrair {@linkplain ValidationMessage} de um
 * {@link MessageProducer}.
 * </p>
 * <p>
 * O {@link MessageProducer} pode ser passado pelo construtor. Assim, através
 * dos métodos {@link #generateValidationMessages(List)} e
 * {@link #assertValid(List)} as mensagens de validação são geradas.
 * </p>
 * 
 * @author leobessa
 */
public class BaseValidator {
    private final /*@ spec_public @*/ MessageProducer messageProducer;

    //@ public invariant this.messageProducer != null;

    /**
     * Utiliza um {@linkplain SimpleMessageProducer}.
     */
    /*@
      @ public normal_behavior
      @   assignable \nothing;
      @   ensures this.messageProducer != null;
      @   ensures this.messageProducer instanceof SimpleMessageProducer;
      @*/
    //@ pure
    public BaseValidator() {
        this.messageProducer = new SimpleMessageProducer();
    }

    /**
     * @param messageProducer
     *            produtor das mensagens de validação.
     */
    /*@
      @ public normal_behavior
      @   requires messageProducer != null;
      @   assignable \nothing;
      @   ensures this.messageProducer == messageProducer;
      @*/
    //@ pure
    public BaseValidator(MessageProducer messageProducer) {
        this.messageProducer = messageProducer;
    }

    /**
     * @param invalidValues
     *            lista de valores que descrevem erros de validação.
     * @return lista de mensagens inválidas obtida pelo produto de mensagem.
     */
    /*@
      @ public normal_behavior
      @   requires invalidValues != null;
      @   requires invalidValues.isEmpty();
      @   assignable \nothing;
      @   ensures \result != null;
      @   ensures \result.isEmpty();
      @ also
      @ public behavior
      @   requires invalidValues != null;
      @   requires invalidValues.size() >= 0;
      @   requires (\forall \bigint k; 0 <= k && k < invalidValues.values.length; invalidValues.values[k] != null);
      @   assignable \everything;
      @   ensures \result != null;
      @   ensures \old(invalidValues.isEmpty()) <==> \result.isEmpty();
      @   signals_only RuntimeException;
      @*/
    public List<ValidationMessage> generateValidationMessages(List<InvalidValue> invalidValues) {
        List<ValidationMessage> messages = new ArrayList<ValidationMessage>();
        if (invalidValues.isEmpty()) {
            return messages;
        }
        final int size = invalidValues.size();
        /*@
          @ loop_invariant 0 <= i && i <= size;
          @ loop_invariant messages != null;
          @ loop_invariant (i == 0) ==> (invalidValues.size() == size && invalidValues.values[0] != null && messages.isEmpty());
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

    /**
     * @param invalidValues
     *            lista de valores que descrevem erros de validação.
     * @throws InvalidStateException
     *             caso a lista não esteja vazia.
     */
    /*@
      @ public normal_behavior
      @   requires invalidValues != null;
      @   requires invalidValues.isEmpty();
      @   assignable \nothing;
      @ also
      @ public exceptional_behavior
      @   requires invalidValues != null;
      @   requires invalidValues.size() > 0;
      @   requires (\forall \bigint k; 0 <= k && k < invalidValues.values.length; invalidValues.values[k] != null);
      @   assignable \everything;
      @   signals (InvalidStateException e) e.getInvalidMessages() != null;
      @   signals_only RuntimeException;
      @*/
    public void assertValid(List<InvalidValue> invalidValues) {
        if (!invalidValues.isEmpty()) {
            throw new InvalidStateException(generateValidationMessages(invalidValues));
        }
    }

}