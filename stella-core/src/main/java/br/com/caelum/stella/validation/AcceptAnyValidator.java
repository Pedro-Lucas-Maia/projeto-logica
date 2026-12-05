package br.com.caelum.stella.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.SimpleMessageProducer;
import br.com.caelum.stella.ValidationMessage;

/**
 * 
 * @author leonardobessa
 */
public class AcceptAnyValidator implements Validator<String> {

    private final /*@ spec_public @*/ List<Validator<String>> validators;

    //@ public invariant this.validators != null;

    public static enum Documento {
        CPF,
        CNPJ;

        //@ public static invariant CPF != null;
        //@ public static invariant CNPJ != null;

        /*@
          @ public behavior
          @   requires messageProducer != null;
          @   assignable \everything;
          @   ensures \result != null;
          @   signals_only RuntimeException;
          @*/
        public Validator<String> getValidator(MessageProducer messageProducer, boolean isFormatted) {
            switch (this) {
            case CPF:
                return new CPFValidator(messageProducer, isFormatted);
            case CNPJ:
                return new CNPJValidator(messageProducer, isFormatted);
            default:
                throw new IllegalStateException("Documento desconhecido");
            }
        }
    }

    /*@
      @ public behavior
      @   requires documentos != null;
      @   requires \nonnullelements(documentos);
      @   assignable \everything;
      @   ensures this.validators != null;
      @   signals_only RuntimeException;
      @*/
    public AcceptAnyValidator(Documento... documentos) {
        this(true, documentos);
    }

    /*@
      @ public behavior
      @   requires documentos != null;
      @   requires \nonnullelements(documentos);
      @   assignable \everything;
      @   ensures this.validators != null;
      @   signals_only RuntimeException;
      @*/
    public AcceptAnyValidator(boolean isFormatted, Documento... documentos) {
        this(new SimpleMessageProducer(), isFormatted, documentos);
    }

    /*@
      @ public behavior
      @   requires messageProducer != null;
      @   requires documentos != null;
      @   requires \nonnullelements(documentos);
      @   assignable \everything;
      @   ensures this.validators != null;
      @   signals_only RuntimeException;
      @*/
    public AcceptAnyValidator(MessageProducer messageProducer, boolean isFormatted, Documento... documentos) {
        List<Validator<String>> created = new ArrayList<Validator<String>>();
        /*@
          @ loop_invariant 0 <= i && i <= documentos.length;
          @ loop_invariant created != null;
          @ loop_assignable \everything;
          @ decreases documentos.length - i;
          @*/
        for (int i = 0; i < documentos.length; i++) {
            /*@ nullable @*/ Documento documento = documentos[i];
            if (documento == null) {
                throw new IllegalArgumentException("Documento não pode ser nulo");
            }
            created.add(documento.getValidator(messageProducer, isFormatted));
        }
        this.validators = created;
    }

    /*@
      @ also
      @ public behavior
      @   requires value != null;
      @   assignable \everything;
      @   signals (InvalidStateException e) e.getInvalidMessages() != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public void assertValid(/*@ nullable @*/ String value) {
        List<ValidationMessage> invalidMessages = invalidMessagesFor(value);
        if (!invalidMessages.isEmpty()) {
            throw new InvalidStateException(invalidMessages);
        }
    }

    /*@
      @ also
      @ public normal_behavior
      @   requires value != null;
      @   requires this.validators.isEmpty();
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
        List<ValidationMessage> result = new ArrayList<ValidationMessage>();
        if (this.validators.isEmpty()) {
            return result;
        }
        final int size = this.validators.size();
        if (size <= 0) {
            return result;
        }
        /*@
          @ loop_invariant 0 <= i && i <= size;
          @ loop_invariant result != null;
          @ loop_assignable \everything;
          @ decreases size - i;
          @*/
        for (int i = 0; i < size && i < this.validators.size(); i++) {
            /*@ nullable @*/ Validator<String> validator = this.validators.get(i);
            if (validator == null) {
                throw new IllegalStateException("Validador nulo na lista");
            }
            List<ValidationMessage> messages = validator.invalidMessagesFor(value);
            if (messages.isEmpty()) {
                return new ArrayList<ValidationMessage>();
            }
            appendMessages(result, messages);
        }
        return result;
    }

    /*@
      @ private behavior
      @   requires target != null;
      @   requires source != null;
      @   assignable target.objectState;
      @   signals_only RuntimeException;
      @*/
    private static void appendMessages(List<ValidationMessage> target, List<ValidationMessage> source) {
        final int size = source.size();
        if (size <= 0) {
            return;
        }
        /*@
          @ loop_invariant 0 <= i && i <= size;
          @ loop_assignable i, target.objectState;
          @ decreases size - i;
          @*/
        for (int i = 0; i < size && i < source.size(); i++) {
            /*@ nullable @*/ ValidationMessage msg = source.get(i);
            if (msg != null) {
                target.add(msg);
            }
        }
    }

    /*@
      @ also
      @ public normal_behavior
      @   requires object != null;
      @   requires this.validators.isEmpty();
      @   assignable \nothing;
      @   ensures !\result;
      @ also
      @ public behavior
      @   requires object != null;
      @   assignable \everything;
      @   signals_only RuntimeException;
      @*/
    @Override
    public boolean isEligible(/*@ nullable @*/ String object) {
        if (this.validators.isEmpty()) {
            return false;
        }
        final int size = this.validators.size();
        if (size <= 0) {
            return false;
        }
        /*@
          @ loop_invariant 0 <= i && i <= size;
          @ loop_assignable \everything;
          @ decreases size - i;
          @*/
        for (int i = 0; i < size && i < this.validators.size(); i++) {
            /*@ nullable @*/ Validator<String> validator = this.validators.get(i);
            if (validator == null) {
                throw new IllegalStateException("Validador nulo na lista");
            }
            if (validator.isEligible(object)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @see Validator#generateRandomValid()
     * @return um documento válido de acordo com as regras do primeiro documento passado como
     *         argumento na construção deste validador
     */
    /*@
      @ also
      @ public exceptional_behavior
      @   requires this.validators.isEmpty();
      @   assignable \nothing;
      @   signals_only NoSuchElementException;
      @ also
      @ public behavior
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public String generateRandomValid() {
        if (this.validators.isEmpty()) {
            throw new NoSuchElementException("Nenhum validador configurado");
        }
        /*@ nullable @*/ Validator<String> first = this.validators.get(0);
        if (first == null) {
            throw new IllegalStateException("Validador principal nulo");
        }
        return first.generateRandomValid();
    }
}
