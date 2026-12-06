package br.com.caelum.stella.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import br.com.caelum.stella.DigitoGenerator;
import br.com.caelum.stella.DigitoPara;
import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.SimpleMessageProducer;
import br.com.caelum.stella.ValidationMessage;
import br.com.caelum.stella.format.CNPJFormatter;
import br.com.caelum.stella.validation.error.CNPJError;

/**
 * Representa um validador de CNPJ.
 * 
 * @author Leonardo Bessa
 */
public class CNPJValidator implements Validator<String> {

    public static final /*@ non_null @*/ Pattern FORMATTED;
    public static final /*@ non_null @*/ Pattern UNFORMATTED;

    /*@
      @ ensures FORMATTED != null;
      @ ensures FORMATTED == CNPJFormatter.FORMATTED;
      @ ensures UNFORMATTED != null;
      @ ensures UNFORMATTED == CNPJFormatter.UNFORMATTED;
      @ static_initializer
      @*/
    static {
        FORMATTED = CNPJFormatter.FORMATTED;
        UNFORMATTED = CNPJFormatter.UNFORMATTED;
    }

    private final /*@ spec_public @*/ boolean isFormatted;
    private final /*@ spec_public @*/ boolean isIgnoringRepeatedDigits;
    private final /*@ spec_public @*/ MessageProducer messageProducer;

    //@ public invariant this.messageProducer != null;

    /**
     * Este considera, por padrão, que as cadeias não estão formatadas e utiliza um
     * {@linkplain SimpleMessageProducer} para geração de mensagens.
     */
    /*@
      @ public normal_behavior
      @   assignable \nothing;
      @   ensures !this.isFormatted;
      @   ensures !this.isIgnoringRepeatedDigits;
      @   ensures this.messageProducer != null;
      @   ensures this.messageProducer instanceof SimpleMessageProducer;
      @*/
    //@ pure
    public CNPJValidator() {
        this(new SimpleMessageProducer(), false, false);
    }

    /**
     * O validador utiliza um {@linkplain SimpleMessageProducer} para geração de
     * mensagens. Leva em conta se o valor está ou não formatado.
     * 
     * @param isFormatted
     *            considera cadeia no formato de CNPJ: "dd.ddd.ddd/dddd-dd" onde
     *            "d" é um dígito decimal.
     */
    /*@
      @ public normal_behavior
      @   assignable \nothing;
      @   ensures this.isFormatted == isFormatted;
      @   ensures !this.isIgnoringRepeatedDigits;
      @   ensures this.messageProducer != null;
      @   ensures this.messageProducer instanceof SimpleMessageProducer;
      @*/
    //@ pure
    public CNPJValidator(boolean isFormatted) {
        this(new SimpleMessageProducer(), isFormatted, false);
    }

    /*@
      @ public normal_behavior
      @   assignable \nothing;
      @   ensures this.isFormatted == isFormatted;
      @   ensures this.isIgnoringRepeatedDigits == isIgnoringRepeatedDigits;
      @   ensures this.messageProducer != null;
      @   ensures this.messageProducer instanceof SimpleMessageProducer;
      @*/
    //@ pure
    public CNPJValidator(boolean isFormatted, boolean isIgnoringRepeatedDigits) {
        this(new SimpleMessageProducer(), isFormatted, isIgnoringRepeatedDigits);
    }

    /*@
      @ public normal_behavior
      @   requires messageProducer != null;
      @   assignable \nothing;
      @   ensures this.messageProducer == messageProducer;
      @   ensures this.isFormatted == isFormatted;
      @   ensures this.isIgnoringRepeatedDigits == isIgnoringRepeatedDigits;
      @*/
    //@ pure
    public CNPJValidator(MessageProducer messageProducer, boolean isFormatted, boolean isIgnoringRepeatedDigits) {
        this.messageProducer = messageProducer;
        this.isFormatted = isFormatted;
        this.isIgnoringRepeatedDigits = isIgnoringRepeatedDigits;
    }

    /**
     * <p>
     * Construtor do Validador de CNPJ. Leva em consideração se o valor está formatado.
     * </p>
     * <p>
     * 
     * @param messageProducer
     *            produtor de mensagem de erro.
     * @param isFormatted
     *            considera cadeia no formato de CNPJ: "dd.ddd.ddd/dddd-dd" onde
     *            "d" é um dígito decimal.
     */
    /*@
      @ public normal_behavior
      @   requires messageProducer != null;
      @   assignable \nothing;
      @   ensures this.messageProducer == messageProducer;
      @   ensures this.isFormatted == isFormatted;
      @   ensures !this.isIgnoringRepeatedDigits;
      @*/
    //@ pure
    public CNPJValidator(MessageProducer messageProducer, boolean isFormatted) {
        this(messageProducer, isFormatted, false);
    }

    /*@
      @ public normal_behavior
      @   requires messageProducer != null;
      @   assignable \nothing;
      @   ensures this.messageProducer == messageProducer;
      @   ensures !this.isFormatted;
      @   ensures !this.isIgnoringRepeatedDigits;
      @*/
    //@ pure
    public CNPJValidator(MessageProducer messageProducer) {
        this(messageProducer, false, false);
    }

