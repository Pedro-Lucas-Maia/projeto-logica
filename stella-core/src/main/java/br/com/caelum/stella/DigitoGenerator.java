package br.com.caelum.stella;

import java.util.Random;

public class DigitoGenerator {
	private static final /*@ spec_public @*/ Random RANDOM = new Random();

	//@ public static invariant RANDOM != null;

	/*@
	  @ public normal_behavior
	  @   requires quantidade >= 0;
	  @   assignable RANDOM.content;
	  @   ensures \result != null;
	  @   ensures \result.length() == quantidade;
	  @   ensures (\forall int k; 0 <= k && k < \result.length();
	  @             '1' <= \result.charAt(k) && \result.charAt(k) <= '9');
	  @   ensures (quantidade > 0) ==> ('1' <= \result.charAt(0) && \result.charAt(0) <= '9');
	  @   ensures (quantidade > 1) ==> ('1' <= \result.charAt(1) && \result.charAt(1) <= '9');
	  @   ensures (quantidade > 2) ==> ('1' <= \result.charAt(2) && \result.charAt(2) <= '9');
	  @   ensures (quantidade > 3) ==> ('1' <= \result.charAt(3) && \result.charAt(3) <= '9');
	  @*/
	public String generate(int quantidade) {
		final char[] digitos = new char[quantidade];
		/*@
		  @ loop_invariant 0 <= i <= quantidade;
		  @ loop_invariant (\forall int k; 0 <= k < i;
		  @                   '1' <= digitos[k] <= '9');
		  @ loop_assignable i, RANDOM.content, digitos[*];
		  @ decreases quantidade - i;
		  @*/
		for (int i = 0; i < quantidade; i++) {
			digitos[i] = (char) ('1' + RANDOM.nextInt(9));
		}
		return new String(digitos);
	}
}
