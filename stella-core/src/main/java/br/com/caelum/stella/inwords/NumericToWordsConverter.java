package br.com.caelum.stella.inwords;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.MissingResourceException;

/**
 * Responsável por transformar um número em sua representação por extenso.
 * 
 * @author Victor dos Santos Pereira
 * @author Leonardo Bessa
 * 
 */
public class NumericToWordsConverter {

    private final /*@ spec_public @*/ FormatoDeExtenso formato;
    private final /*@ spec_public @*/ Locale locale;

    //@ public invariant this.formato != null;
    //@ public invariant this.locale != null;

    /**
     * @param formato
     *            formato desejado para a transformação por extenso
     */
    /*@
      @ public normal_behavior
      @   requires formato != null;
      @   assignable \nothing;
      @   ensures this.formato == formato;
      @   ensures this.locale == Messages.LOCALE_PT_BR;
      @*/
    //@ pure
    public NumericToWordsConverter(FormatoDeExtenso formato) {
        this.formato = formato;
        this.locale = Messages.LOCALE_PT_BR;
    }

    /**
     * @param formato
     *            formato desejado para a transformação por extenso
     * @param locale
     *            idioma desejado para a transformação por extenso
     */
    /*@
      @ public normal_behavior
      @   requires formato != null;
      @   requires locale != null;
      @   assignable \nothing;
      @   ensures this.formato == formato;
      @   ensures this.locale == locale;
      @*/
    //@ pure
    public NumericToWordsConverter(FormatoDeExtenso formato, Locale locale) {
        this.formato = formato;
        this.locale = locale;
    }

    /**
     * @param number
     *            número a ser transformado
     * @return Representação do número por extenso.
     */
    /*@
      @ public exceptional_behavior
      @   requires number < 0;
      @   signals_only IllegalArgumentException;
      @ also
      @ public behavior
      @   requires number >= 0;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    public String toWords(long number) {
        if (number < 0) {
            throw new IllegalArgumentException("Não é possível transformar números negativos.");
        }
        try {
            StringBuffer result = new StringBuffer();
            if (number == 0) {
                result.append(getNumber(0));
            } else {
                ThousandBlock[] blocks = splitLongIntoBlocks(number);
                appendIntegers(result, blocks);
                appendIntegersUnits((double) number, result, blocks);
            }
            String words = result.toString();
            //@ assert Locale.getDefault() != null;
            return words;
        } catch (MissingResourceException e) {
            //@ assert Locale.getDefault() != null;
            throw new IllegalArgumentException("Número muito grande para ser transformado em extenso.");
        }
    }

    /*@
      @ private normal_behavior
      @   requires number > 0;
      @   assignable \nothing;
      @   ensures \result != null;
      @   ensures 1 <= \result.length && \result.length <= 7;
      @   ensures \nonnullelements(\result);
      @*/
    //@ pure
    private ThousandBlock[] splitLongIntoBlocks(long number) {
        int count = 0;
        long temp = number;
        /*@
          @ loop_invariant temp >= 0;
          @ loop_invariant 0 <= count && count <= 7;
          @ loop_invariant (temp == 0) ==> (count >= 1);
          @ loop_invariant (count == 0) ==> (temp == number);
          @ loop_invariant (count == 1) ==> (temp <= Long.MAX_VALUE / 1000L);
          @ loop_invariant (count == 2) ==> (temp <= Long.MAX_VALUE / 1000000L);
          @ loop_invariant (count == 3) ==> (temp <= Long.MAX_VALUE / 1000000000L);
          @ loop_invariant (count == 4) ==> (temp <= Long.MAX_VALUE / 1000000000000L);
          @ loop_invariant (count == 5) ==> (temp <= Long.MAX_VALUE / 1000000000000000L);
          @ loop_invariant (count == 6) ==> (temp <= Long.MAX_VALUE / 1000000000000000000L);
          @ loop_invariant (count == 7) ==> (temp == 0);
          @ loop_assignable temp, count;
          @ decreases temp;
          @*/
        while (temp > 0) {
            temp = temp / 1000L;
            count++;
        }
        ThousandBlock[] blocks = new ThousandBlock[count];
        long rem = number;
        /*@
          @ loop_invariant -1 <= idx && idx < count;
          @ loop_invariant rem >= 0;
          @ loop_invariant (\forall int k; idx < k && k < count; blocks[k] != null);
          @ loop_assignable idx, rem, blocks[*];
          @ decreases idx + 1;
          @*/
        for (int idx = count - 1; idx >= 0; idx--) {
            int blockVal = (int) (rem % 1000L);
            blocks[idx] = new ThousandBlock(blockVal);
            rem = rem / 1000L;
        }
        return blocks;
    }

