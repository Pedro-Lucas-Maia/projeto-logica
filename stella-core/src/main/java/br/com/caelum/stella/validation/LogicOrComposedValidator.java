package br.com.caelum.stella.validation;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.ValidationMessage;

public class LogicOrComposedValidator<T> implements Validator<T> {

    private static final /*@ spec_public non_null @*/ InvalidValue DEFAULT_INVALID_FORMAT;

    /*@
      @ ensures DEFAULT_INVALID_FORMAT != null;
      @ static_initializer
      @*/
    static {
        DEFAULT_INVALID_FORMAT = new DefaultInvalidFormat();
    }

    private static final /*@ pure @*/ class DefaultInvalidFormat implements InvalidValue {
        /*@
          @ private normal_behavior
          @   assignable \nothing;
          @*/
        //@ pure
        private DefaultInvalidFormat() {
        }

        /*@
          @ also
          @ public normal_behavior
          @   ensures \result != null;
          @   ensures \result.equals("INVALID_FORMAT");
          @*/
        //@ spec_pure
        @Override
        public String name() {
            return "INVALID_FORMAT";
        }
    }

    public final Validator<T>[] validators;

    public final MessageProducer messageProducer;

    public /*@ nullable @*/ InvalidValue invalidFormat = DEFAULT_INVALID_FORMAT;

    //@ public invariant this.validators != null;
    //@ public invariant this.validators.length > 0;
    //@ public invariant this.messageProducer != null;

    /*@
      @ public exceptional_behavior
      @   requires messageProducer != null;
      @   requires validatorClasses != null;
      @   requires validatorClasses.length == 0;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @ also
      @ public behavior
      @   requires messageProducer != null;
      @   requires validatorClasses != null;
      @   requires validatorClasses.length > 0;
      @   requires \nonnullelements(validatorClasses);
      @   assignable \everything;
      @   ensures this.messageProducer == messageProducer;
      @   ensures this.validators != null;
      @   ensures this.validators.length == validatorClasses.length;
      @   ensures \nonnullelements(this.validators);
      @   ensures this.invalidFormat != null;
      @   signals_only RuntimeException;
      @*/
    @SuppressWarnings("unchecked")
    public LogicOrComposedValidator(MessageProducer messageProducer, boolean isFormatted,
            Class<? extends Validator<T>>... validatorClasses) {
        if (validatorClasses.length == 0) {
            throw new IllegalArgumentException(
                    "Ao menos um validador deve ser passado como argumento na construção");
        }
        this.messageProducer = messageProducer;
        Validator<T>[] created = (Validator<T>[]) new Validator<?>[validatorClasses.length];
        /*@
          @ loop_invariant 0 <= i && i <= validatorClasses.length;
          @ loop_invariant created != null && created.length == validatorClasses.length;
          @ loop_invariant (\forall int k; 0 <= k && k < i; created[k] != null);
          @ loop_assignable \everything;
          @ decreases validatorClasses.length - i;
          @*/
        for (int i = 0; i < validatorClasses.length; i++) {
            /*@ nullable @*/ Class<? extends Validator<T>> clazz = validatorClasses[i];
            if (clazz == null) {
                throw new IllegalArgumentException("A classe do validador não pode ser nula");
            }
            Validator<T> instance = instantiateValidator(clazz, messageProducer, isFormatted);
            /*@
              @ loop_invariant 0 <= j && j <= i;
              @ loop_invariant (\forall int k; 0 <= k && k < j; created[k] != null);
              @ loop_assignable j, created[*];
              @ decreases i - j;
              @*/
            for (int j = 0; j < i; j++) {
                if (created[j] == null) {
                    created[j] = instance;
                }
            }
            created[i] = instance;
        }
        this.validators = created;
        this.invalidFormat = DEFAULT_INVALID_FORMAT;
    }

