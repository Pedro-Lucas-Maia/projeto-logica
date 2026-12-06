package br.com.caelum.stella.validation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;

import br.com.caelum.stella.DigitoGenerator;
import br.com.caelum.stella.DigitoPara;
import br.com.caelum.stella.MessageProducer;
import br.com.caelum.stella.SimpleMessageProducer;
import br.com.caelum.stella.ValidationMessage;
import br.com.caelum.stella.format.TituloEleitoralFormatter;
import br.com.caelum.stella.type.Estado;
import br.com.caelum.stella.validation.error.TituloEleitoralError;

/**
 * Representa um validador de Título de Eleitor. O algoritmo utilzado foi
 * basaedo na seguinte referência.
 * 
 * http://www.tre-al.gov.br/unidades/corregedoria/resolucoes/res21538.pdf
 * <p>
 * Art. 12. Os tribunais regionais eleitorais farão distribuir, observada a
 * seqüência numérica fornecida pela secretaria de informática, às zonas
 * eleitorais da respectiva circunscrição, séries de números de inscrição
 * eleitoral, a serem utilizados na forma deste artigo.
 * </p>
 * <p>
 * Parágrafo único. O número de inscrição compor-se-á de até 12 algarismos, por
 * unidade da Federação, assim discriminados:
 * </p>
 * 
 * a) os oito primeiros algarismos serão seqüenciados,desprezando-se, na
 * emissão, os zeros à esquerda;
 * 
 * b) os dois algarismos seguintes serão representativos da unidade da Federação
 * de origem da inscrição, conforme códigos constantes da seguinte tabela:
 * 
 * <ul>
 * <li>01 - São Paulo</li>
 * <li>02 - Minas Gerais</li>
 * <li>03 - Rio de Janeiro</li>
 * <li>04 - Rio Grande do Sul</li>
 * <li>05 - Bahia</li>
 * <li>06 - Paraná</li>
 * <li>07 - Ceará</li>
 * <li>08 - Pernambuco</li>
 * <li>09 - Santa Catarina</li>
 * <li>10 - Goiás</li>
 * <li>11 - Maranhão</li>
 * <li>12 - Paraíba</li>
 * <li>13 - Pará</li>
 * <li>14 - Espírito Santo</li>
 * <li>15 - Piauí</li>
 * <li>16 - Rio Grande do Norte</li>
 * <li>17 - Alagoas</li>
 * <li>18 - Mato Grosso</li>
 * <li>19 - Mato Grosso do Sul</li>
 * <li>20 - Distrito Federal</li>
 * <li>21 - Sergipe</li>
 * <li>22 - Amazonas</li>
 * <li>23 - Rondônia</li>
 * <li>24 - Acre</li>
 * <li>25 - Amapá</li>
 * <li>26 - Roraima</li>
 * <li>27 - Tocantins</li>
 * <li>28 - Exterior (ZZ)</li>
 * </ul>
 * 
 * <p>
 * c) os dois últimos algarismos constituirão dígitos verificadores,
 * determinados com base no módulo 11, sendo o primeiro calculado sobre o número
 * seqüencial e o último sobre o código da unidade da Federação seguido do
 * primeiro dígito verificador.
 * </p>
 * 
 * @author Leonardo Bessa
 */
public class TituloEleitoralValidator implements Validator<String> {

    public static final /*@ non_null @*/ Pattern FORMATED;
    public static final /*@ non_null @*/ Pattern UNFORMATED;

    private static final /*@ spec_public non_null @*/ List<Estado> estadosSubstitoresDigito;

    /*@
      @ ensures FORMATED != null;
      @ ensures FORMATED == TituloEleitoralFormatter.FORMATED;
      @ ensures UNFORMATED != null;
      @ ensures UNFORMATED == TituloEleitoralFormatter.UNFORMATED;
      @ ensures estadosSubstitoresDigito != null;
      @ static_initializer
      @*/
    static {
        FORMATED = TituloEleitoralFormatter.FORMATED;
        UNFORMATED = TituloEleitoralFormatter.UNFORMATED;
        estadosSubstitoresDigito = Arrays.asList(Estado.SP, Estado.MG);
    }

    private final /*@ spec_public @*/ boolean isFormatted;
    private final /*@ spec_public @*/ MessageProducer messageProducer;

    //@ public invariant this.messageProducer != null;