    /*@
      @ private normal_behavior
      @   requires cnpj == null;
      @   assignable \nothing;
      @   ensures \result != null;
      @   ensures \result.isEmpty();
      @ also
      @ private behavior
      @   requires cnpj != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private List<ValidationMessage> getInvalidValues(/*@ nullable @*/ String cnpj) {

        List<ValidationMessage> errors = new ArrayList<ValidationMessage>();

        if (cnpj != null) {

            if (isFormatted != FORMATTED.matcher(cnpj).matches()) {
                errors.add(messageProducer.getMessage(CNPJError.INVALID_FORMAT));
            }

            String unformatedCNPJ;
            try {
                unformatedCNPJ = new CNPJFormatter().unformat(cnpj);
            } catch (IllegalArgumentException e) {
                errors.add(messageProducer.getMessage(CNPJError.INVALID_DIGITS));
                return errors;
            }

            if (unformatedCNPJ.length() != 14 || !unformatedCNPJ.matches("[0-9A-Z]*")) {
                errors.add(messageProducer.getMessage(CNPJError.INVALID_DIGITS));
            }

            if ((!isIgnoringRepeatedDigits) && hasAllRepeatedDigits(unformatedCNPJ)) {
                errors.add(messageProducer.getMessage(CNPJError.REPEATED_DIGITS));
            }

            String cnpjSemDigito = unformatedCNPJ.substring(0, unformatedCNPJ.length() - 2);
            String digitos = unformatedCNPJ.substring(unformatedCNPJ.length() - 2);

            String digitosCalculados = calculaDigitos(cnpjSemDigito);

            if (!digitos.equals(digitosCalculados)) {
                errors.add(messageProducer.getMessage(CNPJError.INVALID_CHECK_DIGITS));
            }

        }
        return errors;
    }

    /**
     * Faz o cálculo dos digitos usando a lógica de CNPJ
     * 
     * @return String os dois dígitos calculados.
     */
    /*@
      @ private behavior
      @   requires cnpjSemDigito != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private String calculaDigitos(String cnpjSemDigito) {
        DigitoPara digitoPara = new DigitoPara(cnpjSemDigito);
        digitoPara.complementarAoModulo().trocandoPorSeEncontrar("0", 10, 11).mod(11);

        String digito1 = digitoPara.calcula();
        digitoPara.addDigito(digito1);
        String digito2 = digitoPara.calcula();

        return digito1 + digito2;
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
        if (value == null) {
            return false;
        }
        boolean result;
        if (isFormatted) {
            result = FORMATTED.matcher(value).matches();
        } else {
            result = UNFORMATTED.matcher(value).matches();
        }
        return result;
    }

    /*@
      @ also
      @ public normal_behavior
      @   requires cnpj == null;
      @   assignable \nothing;
      @ also
      @ public behavior
      @   requires cnpj != null;
      @   assignable \everything;
      @   signals (InvalidStateException e) e.getInvalidMessages() != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public void assertValid(/*@ nullable @*/ String cnpj) {

        List<ValidationMessage> errors = getInvalidValues(cnpj);
        if (!errors.isEmpty()) {
            throw new InvalidStateException(errors);
        }
    }

    /*@
      @ also
      @ public normal_behavior
      @   requires cnpj == null;
      @   assignable \nothing;
      @   ensures \result != null;
      @   ensures \result.isEmpty();
      @ also
      @ public behavior
      @   requires cnpj != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public List<ValidationMessage> invalidMessagesFor(/*@ nullable @*/ String cnpj) {
        return getInvalidValues(cnpj);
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
        final String cnpjSemDigitos = new DigitoGenerator().generate(12);
        final String cnpjComDigitos = cnpjSemDigitos + calculaDigitos(cnpjSemDigitos);
        if (isFormatted) {
            return new CNPJFormatter().format(cnpjComDigitos);
        }
        return cnpjComDigitos;
    }

    /*@
      @ private normal_behavior
      @   requires cnpj != null;
      @   assignable \nothing;
      @   ensures (cnpj.chars.length <= 1) ==> \result;
      @   ensures \result <==> (\forall int k; 1 <= k && k < cnpj.chars.length; cnpj.chars[k] == cnpj.chars[0]);
      @*/
    //@ spec_pure
    private boolean hasAllRepeatedDigits(String cnpj) {
        if (cnpj.length() <= 1) {
            return true;
        }
        final char first = cnpj.charAt(0);
        /*@
          @ loop_invariant 1 <= i && i <= cnpj.chars.length;
          @ loop_invariant (\forall int k; 1 <= k && k < i; cnpj.chars[k] == first);
          @ loop_assignable i;
          @ decreases cnpj.chars.length - i;
          @*/
        for (int i = 1; i < cnpj.length(); i++) {
            if (cnpj.charAt(i) != first) {
                return false;
            }
        }
        return true;
    }

}
