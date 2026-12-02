package br.com.caelum.stella.format;

import java.util.regex.Pattern;

/**
 * @author Edenir Norberto Anschau
 *
 */
public class CEPFormatter implements Formatter {

    public static final /*@ non_null @*/ Pattern FORMATED;
    public static final /*@ non_null @*/ Pattern UNFORMATED;
    private static final /*@ spec_public non_null @*/ String FORMATED_REPLACEMENT = "$1-$2";
    private static final /*@ spec_public non_null @*/ String UNFORMATED_REPLACEMENT = "$1$2";

    /*@
      @ ensures FORMATED != null;
      @ ensures UNFORMATED != null;
      @ static_initializer
      @*/
    static {
        FORMATED = Pattern.compile("(\\d{5})-(\\d{3})");
        UNFORMATED = Pattern.compile("(\\d{5})(\\d{3})");
    }

    private final /*@ spec_public @*/ BaseFormatter base;

    //@ public invariant this.base != null;
    //@ public invariant this.base.formatted == FORMATED;
    //@ public invariant this.base.formattedReplacement == FORMATED_REPLACEMENT;
    //@ public invariant this.base.unformatted == UNFORMATED;
    //@ public invariant this.base.unformattedReplacement == UNFORMATED_REPLACEMENT;

    /*@
      @ public normal_behavior
      @   ensures this.base != null;
      @   ensures this.base.formatted == FORMATED;
      @   ensures this.base.formattedReplacement == FORMATED_REPLACEMENT;
      @   ensures this.base.unformatted == UNFORMATED;
      @   ensures this.base.unformattedReplacement == UNFORMATED_REPLACEMENT;
      @*/
    //@ pure
    public CEPFormatter() {
        this.base = new BaseFormatter(FORMATED, FORMATED_REPLACEMENT, UNFORMATED, UNFORMATED_REPLACEMENT);
    }

    /*@
      @ also
      @ public behavior
      @   requires value != null;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @ also
      @ public exceptional_behavior
      @   requires value == null;
      @   signals_only IllegalArgumentException;
      @*/
    @Override
    public String format(/*@ nullable @*/ String value) throws IllegalArgumentException {
        return base.format(value);
    }

    /*@
      @ also
      @ public behavior
      @   requires value != null;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @ also
      @ public exceptional_behavior
      @   requires value == null;
      @   signals_only IllegalArgumentException;
      @*/
    @Override
    public String unformat(/*@ nullable @*/ String value) throws IllegalArgumentException {
        return base.unformat(value);
    }

    /*@
      @ also
      @ public behavior
      @   requires value != null;
      @   assignable \everything;
      @   signals_only RuntimeException;
      @*/
    @Override
    public boolean isFormatted(String value) {
        return base.isFormatted(value);
    }

    /*@
      @ also
      @ public behavior
      @   requires value != null;
      @   assignable \everything;
      @   signals_only RuntimeException;
      @*/
    @Override
    public boolean canBeFormatted(String value) {
        return base.canBeFormatted(value);
    }

}