    /**
     * Construtor do TituloEleitoralValidator. Considera por padrão que as cadeias não estão formatadas.
     * Utiliza um {@linkplain SimpleMessageProducer} para geração de mensagens.
     */
    /*@
      @ public normal_behavior
      @   assignable \nothing;
      @   ensures !this.isFormatted;
      @   ensures this.messageProducer != null;
      @   ensures this.messageProducer instanceof SimpleMessageProducer;
      @*/
    //@ pure
    public TituloEleitoralValidator() {
        this(new SimpleMessageProducer(), false);
    }

    /**
     * Considera se cadeias não estão formatadas ou não.
     * Utiliza um {@linkplain SimpleMessageProducer} para geração de mensagens.
     * @param isFormatted indica se o número está formatado.
     */
    /*@
      @ public normal_behavior
      @   assignable \nothing;
      @   ensures this.isFormatted == isFormatted;
      @   ensures this.messageProducer != null;
      @   ensures this.messageProducer instanceof SimpleMessageProducer;
      @*/
    //@ pure
    public TituloEleitoralValidator(boolean isFormatted) {
        this(new SimpleMessageProducer(), isFormatted);
    }

    /**
     * <p>
     * Construtor do Validador de Titulo de Eleitor.
     * </p>
     * 
     * @param messageProducer
     *            produtor de mensagem de erro.
     * @param isFormatted indica se o número está formatado.
     */
    /*@
      @ public normal_behavior
      @   requires messageProducer != null;
      @   assignable \nothing;
      @   ensures this.messageProducer == messageProducer;
      @   ensures this.isFormatted == isFormatted;
      @*/
    //@ pure
    public TituloEleitoralValidator(MessageProducer messageProducer, boolean isFormatted) {
        this.messageProducer = messageProducer;
        this.isFormatted = isFormatted;
    }

    /*@
      @ public normal_behavior
      @   requires messageProducer != null;
      @   assignable \nothing;
      @   ensures this.messageProducer == messageProducer;
      @   ensures !this.isFormatted;
      @*/
    //@ pure
    public TituloEleitoralValidator(MessageProducer messageProducer) {
        this(messageProducer, false);
    }

