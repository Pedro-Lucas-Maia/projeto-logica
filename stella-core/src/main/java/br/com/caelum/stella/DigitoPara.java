package br.com.caelum.stella;

import java.util.*;

/**
 * Uma fluent interface para o cálculo de dígitos, que é usado em diversos boletos e 
 * documentos. 
 * 
 * Para exemplificar, o dígito do trecho 0000039104766 para os multiplicadores indo de 
 * 2 a 7 e usando módulo 11 é a seguinte:
 * 
 * <pre>
 *	0  0  0  0  0  3  9  1  0  4  7  6  6 (trecho numérico)
 *	2  7  6  5  4  3  2  7  6  5  4  3  2 (multiplicadores, da direita para a esquerda e ciclando)
 *	----------------------------------------- multiplicações algarismo a algarismo 
 *	 0  0  0  0  0  9 18  7  0 20 28 18 12 -- soma = 112
 * </pre>
 * 
 * Tira-se o módulo dessa soma e, então, calcula-se o complementar do módulo e, se o número 
 * for 0, 10 ou 11, o dígito passa a ser 1.
 * 
 * <pre>
 * 		soma = 112
 * 		soma % 11 = 2
 * 		11 - (soma % 11) = 9
 * </pre>
 * 
 * @author ceci
 */
public class DigitoPara {

	private static final int ZERO_ASCII = 48;
	private /*@ spec_public @*/ LinkedList<Integer> numero;
	private /*@ spec_public @*/ List<Integer> multiplicadores = new ArrayList<Integer>();
	private /*@ spec_public @*/ boolean complementar;
	private /*@ spec_public @*/ int modulo;
	private /*@ spec_public @*/ boolean somarIndividual;
	private /*@ spec_public @*/ Map<Integer,String> substituicoes;

	//@ public invariant this.numero != null;
	//@ public invariant this.multiplicadores != null;
	//@ public invariant this.multiplicadores.size() > 0;
	//@ public invariant !this.multiplicadores.isEmpty();
	//@ public invariant this.numero != this.multiplicadores;
	//@ public invariant this.substituicoes != null;
	//@ public invariant this.modulo > 0;

	/**
	 * Cria o objeto a ser preenchido com interface fluente e armazena o trecho numérico
	 * em uma lista de algarismos. Isso é necessário porque a linha digitada pode ser 
	 * muito maior do que um int suporta.
	 * 
	 * @param trecho Refere-se à linha numérica sobre a qual o dígito deve ser calculado
	 */
	/*@
	  @ public normal_behavior
	  @ 	requires trecho != null;
	  @ 	ensures this.modulo == 11;
	  @ 	ensures !this.complementar;
	  @ 	ensures !this.somarIndividual;
	  @ 	ensures !this.multiplicadores.isEmpty();
	  @*/
	public DigitoPara(String trecho) {
		this.multiplicadores = new ArrayList<Integer>();
		/*@
		  @ loop_invariant 2 <= i;
		  @ loop_invariant i <= 10;
		  @ loop_invariant this.multiplicadores.size() == i - 2;
		  @ loop_assignable i, this.multiplicadores.values;
		  @ decreases 10 - i;
		  @*/
		for (int i = 2; i <= 9; i++) {
			this.multiplicadores.add(i);
		}
		this.modulo = 11;
		this.substituicoes = new HashMap<Integer, String>();
		this.numero = new LinkedList<Integer>();
		char[] digitos = trecho.toCharArray();
		/*@
		  @ loop_invariant -1 <= i;
		  @ loop_invariant i < digitos.length;
		  @ loop_assignable i, this.numero.values;
		  @ decreases i + 1;
		  @*/
		for (int i = digitos.length - 1; i >= 0; i--) {
			this.numero.add(((int) digitos[i]) - ZERO_ASCII);
		}
	}

