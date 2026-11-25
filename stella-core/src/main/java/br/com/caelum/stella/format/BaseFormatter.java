package br.com.caelum.stella.format;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BaseFormatter implements Formatter {

    private final /*@ spec_public @*/ Pattern formatted;

    private final /*@ spec_public @*/ String formattedReplacement;

    private final /*@ spec_public @*/ Pattern unformatted;

    private final /*@ spec_public @*/ String unformattedReplacement;

    /*@
      @ also
      @ public exceptional_behavior
      @   requires value == null;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    @Override
	public String format(/*@ nullable @*/ String value) throws IllegalArgumentException {
        String result;
        if (value == null) {
            throw new IllegalArgumentException("Value may not be null.");
        }
        Matcher matcher = unformatted.matcher(value);
        result = matchAndReplace(matcher, formattedReplacement);
        return result;
    }

    /*@
      @ also
      @ public exceptional_behavior
      @   requires value == null;
      @   assignable \nothing;
      @   signals_only IllegalArgumentException;
      @*/
    @Override
	public String unformat(/*@ nullable @*/ String value) throws IllegalArgumentException {
        String result;
        if (value == null) {
            throw new IllegalArgumentException("Value may not be null.");
        }

        Matcher unformattedMatcher = unformatted.matcher(value);
        if(unformattedMatcher.matches()){
        	return value;
        }

        Matcher matcher = formatted.matcher(value);
        result = matchAndReplace(matcher, unformattedReplacement);
        return result;
    }

    /*@
      @ also
      @ public behavior
      @   requires value != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public boolean isFormatted(String value) {
    	return formatted.matcher(value).matches();
    }

    /*@
      @ also
      @ public behavior
      @   requires value != null;
      @   signals_only RuntimeException;
      @*/
    @Override
    public boolean canBeFormatted(String value) {
    	return unformatted.matcher(value).matches();
    }

    /*@
      @ private behavior
      @   requires matcher != null;
      @   requires replacement != null;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    private String matchAndReplace(Matcher matcher, String replacement) {
        /*@ nullable @*/ String result = null;
        if (matcher.matches()) {
            result = matcher.replaceAll(replacement);
        } else {
            throw new IllegalArgumentException("Value is not properly formatted.");
        }
        return result;
    }

    /*@
      @ public normal_behavior
      @   requires formatted != null;
      @   requires formattedReplacement != null;
      @   requires unformatted != null;
      @   requires unformattedReplacement != null;
      @   ensures this.formatted == formatted;
      @   ensures this.formattedReplacement == formattedReplacement;
      @   ensures this.unformatted == unformatted;
      @   ensures this.unformattedReplacement == unformattedReplacement;
      @*/
    //@ pure
    public BaseFormatter(Pattern formatted, String formattedReplacement, Pattern unformatted, String unformattedReplacement) {
        super();
        this.formatted = formatted;
        this.formattedReplacement = formattedReplacement;
        this.unformatted = unformatted;
        this.unformattedReplacement = unformattedReplacement;
    }

}
