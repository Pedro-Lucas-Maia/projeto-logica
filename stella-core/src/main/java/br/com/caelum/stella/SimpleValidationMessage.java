package br.com.caelum.stella;

/**
 * Implementação básica e imutável. Apenas guarda a mensagem.
 * 
 * @author Fabio Kung
 */
public class SimpleValidationMessage implements ValidationMessage {
    private final /*@ spec_public @*/ String message;

    //@ public invariant this.message != null;
    //@ public represents modelString = this.message.chars;

    /*@
      @ public normal_behavior
      @   requires message != null;
      @   ensures this.message == message;
      @*/
    //@ pure
    public SimpleValidationMessage(String message) {
        this.message = message;
    }

    /**
     * @see br.com.caelum.stella.ValidationMessage#getMessage()
     */
    /*@
      @ also
      @ public normal_behavior
      @   ensures \result == this.message;
      @*/
    //@ spec_pure
    public String getMessage() {
        return this.message;
    }
    
    /*@
      @ also
      @ public normal_behavior
      @   ensures \result == this.message;
      @*/
    //@ pure
    @Override
    public String toString() {
    	return this.getMessage();
    }
}