    /*@
      @ private behavior
      @   requires clazz != null;
      @   requires messageProducer != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private static <T> Validator<T> instantiateValidator(
            Class<? extends Validator<T>> clazz,
            MessageProducer messageProducer,
            boolean isFormatted) {
        try {
            Constructor<? extends Validator<T>> constructor = clazz.getConstructor(MessageProducer.class, boolean.class);
            if (constructor == null) {
                throw new IllegalArgumentException("Construtor não encontrado para o validador");
            }
            constructor.setAccessible(true);
            /*@ nullable @*/ Validator<T> validator = constructor.newInstance(messageProducer, isFormatted);
            if (validator == null) {
                throw new IllegalArgumentException("Falha ao instanciar validador");
            }
            return validator;
        } catch (SecurityException e) {
            throw new IllegalArgumentException("Erro ao instanciar validador", e);
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException("Erro ao instanciar validador", e);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (InstantiationException e) {
            throw new IllegalArgumentException("Erro ao instanciar validador", e);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException("Erro ao instanciar validador", e);
        } catch (InvocationTargetException e) {
            throw new IllegalArgumentException("Erro ao instanciar validador", e);
        }
    }

    /*@
      @ private normal_behavior
      @   assignable \nothing;
      @   ensures \result != null;
      @*/
    //@ pure
    private InvalidValue currentInvalidFormat() {
        /*@ nullable @*/ InvalidValue current = this.invalidFormat;
        return current != null ? current : DEFAULT_INVALID_FORMAT;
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
    public void assertValid(/*@ nullable @*/ T value) {
        /*@ nullable @*/ InvalidStateException[] lastException = new InvalidStateException[1];
        /*@
          @ loop_invariant 0 <= i && i <= this.validators.length;
          @ loop_invariant lastException != null && lastException.length == 1;
          @ loop_assignable \everything;
          @ decreases this.validators.length - i;
          @*/
        for (int i = 0; i < this.validators.length; i++) {
            /*@ nullable @*/ Validator<T> v = this.validators[i];
            if (v != null && v.isEligible(value)) {
                try {
                    v.assertValid(value);
                    return;
                } catch (InvalidStateException e) {
                    lastException[0] = e;
                }
            }
        }
        /*@ nullable @*/ InvalidStateException caught = lastException[0];
        if (caught != null) {
            throw caught;
        } else {
            throw new InvalidStateException(messageProducer.getMessage(currentInvalidFormat()));
        }
    }

    /*@
      @ also
      @ public behavior
      @   requires value != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    @SuppressWarnings("unchecked")
    @Override
    public List<ValidationMessage> invalidMessagesFor(/*@ nullable @*/ T value) {
        /*@ nullable @*/ List<ValidationMessage>[] holder = (List<ValidationMessage>[]) new List<?>[1];
        /*@
          @ loop_invariant 0 <= i && i <= this.validators.length;
          @ loop_invariant holder != null && holder.length == 1;
          @ loop_assignable \everything;
          @ decreases this.validators.length - i;
          @*/
        for (int i = 0; i < this.validators.length; i++) {
            /*@ nullable @*/ Validator<T> v = this.validators[i];
            if (v != null && v.isEligible(value)) {
                List<ValidationMessage> invalidMessages = v.invalidMessagesFor(value);
                if (invalidMessages.isEmpty()) {
                    return invalidMessages;
                }
                holder[0] = invalidMessages;
            }
        }
        /*@ nullable @*/ List<ValidationMessage> result = holder[0];
        if (result == null) {
            result = new ArrayList<ValidationMessage>();
            result.add(messageProducer.getMessage(currentInvalidFormat()));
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
    public boolean isEligible(/*@ nullable @*/ T object) {
        /*@
          @ loop_invariant 0 <= i && i <= this.validators.length;
          @ loop_assignable \everything;
          @ decreases this.validators.length - i;
          @*/
        for (int i = 0; i < this.validators.length; i++) {
            /*@ nullable @*/ Validator<T> v = this.validators[i];
            if (v != null && v.isEligible(object)) {
                return true;
            }
        }
        return false;
    }

    /*@
      @ public normal_behavior
      @   requires invalidFormat != null;
      @   assignable this.invalidFormat;
      @   ensures this.invalidFormat == invalidFormat;
      @*/
    public void setInvalidFormat(InvalidValue invalidFormat) {
        this.invalidFormat = invalidFormat;
    }

    /**
     * @see Validator#generateRandomValid()
	 * @return um documento válido de acordo com as regras do primeiro validador passado como
	 *         argumento na construção deste validador
	 */
    /*@
      @ also
      @ public behavior
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public T generateRandomValid() {
        /*@ nullable @*/ Validator<T> first = validators[0];
        if (first == null) {
            throw new IllegalStateException("Validador principal não inicializado");
        }
        return first.generateRandomValid();
    }
}