    /*@
      @ private normal_behavior
      @   requires tituloDeEleitor == null;
      @   assignable \nothing;
      @   ensures \result != null;
      @   ensures \result.isEmpty();
      @ also
      @ private behavior
      @   requires tituloDeEleitor != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private List<ValidationMessage> getInvalidValues(/*@ nullable @*/ String tituloDeEleitor) {
        if (tituloDeEleitor == null) {
            return new ArrayList<ValidationMessage>();
        }
        return getInvalidValuesForNonNull(tituloDeEleitor);
    }

    /*@
      @ private behavior
      @   requires tituloDeEleitor != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private List<ValidationMessage> getInvalidValuesForNonNull(String tituloDeEleitor) {
        List<ValidationMessage> errors = new ArrayList<ValidationMessage>();

        if (isFormatted && !FORMATED.matcher(tituloDeEleitor).matches()) {
            errors.add(messageProducer.getMessage(TituloEleitoralError.INVALID_FORMAT));
        }

        String unformatedTitulo;
        try {
            unformatedTitulo = new TituloEleitoralFormatter().unformat(tituloDeEleitor);
        } catch (IllegalArgumentException e) {
            errors.add(messageProducer.getMessage(TituloEleitoralError.INVALID_DIGITS));
            return errors;
        }

        if (!isTwelveDigits(unformatedTitulo)) {
            errors.add(messageProducer.getMessage(TituloEleitoralError.INVALID_DIGITS));
            return errors;
        }

        appendValidationErrorsForTwelveDigits(unformatedTitulo, errors);
        return errors;
    }

    /*@
      @ private normal_behavior
      @   requires value != null;
      @   assignable \nothing;
      @   ensures \result ==> (value.length() == 12);
      @*/
    //@ pure
    private static boolean isTwelveDigits(String value) {
        if (value.length() != 12) {
            return false;
        }
        /*@
          @ loop_invariant 0 <= i && i <= 12;
          @ loop_assignable i;
          @ decreases 12 - i;
          @*/
        for (int i = 0; i < 12; i++) {
            char ch = value.charAt(i);
            if (ch < '0' || ch > '9') {
                return false;
            }
        }
        return true;
    }

    /*@
      @ private behavior
      @   requires unformatedTitulo != null;
      @   requires unformatedTitulo.length() == 12;
      @   requires errors != null;
      @   assignable \everything;
      @   signals_only RuntimeException;
      @*/
    private void appendValidationErrorsForTwelveDigits(String unformatedTitulo, List<ValidationMessage> errors) {
        if (hasCodigoDeEstadoInvalido(unformatedTitulo)) {
            errors.add(messageProducer.getMessage(TituloEleitoralError.INVALID_CODIGO_DE_ESTADO));
        } else {
            String tituloSemDigito = unformatedTitulo.substring(0, 10);
            String digitos = unformatedTitulo.substring(10);
            String digitosCalculados = calculaDigitos(tituloSemDigito);
            if (!digitos.equals(digitosCalculados)) {
                errors.add(messageProducer.getMessage(TituloEleitoralError.INVALID_CHECK_DIGITS));
            }
        }
    }

    /*@
      @ private behavior
      @   requires tituloSemDigito != null;
      @   requires tituloSemDigito.length() >= 2;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private String calculaDigitos(String tituloSemDigito) {

        int length = tituloSemDigito.length();

        String sequencial = tituloSemDigito.substring(0, length - 2);
        String codigoEstado = tituloSemDigito.substring(length - 2, length);
        boolean ehEstadoSubstitutorDigito = isEstadoSubstitutorDigito(codigoEstado);

        String digito1 = this.geraDigito(ehEstadoSubstitutorDigito, sequencial);
        String digito2 = this.geraDigito(ehEstadoSubstitutorDigito, codigoEstado + digito1);

        return digito1 + digito2;
    }

    /*@
      @ private normal_behavior
      @   requires codigoEstado != null;
      @   assignable \nothing;
      @   ensures \result <==> (codigoEstado.equals(Estado.SP.getCodigoEleitoral())
      @                      || codigoEstado.equals(Estado.MG.getCodigoEleitoral()));
      @*/
    //@ pure
    private static boolean isEstadoSubstitutorDigito(String codigoEstado) {
        return codigoEstado.equals(Estado.SP.getCodigoEleitoral())
                || codigoEstado.equals(Estado.MG.getCodigoEleitoral());
    }

    /*@
      @ private behavior
      @   requires base != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private String geraDigito(boolean ehEstadoSubstitutorDigito, String base) {

        String digito = new DigitoPara(base).mod(11).calcula();

        if (!ehEstadoSubstitutorDigito) {

            if (digito.equals("1") || digito.equals("0")) {
                return "0";
            }

            return new DigitoPara(base).complementarAoModulo().mod(11).calcula();
        }

        if (digito.equals("1")) {
            return "0";
        }

        if (digito.equals("0")) {
            return "1";
        }

        return new DigitoPara(base).complementarAoModulo().mod(11).calcula();
    }

    /*@
      @ private behavior
      @   requires tituloDeEleitor != null;
      @   requires tituloDeEleitor.length() >= 4;
      @   assignable \nothing;
      @   signals_only RuntimeException;
      @*/
    private boolean hasCodigoDeEstadoInvalido(String tituloDeEleitor) {
        int codigo = Integer.parseInt(tituloDeEleitor.substring(tituloDeEleitor.length() - 4, tituloDeEleitor.length() - 2));
        return !(codigo >= 1 && codigo <= 28);
    }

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
            result = FORMATED.matcher(value).matches();
        } else {
            result = UNFORMATED.matcher(value).matches();
        }
        return result;
    }

    /*@
      @ also
      @ public normal_behavior
      @   requires tituloDeEleitor == null;
      @   assignable \nothing;
      @ also
      @ public behavior
      @   requires tituloDeEleitor != null;
      @   assignable \everything;
      @   signals (InvalidStateException e) e.getInvalidMessages() != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public void assertValid(/*@ nullable @*/ String tituloDeEleitor) {
        List<ValidationMessage> errors = getInvalidValues(tituloDeEleitor);
        if (!errors.isEmpty()) {
            throw new InvalidStateException(errors);
        }
    }

    /*@
      @ also
      @ public normal_behavior
      @   requires tituloDeEleitor == null;
      @   assignable \nothing;
      @   ensures \result != null;
      @   ensures \result.isEmpty();
      @ also
      @ public behavior
      @   requires tituloDeEleitor != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public List<ValidationMessage> invalidMessagesFor(/*@ nullable @*/ String tituloDeEleitor) {
        return getInvalidValues(tituloDeEleitor);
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
        final String digitosSequenciais = new DigitoGenerator().generate(8);
        final int codigo = new Random().nextInt(28) + 1;
        final String digitosEstado = (codigo < 10 ? "0" : "") + codigo;
        final String tituloSemDigito = digitosSequenciais + digitosEstado;
        final String tituloComDigito = tituloSemDigito + calculaDigitos(tituloSemDigito);
        if (isFormatted) {
            return new TituloEleitoralFormatter().format(tituloComDigito);
        }
        return tituloComDigito;
    }
}