    /**
     * @param number
     *            número a ser transformado
     * @return Representação do número por extenso.
     */
    /*@
      @ public exceptional_behavior
      @   requires number < 0 || Double.isNaN(number) || Double.isInfinite(number);
      @   signals_only IllegalArgumentException;
      @ also
      @ public behavior
      @   requires number >= 0 && !Double.isNaN(number) && !Double.isInfinite(number);
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    public String toWords(double number) {
        if (number < 0 || Double.isNaN(number) || Double.isInfinite(number)) {
            throw new IllegalArgumentException("Não é possível transformar números negativos, NaN ou infinitos.");
        }
        try {
            StringBuffer result = new StringBuffer();
            if (number == 0) {
                result.append(getNumber(0));
            } else {
                String[] parts = split(number);
                String formattedInt = parts[0];
                String[] ints = formattedInt.split("[,]");
                if (ints.length == 0 || ints.length > Integer.MAX_VALUE / 3) {
                    throw new IllegalArgumentException("Número muito grande para ser transformado em extenso.");
                }
                ThousandBlock[] blocks = new ThousandBlock[ints.length];
                /*@
                  @ loop_invariant 0 <= i && i <= blocks.length;
                  @ loop_invariant (\forall int k; 0 <= k && k < i; blocks[k] != null);
                  @ loop_assignable i, blocks[*];
                  @ decreases blocks.length - i;
                  @*/
                for (int i = 0; i < blocks.length; i++) {
                    /*@ nullable @*/ String block = ints[i];
                    if (block == null) {
                        throw new IllegalArgumentException("Bloco inválido.");
                    }
                    blocks[i] = new ThousandBlock(block);
                }
                String formattedMod = parts[1];
                ThousandBlock modBlock = new ThousandBlock(formattedMod);

                boolean hasMod = !modBlock.isZero();
                boolean hasInteger = (blocks.length > 1) || (!blocks[blocks.length - 1].isZero());

