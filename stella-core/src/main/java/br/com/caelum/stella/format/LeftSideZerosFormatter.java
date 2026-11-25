package br.com.caelum.stella.format;

/**
 * Formatador que insere ou remove zeros a esquerda de um String que <b>deve</b>
 * representar um numero decimal.
 *
 * @author Leonardo Bessa
 *
 */
public class LeftSideZerosFormatter implements Formatter {

    /**
     * Tamanaho da cadeia a ser retornada quando se chama o metodo
     * {@link #format(String)}
     */
    private final /*@ spec_public @*/ int formattedLength;

    //@ public invariant this.formattedLength >= 0;

    /**
     * @param formattedLength
     *            tamanaho da cadeia a ser retornada quando se chama o metodo
     *            {@link #format(String)}
     */
    /*@
      @ public normal_behavior
      @   requires formattedLength >= 0;
      @   ensures this.formattedLength == formattedLength;
      @*/
    //@ pure
    public LeftSideZerosFormatter(int formattedLength) {
        super();
        this.formattedLength = formattedLength;
    }

    /*@
      @ also
      @ public normal_behavior
      @   requires value != null;
      @   requires canBeFormatted(value);
      @   assignable \nothing;
      @   ensures \result != null;
      @   ensures \result.length() == this.formattedLength;
      @ also
      @ public exceptional_behavior
      @   requires value != null;
      @   requires !canBeFormatted(value);
      @   assignable \nothing;
      @   signals_only RuntimeException;
      @*/
    @Override
	public String format(/*@ nullable @*/ String value) {
        if (!canBeFormatted(value)) {
            throw new IllegalArgumentException("Argument value must have only " + formattedLength + " digits at most.");
        }
        String formated = value;
        /*@
          @ loop_invariant formated != null;
          @ loop_invariant formated.length() >= value.length();
          @ loop_invariant formated.length() <= this.formattedLength;
          @ loop_assignable formated;
          @ decreases this.formattedLength - formated.length();
          @*/
        while (formated.length() < formattedLength) {
            formated = "0" + formated;
        }
        return formated;
    }

    /*@
      @ also
      @ public normal_behavior
      @   requires value != null;
      @   requires Integer.parseable(value, 10);
      @   assignable \nothing;
      @   ensures \result != null;
      @ also
      @ public exceptional_behavior
      @   requires value != null;
      @   requires !Integer.parseable(value, 10);
      @   assignable \nothing;
      @   signals_only NumberFormatException;
      @*/
    @Override
	public String unformat(/*@ nullable @*/ String value) {
        Integer integer = Integer.valueOf(value);
        String formated = integer.toString();
        return formated;
    }

    /*@
      @ also
      @ public normal_behavior
      @   requires value != null;
      @   ensures \result <==> (value.length() == this.formattedLength
      @                         && isOnlyDigits(value));
      @*/
    //@ pure
    @Override
    public boolean isFormatted(String value) {
    	return value.length() == formattedLength && isOnlyDigits(value);
    }

    /*@
      @ also
      @ public normal_behavior
      @   requires value != null;
      @   ensures \result <==> (value.length() <= this.formattedLength
      @                         && isOnlyDigits(value));
      @*/
    //@ pure
    @Override
    public boolean canBeFormatted(String value) {
    	return value.length() <= formattedLength && isOnlyDigits(value);
    }

    /*@
      @ private normal_behavior
      @   requires value != null;
      @   ensures \result <==> (\forall int k; 0 <= k && k < value.length();
      @                          '0' <= value.charAt(k) && value.charAt(k) <= '9');
      @*/
    //@ pure
    private /*@ spec_public @*/ boolean isOnlyDigits(String value) {
        /*@
          @ loop_invariant 0 <= i;
          @ loop_invariant i <= value.length();
          @ loop_invariant (\forall int k; 0 <= k && k < i;
          @                   '0' <= value.charAt(k) && value.charAt(k) <= '9');
          @ loop_assignable i;
          @ decreases value.length() - i;
          @*/
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}
