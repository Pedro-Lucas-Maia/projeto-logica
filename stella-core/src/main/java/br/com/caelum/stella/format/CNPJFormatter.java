package br.com.caelum.stella.format;

import java.util.regex.Pattern;

/**
 * @author Leonardo Bessa
 *
 */
public class CNPJFormatter implements Formatter {

    public static final /*@ non_null @*/ Pattern FORMATTED;
    public static final /*@ non_null @*/ Pattern UNFORMATTED;
    private static final /*@ spec_public non_null @*/ String FORMATTED_REPLACEMENT = "$1.$2.$3/$4-$5";
    private static final /*@ spec_public non_null @*/ String UNFORMATTED_REPLACEMENT = "$1$2$3$4$5";

    /*@
      @ ensures FORMATTED != null;
      @ ensures UNFORMATTED != null;
      @ static_initializer
      @*/
    static {
        FORMATTED = Pattern.compile("([0-9A-Z]{2})[.]([0-9A-Z]{3})[.]([0-9A-Z]{3})/([0-9A-Z]{4})-([0-9]{2})");
        UNFORMATTED = Pattern.compile("([0-9A-Z]{2})([0-9A-Z]{3})([0-9A-Z]{3})([0-9A-Z]{4})([0-9]{2})");
    }

    private final /*@ spec_public @*/ BaseFormatter base;

    //@ public invariant this.base != null;
    //@ public invariant this.base.formatted == FORMATTED;
    //@ public invariant this.base.formattedReplacement == FORMATTED_REPLACEMENT;
    //@ public invariant this.base.unformatted == UNFORMATTED;
    //@ public invariant this.base.unformattedReplacement == UNFORMATTED_REPLACEMENT;

    /*@
      @ public normal_behavior
      @   ensures this.base != null;
      @   ensures this.base.formatted == FORMATTED;
      @   ensures this.base.formattedReplacement == FORMATTED_REPLACEMENT;
      @   ensures this.base.unformatted == UNFORMATTED;
      @   ensures this.base.unformattedReplacement == UNFORMATTED_REPLACEMENT;
      @*/
    //@ pure
    public CNPJFormatter() {
        this.base = new BaseFormatter(FORMATTED, FORMATTED_REPLACEMENT, UNFORMATTED, UNFORMATTED_REPLACEMENT);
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
    public String format(/*@ nullable @*/ String value) {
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
    public String unformat(/*@ nullable @*/ String value) {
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