                if (hasInteger) {
                    appendIntegers(result, blocks);
                    appendIntegersUnits(number, result, blocks);
                }
                if (hasInteger && hasMod) {
                    result.append(getAndSeparator());
                }
                if (hasMod) {
                    appendIntegers(result, modBlock);
                    appendDecimalUnits(result, modBlock);
                }
            }
            String words = result.toString();
            //@ assert Locale.getDefault() != null;
            return words;
        } catch (MissingResourceException e) {
            //@ assert Locale.getDefault() != null;
            throw new IllegalArgumentException("Número muito grande para ser transformado em extenso.");
        }
    }

    /*@
      @ private behavior
      @   requires result != null;
      @   requires modBlock != null;
      @   assignable \everything;
      @   signals_only RuntimeException;
      @*/
    private void appendDecimalUnits(StringBuffer result, ThousandBlock modBlock) {
        result.append(" ");
        if (modBlock.isUnitary()) {
            result.append(formato.getUnidadeDecimalNoSingular());
        } else {
            result.append(formato.getUnidadeDecimalNoPlural());
        }
    }

    /*@
      @ private behavior
      @   requires number > 0 && !Double.isNaN(number) && !Double.isInfinite(number);
      @   assignable \everything;
      @   ensures \result != null;
      @   ensures \result.length >= 2;
      @   ensures \result[0] != null && \result[1] != null;
      @   signals_only RuntimeException;
      @*/
    private String[] split(double number) {
        int casasDecimais = formato.getCasasDecimais();
        if (casasDecimais <= 0) {
            DecimalFormatSymbols symbols = new DecimalFormatSymbols();
            symbols.setGroupingSeparator(',');
            DecimalFormat decimalFormat = new DecimalFormat("###,000", symbols);
            /*@ nullable @*/ String formatted = decimalFormat.format(number);
            if (formatted == null) {
                throw new IllegalArgumentException("Falha ao formatar número.");
            }
            return new String[] { formatted, "0" };
        }
        final StringBuffer pattern = new StringBuffer();
        pattern.append("###,000.");
        /*@
          @ loop_invariant 0 <= i && i <= casasDecimais;
          @ loop_assignable i, pattern.chars;
          @ decreases casasDecimais - i;
          @*/
        for (int i = 0; i < casasDecimais; i++) {
            pattern.append("0");
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator(',');
        symbols.setDecimalSeparator('.');
        DecimalFormat decimalFormat = new DecimalFormat(pattern.toString(), symbols);
        /*@ nullable @*/ String formatted = decimalFormat.format(number);
        if (formatted == null) {
            throw new IllegalArgumentException("Falha ao formatar número.");
        }
        String[] parts = formatted.split("[.]");
        if (parts.length < 2 || parts[0] == null || parts[1] == null) {
            throw new IllegalArgumentException("Falha ao separar parte decimal.");
        }
        return parts;
    }

    /*@
      @ private behavior
      @   requires result != null;
      @   requires blocks != null;
      @   requires blocks.length >= 1;
      @   assignable \everything;
      @   signals_only RuntimeException;
      @*/
    private void appendIntegersUnits(double number, StringBuffer result, ThousandBlock[] blocks) {
        /*@ nullable @*/ ThousandBlock first = blocks[0];
        if (first == null) {
            throw new IllegalArgumentException("Bloco nulo inesperado.");
        }
        if (blocks.length != 1 || !first.isZero()) {
            if (number >= 2) {
                String unit = formato.getUnidadeInteiraNoPlural();
                if (!unit.isEmpty()) {
                    result.append(" ");
                    int length = blocks.length;
                    if (length > 2) {
                        /*@ nullable @*/ ThousandBlock last = blocks[length - 1];
                        /*@ nullable @*/ ThousandBlock prev = blocks[length - 2];
                        if (last != null && prev != null && last.isZero() && prev.isZero()) {
                            result.append(getFormatSeparator());
                        }
                    }
                    result.append(unit);
                }
            } else {
                String unit = formato.getUnidadeInteiraNoSingular();
                if (!unit.isEmpty()) {
                    result.append(" ").append(unit);
                }
            }
        }
    }

    /*@
      @ private behavior
      @   requires result != null;
      @   requires blocks != null;
      @   requires 1 <= blocks.length && blocks.length <= Integer.MAX_VALUE / 3;
      @   assignable \everything;
      @   signals_only RuntimeException;
      @*/
    private void appendIntegers(StringBuffer result, ThousandBlock... blocks) {
        boolean[] hasStarted = new boolean[] { false };
        /*@
          @ loop_invariant 0 <= i && i <= blocks.length;
          @ loop_invariant hasStarted != null && hasStarted.length == 1;
          @ loop_assignable \everything;
          @ decreases blocks.length - i;
          @*/
        for (int i = 0; i < blocks.length; i++) {
            /*@ nullable @*/ ThousandBlock thousandBlock = blocks[i];
            if (thousandBlock == null || thousandBlock.numberValue < 0 || thousandBlock.numberValue > 999) {
                throw new IllegalArgumentException("Bloco inválido.");
            }
            if (!(hasStarted[0] && thousandBlock.isZero())) {
                int thousandPower = (blocks.length - i - 1);
                if (hasStarted[0]) {
                    if (thousandBlock.isUnitary()) {
                        result.append(getAndSeparator());
                    } else {
                        if (thousandPower < 1) {
                            result.append(getAndSeparator());
                        } else {
                            result.append(getThousandSeparator());
                        }
                    }
                }

                result.append(thousandBlock.toWords());

                if (thousandPower > 0) {
                    result.append(" ");
                    result.append(this.getString("1e" + 3 * thousandPower + "."
                            + (thousandBlock.isUnitary() ? "singular" : "plural")));
                }
                hasStarted[0] = true;
            }
        }
    }

    private final class ThousandBlock {

        private final /*@ spec_public @*/ int numberValue;

        //@ public invariant 0 <= this.numberValue && this.numberValue <= 999;

        /*@
          @ public normal_behavior
          @   requires 0 <= numberValue && numberValue <= 999;
          @   assignable \nothing;
          @   ensures this.numberValue == numberValue;
          @*/
        //@ pure
        public ThousandBlock(int numberValue) {
            super();
            this.numberValue = numberValue;
        }

        /*@
          @ public normal_behavior
          @   requires number != null;
          @   requires isValidBlockDigits(number);
          @   assignable \nothing;
          @   ensures 0 <= this.numberValue && this.numberValue <= 999;
          @   ensures number.length() == 1
          @             ==> this.numberValue == (number.charAt(0) - '0');
          @   ensures number.length() == 2
          @             ==> this.numberValue == (number.charAt(0) - '0') * 10 + (number.charAt(1) - '0');
          @   ensures number.length() == 3
          @             ==> this.numberValue == (number.charAt(0) - '0') * 100
          @                                   + (number.charAt(1) - '0') * 10
          @                                   + (number.charAt(2) - '0');
          @ also
          @ public exceptional_behavior
          @   requires number != null;
          @   requires number.length() > 3;
          @   assignable \nothing;
          @   signals_only IllegalArgumentException;
          @ also
          @ public exceptional_behavior
          @   requires number != null;
          @   requires number.length() <= 3 && !isValidBlockDigits(number);
          @   assignable \nothing;
          @   signals_only NumberFormatException;
          @*/
        //@ pure
        public ThousandBlock(String number) {
            super();
            int len = number.length();
            if (len > 3) {
                throw new IllegalArgumentException("ThousandBlock deve conter numeros" + " de no maximo 3 digitos.");
            }
            if (!isValidBlockDigits(number)) {
                throw new NumberFormatException("Bloco inválido: " + number);
            }
            if (len == 1) {
                this.numberValue = number.charAt(0) - '0';
            } else if (len == 2) {
                this.numberValue = (number.charAt(0) - '0') * 10 + (number.charAt(1) - '0');
            } else {
                this.numberValue = (number.charAt(0) - '0') * 100
                        + (number.charAt(1) - '0') * 10
                        + (number.charAt(2) - '0');
            }
        }

        /*@
          @ public normal_behavior
          @   assignable \nothing;
          @   ensures \result <==> (this.numberValue == 0);
          @*/
        //@ pure helper
        public boolean isZero() {
            return numberValue == 0;
        }

        /*@
          @ public normal_behavior
          @   assignable \nothing;
          @   ensures \result <==> (this.numberValue == 1);
          @*/
        //@ pure helper
        public boolean isUnitary() {
            return numberValue == 1;
        }

        /*@
          @ public behavior
          @   assignable \everything;
          @   ensures \result != null;
          @   signals_only RuntimeException;
          @*/
        public String toWords() {
            String result;
            if (numberValue <= 20) {
                result = NumericToWordsConverter.this.getNumber(numberValue);
            } else if (numberValue <= 99) {
                result = getNumberUnder100(numberValue);
            } else if (numberValue == 100) {
                result = NumericToWordsConverter.this.getNumber(100);
            } else {
                int c = (numberValue / 100) * 100;
                String centena;
                if (c == 100) {
                    centena = NumericToWordsConverter.this.getString("100+?");
                } else {
                    centena = NumericToWordsConverter.this.getNumber(c);
                }
                int resto = numberValue % 100;
                if (resto == 0) {
                    result = centena;
                } else {
                    result = centena + getAndSeparator() + getNumberUnder100(resto);
                }
            }
            return result;
        }

        /*@
          @ private behavior
          @   requires 0 <= number && number <= 99;
          @   assignable \everything;
          @   ensures \result != null;
          @   signals_only RuntimeException;
          @*/
        private String getNumberUnder100(int number) {
            String result;
            if (number <= 20) {
                result = getNumber(number);
            } else {
                int d = number / 10;
                int u = number % 10;
                String dezena = getNumber(d * 10);
                if (u == 0) {
                    result = dezena;
                } else {
                    String unidade = getNumber(u);
                    result = dezena + getTensSeparator() + unidade;
                }
            }
            return result;
        }

    }

    /*@
      @ private behavior
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private String getThousandSeparator() {
        return getString("sep.mil");
    }

    /*@
      @ private behavior
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private String getTensSeparator() {
        return getString("sep.dezena");
    }

    /*@
      @ private behavior
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private String getFormatSeparator() {
        return getString("sep.formato");
    }

    /*@
      @ private behavior
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private String getAndSeparator() {
        return getString("sep");
    }

    /*@
      @ private behavior
      @   requires paramMessage != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private String getString(String paramMessage) {
        return Messages.getString("Extenso." + paramMessage, locale);
    }

    /*@
      @ private normal_behavior
      @   assignable \nothing;
      @   ensures \result <==> ('0' <= c && c <= '9');
      @*/
    //@ pure helper
    private static /*@ spec_public @*/ boolean isAsciiDigit(char c) {
        return '0' <= c && c <= '9';
    }

    /*@
      @ private normal_behavior
      @   requires number != null;
      @   assignable \nothing;
      @   ensures \result <==> (
      @       (number.length() == 1 && isAsciiDigit(number.charAt(0)))
      @    || (number.length() == 2 && isAsciiDigit(number.charAt(0)) && isAsciiDigit(number.charAt(1)))
      @    || (number.length() == 3 && isAsciiDigit(number.charAt(0)) && isAsciiDigit(number.charAt(1)) && isAsciiDigit(number.charAt(2)))
      @   );
      @*/
    //@ pure helper
    private static /*@ spec_public @*/ boolean isValidBlockDigits(String number) {
        int len = number.length();
        if (len == 1) {
            return isAsciiDigit(number.charAt(0));
        }
        if (len == 2) {
            return isAsciiDigit(number.charAt(0)) && isAsciiDigit(number.charAt(1));
        }
        if (len == 3) {
            return isAsciiDigit(number.charAt(0)) && isAsciiDigit(number.charAt(1)) && isAsciiDigit(number.charAt(2));
        }
        return false;
    }

    /*@
      @ private normal_behavior
      @   requires 0 <= number && number <= 999;
      @   assignable \nothing;
      @   ensures \result != null;
      @   ensures \result.length() == 3;
      @   ensures \result.charAt(0) == (char) ('0' + (number / 100));
      @   ensures \result.charAt(1) == (char) ('0' + ((number / 10) % 10));
      @   ensures \result.charAt(2) == (char) ('0' + (number % 10));
      @*/
    //@ pure
    private static String formatThreeDigits(int number) {
        char d0 = (char) ('0' + (number / 100));
        char d1 = (char) ('0' + ((number / 10) % 10));
        char d2 = (char) ('0' + (number % 10));
        return new String(new char[] { d0, d1, d2 });
    }

    /*@
      @ private behavior
      @   requires 0 <= number && number <= 999;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private String getNumber(int number) {
        String formatted = formatThreeDigits(number);
        return Messages.getString("Extenso." + formatted, locale);
    }
}