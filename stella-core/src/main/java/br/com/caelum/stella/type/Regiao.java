package br.com.caelum.stella.type;

import static br.com.caelum.stella.type.Estado.*;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Representa as divisões regionais do território brasileiro.
 *
 * @author <a href="mailto:hprange@gmail.com">Henrique Prange</a>
 */
public enum Regiao {
	CENTRO_OESTE(DF, GO, MT, MS),
	NORDESTE(AL, BA, CE, MA, PB, PE, PI, RN, SE),
	NORTE(AC, AM, AP, PA, RO, RR, TO),
	SUDESTE(ES, MG, RJ, SP),
	SUL(PR, RS, SC);

	//@ public static invariant CENTRO_OESTE != null;
	//@ public static invariant NORDESTE != null;
	//@ public static invariant NORTE != null;
	//@ public static invariant SUDESTE != null;
	//@ public static invariant SUL != null;

	private final /*@ spec_public @*/ Set<Estado> estados;

	//@ public invariant this.estados != null;

	/*@
	  @ private behavior
	  @   requires estados != null;
	  @   requires estados.length > 0;
	  @   requires (\forall int k; 0 <= k && k < estados.length; estados[k] != null);
	  @   assignable \everything;
	  @   ensures this.estados != null;
	  @   signals_only RuntimeException;
	  @*/
	private Regiao(Estado... estados) {
		this.estados = criarConjunto(estados);
	}

	/*@
	  @ private behavior
	  @   requires estados != null;
	  @   requires estados.length > 0;
	  @   requires (\forall int k; 0 <= k && k < estados.length; estados[k] != null);
	  @   assignable \everything;
	  @   ensures \result != null;
	  @   signals_only RuntimeException;
	  @*/
	private static Set<Estado> criarConjunto(Estado[] estados) {
		Set<Estado> set = new LinkedHashSet<Estado>();
		/*@
		  @ loop_invariant 0 <= i && i <= estados.length;
		  @ loop_invariant set != null;
		  @ loop_assignable i, set.objectState;
		  @ decreases estados.length - i;
		  @*/
		for (int i = 0; i < estados.length; i++) {
			/*@ nullable @*/ Estado estado = estados[i];
			if (estado == null) {
				throw new IllegalArgumentException("Estado não pode ser nulo");
			}
			set.add(estado);
		}
		return Collections.unmodifiableSet(set);
	}

	/**
	 * A lista de estados que compõem essa região.
	 *
	 * @return Retorna uma lista dos estados que compõem essa região.
	 */
	/*@
	  @ public normal_behavior
	  @   assignable \nothing;
	  @   ensures \result == this.estados;
	  @   ensures \result != null;
	  @*/
	//@ spec_pure
	public Set<Estado> estados() {
		return estados;
	}

	/**
	 * Verifica se o estado informado faz parte dessa região.
	 *
	 * @param estado Um estado do território brasileiro.
	 * @return Retorna {@code true} se o estado fizer parte dessa região ou {@code false} caso contrário.
	 */
	/*@
	  @ public normal_behavior
	  @   requires estado == null;
	  @   assignable \nothing;
	  @   ensures !\result;
	  @ also
	  @ public behavior
	  @   requires estado != null;
	  @   assignable \nothing;
	  @   signals_only RuntimeException;
	  @*/
	//@ pure
	public boolean compostaPor(/*@ nullable @*/ Estado estado) {
		if (estado == null) {
			return false;
		}
		return estados().contains(estado);
	}
}