	/**
	 * Para multiplicadores (ou pesos) sequenciais e em ordem crescente, esse método permite 
	 * criar a lista de multiplicadores que será usada ciclicamente, caso o número base seja
	 * maior do que a sequência de multiplicadores. Por padrão os multiplicadores são iniciados
	 * de 2 a 9. No momento em que você inserir outro valor este default será sobrescrito.
	 * 
	 * @param inicio Primeiro número do intervalo sequencial de multiplicadores
	 * @param fim Último número do intervalo sequencial de multiplicadores
	 * @return this
	 */
	/*@
	  @ public normal_behavior
	  @ 	requires 0 <= inicio;
	  @ 	requires inicio <= fim;
	  @ 	requires fim < Integer.MAX_VALUE;
	  @ 	assignable this.multiplicadores;
	  @ 	ensures !this.multiplicadores.isEmpty();
	  @ 	ensures this.multiplicadores.size() == fim - inicio + 1;
	  @ 	ensures \result == this;
	  @*/
	public DigitoPara comMultiplicadoresDeAte(int inicio, int fim) {
		this.multiplicadores = new ArrayList<Integer>();
		/*@
		  @ loop_invariant inicio <= i;
		  @ loop_invariant i <= fim + 1;
		  @ loop_invariant this.multiplicadores.size() == i - inicio;
		  @ loop_assignable i, this.multiplicadores.values;
		  @ decreases fim - i + 1;
		  @*/
		for (int i = inicio; i <= fim; i++) {
			multiplicadores.add(i);
		}
		return this;
	}

	/**
	 * Há documentos em que os multiplicadores não usam todos os números de um intervalo 
	 * ou alteram sua ordem. Nesses casos, a lista de multiplicadores pode ser passada 
	 * através de varargs.
	 * 
	 * @param multiplicadoresEmOrdem Sequência de inteiros com os multiplicadores em ordem
	 * @return this
	 */
	/*@
	  @ public normal_behavior
	  @ 	requires multiplicadoresEmOrdem != null;
	  @ 	requires multiplicadoresEmOrdem.length > 0;
	  @ 	assignable this.multiplicadores;
	  @ 	ensures !this.multiplicadores.isEmpty();
	  @ 	ensures \result == this;
	  @*/
	public DigitoPara comMultiplicadores(Integer... multiplicadoresEmOrdem) {
		this.multiplicadores = Arrays.asList(multiplicadoresEmOrdem);
		return this;
	}
	
	/**
	 * É comum que os geradores de dígito precisem do complementar do módulo em vez
	 * do módulo em sí. Então, a chamada desse método habilita a flag que é usada 
	 * no método mod para decidir se o resultado devolvido é o módulo puro ou seu 
	 * complementar.
	 * 
	 * @return this
	 */
	/*@
	  @ public normal_behavior
	  @ 	assignable this.complementar;
	  @ 	ensures this.complementar == true;
	  @ 	ensures \result == this;
	  @*/
	public DigitoPara complementarAoModulo() {
		this.complementar = true;
		return this;
	}

	/*@
	  @ public normal_behavior
	  @ 	requires substituto != null;
	  @ 	requires i != null;
	  @ 	assignable this.substituicoes.objectState;
	  @ 	ensures \result == this;
	  @*/
	public DigitoPara trocandoPorSeEncontrar(String substituto, Integer... i) {
		/*@
		  @ loop_invariant 0 <= \count;
		  @ loop_invariant \count <= i.length;
		  @ loop_assignable this.substituicoes.objectState;
		  @ decreases i.length - \count;
		  @*/
		for (Integer integer : i) {
			substituicoes.put(integer, substituto);
		}
		return this;
	}

	/**
	 * @param modulo Inteiro pelo qual o resto será tirado e também seu complementar.
	 * 			O valor padrão é 11.
	 * 
	 * @return this
	 */
	/*@
	  @ public normal_behavior
	  @ 	requires modulo > 0;
	  @ 	assignable this.modulo;
	  @		ensures this.modulo == modulo;
	  @ 	ensures \result == this;
	  @*/
	public DigitoPara mod(int modulo) {
		this.modulo = modulo;
		return this;
	}
	
	/**
	 * Indica se ao calcular o módulo, se a soma dos resultados da multiplicação deve ser
	 * considerado digito a dígito.
	 * 
	 * Ex: 2 X 9 = 18, irá somar 9 (1 + 8) invés de 18 ao total.
	 * 
	 * @return this
	 */
	/*@
	  @ public normal_behavior
	  @ 	assignable this.somarIndividual;
	  @ 	ensures this.somarIndividual == true;
	  @		ensures \result == this;
	  @*/
	public DigitoPara somandoIndividualmente(){
		this.somarIndividual = true;
		return this;
	}
	
