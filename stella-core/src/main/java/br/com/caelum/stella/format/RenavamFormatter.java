package br.com.caelum.stella.format;

import java.util.regex.Pattern;

/**
 * @author Rafael Carvalho
 *
 */
public class RenavamFormatter implements Formatter {

    public static final /*@ non_null @*/ Pattern FORMATTED;
    public static final /*@ non_null @*/ Pattern UNFORMATTED;
    private static final /*@ spec_public non_null @*/ String FORMATTED_REPLACEMENT = "$1.$2-$3";
    private static final /*@ spec_public non_null @*/ String UNFORMATTED_REPLACEMENT = "$1$2$3";

    /*@
      @ ensures FORMATTED != null;
      @ ensures UNFORMATTED != null;
      @ static_initializer
      @*/
    static {
        FORMATTED = Pattern.compile("(\\d{2,4}).(\\d{6})-(\\d{1})");
        UNFORMATTED = Pattern.compile("(\\d{2,4})(\\d{6})(\\d{1})");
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
    public RenavamFormatter() {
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