	/**
	 * Faz a soma geral das multiplicações dos algarismos pelos multiplicadores, tira o 
	 * módulo e devolve seu complementar.
	 * 
	 * @return String o dígito vindo do módulo com o número passado e configurações extra.
	 */
	/*@
	  @ public behavior
	  @ 	ensures \result != null;
	  @ 	signals_only RuntimeException;
	  @*/
	//@ pure
	//@ code_java_math
	public String calcula() {
		int soma = 0;
		int multiplicadorDaVez = 0;
		int tamanho = numero.size();
		/*@
		  @ loop_invariant 0 <= i;
		  @ loop_invariant 0 <= multiplicadorDaVez;
		  @ loop_invariant multiplicadorDaVez < this.multiplicadores.size();
		  @ loop_assignable i, soma, multiplicadorDaVez;
		  @ decreases tamanho - i;
		  @*/
		for (int i = 0; i < tamanho; i++) {
			int algarismo = numero.get(i);
			int multiplicador = multiplicadores.get(multiplicadorDaVez);
			int total = algarismo * multiplicador;
			soma += somarIndividual ? somaDigitos(total) : total;
			multiplicadorDaVez = proximoMultiplicador(multiplicadorDaVez);
		}
		int resultado = soma % modulo;
		if (complementar)
			resultado = modulo - resultado;

		/*@ nullable @*/ String substituto = substituicoes.get(resultado);
		if (substituto != null) {
			return substituto;
		}
		return String.valueOf(resultado);
	}
	
	
	/**
	 * soma os dígitos do número (até 2)
	 * 
	 * Ex: 18 => 9 (1+8), 12 => 3 (1+2)
	 * 
	 * @param total
	 * @return
	 */
	/*@
	  @ private normal_behavior
	  @ 	ensures \result == (total / 10) + (total % 10);
	  @*/
	//@pure
	private int somaDigitos(int total) {
		return (total / 10) + (total % 10);
	}

	/**
	 * Devolve o próximo multiplicador a ser usado, isto é, a próxima posição da lista de
	 * multiplicadores ou, se chegar ao fim da lista, a primeira posição, novamente.
	 *  
	 * @param multiplicadorDaVez Essa é a posição do último multiplicador usado.
	 * @return próximo multiplicador
	 */
	/*@
	  @ private normal_behavior
	  @ 	requires 0 <= multiplicadorDaVez;
	  @ 	requires multiplicadorDaVez < this.multiplicadores.size();
	  @ 	ensures 0 <= \result;
	  @ 	ensures \result < this.multiplicadores.size();
	  @ 	ensures (multiplicadorDaVez + 1 == this.multiplicadores.size()) ==> \result == 0;
	  @ 	ensures (multiplicadorDaVez + 1 < this.multiplicadores.size()) ==> \result == multiplicadorDaVez + 1;
	  @*/
	//@pure
	private int proximoMultiplicador(int multiplicadorDaVez) {
		multiplicadorDaVez++;
		if (multiplicadorDaVez == multiplicadores.size())
			multiplicadorDaVez = 0;
		return multiplicadorDaVez;
	}

	/**
	 * Adiciona um dígito no final do trecho numérico.
	 *  
	 * @param digito É o dígito a ser adicionado.
	 * @return this
	 */
	/*@
	  @ public behavior
	  @ 	requires digito != null;
	  @ 	requires Integer.parseable(digito, 10);
	  @ 	assignable this.numero.objectState;
	  @ 	ensures \result == this;
	  @ 	signals_only RuntimeException;
	  @ also
	  @ public exceptional_behavior
	  @ 	requires digito != null;
	  @ 	requires !Integer.parseable(digito, 10);
	  @ 	assignable \nothing;
	  @ 	signals_only NumberFormatException;
	  @*/
	public DigitoPara addDigito(String digito) {
		Integer valor = Integer.valueOf(digito);
		this.numero.add(0, valor);
		return this;
	}
}
