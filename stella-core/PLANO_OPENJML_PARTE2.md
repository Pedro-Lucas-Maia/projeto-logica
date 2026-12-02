# Plano de Anotação com OpenJML — Parte 2 (Formatadores, Extenso e Base de Validação)

Este documento dá sequência ao `PLANO_OPENJML_PARTE1.md` para a anotação formal do módulo **stella-core** com **OpenJML 21 (`--esc`)**, na disciplina de *Lógica Aplicada à Engenharia de Software*.

---

## 1. Panorama Pós-Fase 1 e Estratégia Bottom-Up da Fase 2

Na **Parte 1**, foram anotados **26 dos 83 arquivos** do `stella-core`, cobrindo toda a Camada 0 e Camada 1 (`DigitoGenerator`, `DigitoPara`, `Formatter`, `LeftSideZerosFormatter`, `BaseFormatter`, `ValidationMessage`, `SimpleValidationMessage`, `InvalidValue`, `InvalidStateException`, `MessageProducer`, `SimpleMessageProducer`, `Validator`, `FormatoDeExtenso` + 4 implementações, `Messages`, `LengthError` e os 7 enums `validation.error.*`).

Restam **57 arquivos**. Seguindo a verificação modular estática (`--esc`), a **Parte 2** ataca exatamente as **Camadas 2 e 2.5** — classes cujas dependências já estão 100% especificadas na Parte 1 (ou na própria Parte 2, dentro da frente do mesmo integrante):

1. **Fechamento integral de 3 pacotes**: `br.com.caelum.stella` (raiz), `br.com.caelum.stella.format` e `br.com.caelum.stella.inwords`.
2. **Construção de toda a infraestrutura de validação**: `BaseValidator`, `RejectAllValidator`, `LengthValidator`, `LogicOrComposedValidator` e `AbstractIEValidator` (que destrava sozinho os **28 validadores estaduais de Inscrição Estadual** para a Parte 3).
3. **Primeiras pontas completas de domínio**: `tinytype.CEP` e `AgenciaBancariaValidator`.

Ao final desta fase, o projeto chegará a **42 de 83 arquivos anotados (>50% do sistema)**, deixando o grafo restante livre de ciclos até a camada final de `Estado`.

---

## 2. Ajuste Arquitetural Prévio: Quebra de Ciclos `Formatter <-> Validator`

Ao testar o OpenJML 21 (`--esc`) nos formatadores concretos, identificou-se um acoplamento circular artificial em 4 pares de classes:

- `CPFFormatter` lê `CPFValidator.FORMATED` / `UNFORMATED`, enquanto `CPFValidator` instancia `new CPFFormatter()`.
- `CNPJFormatter` lê `CNPJValidator.FORMATTED` / `UNFORMATTED`, enquanto `CNPJValidator` instancia `new CNPJFormatter()`.
- `NITFormatter` lê `NITValidator.FORMATED` / `UNFORMATED`, enquanto `NITValidator` instancia `new NITFormatter()`.
- `TituloEleitoralFormatter` lê `TituloEleitoralValidator.FORMATED` / `UNFORMATED`, enquanto `TituloEleitoralValidator` instancia `new TituloEleitoralFormatter()` **e ainda importa `type.Estado`** (que referencia os 28 `IE*Validator` e usa `enum` com método abstrato, travando o `--esc` de `TituloEleitoralFormatter` prematuramente).

Já em `CEPFormatter` e `RenavamFormatter`, o próprio projeto original declarou os `Pattern` dentro do `Formatter`!

### Modificação permitida (preservando 100% da API pública e intenção original)
Nos 4 formatadores acima (`CPFFormatter`, `CNPJFormatter`, `NITFormatter`, `TituloEleitoralFormatter`):
1. Declarar as constantes `public static final Pattern` diretamente no respectivo `*Formatter`, inicializadas em bloco `static { ... }` com `/*@ static_initializer @*/` (evitando também o *warning* do OpenJML 21 sobre `static final` sem `static_initializer`, exatamente como feito em `Messages.java` na Parte 1).
2. Nos respectivos `*Validator`, manter os campos públicos apontando para o formatador (`public static final Pattern FORMATED = CPFFormatter.FORMATED;`).

Com essa inversão simples:
- Nenhum teste ou cliente externo quebra (os campos públicos continuam existindo com a mesma referência).
- Os 6 formatadores concretos passam a depender **exclusivamente** de `Formatter` e `BaseFormatter` (Parte 1), podendo ser verificados isoladamente com `--esc`.

---

## 3. Mapa de Dependências da Parte 2 (16 Arquivos)

### Camada 2A — Zero dependências pendentes (dependem apenas da Parte 1)

| Arquivo | Linhas | Depende de (Parte 1) | Complexidade `--esc` |
| --- | ---: | --- | --- |
| `format.CEPFormatter` | 40 | `Formatter`, `BaseFormatter` | Baixa |
| `format.RenavamFormatter` | 39 | `Formatter`, `BaseFormatter` | Baixa |
| `format.CPFFormatter` *(pós-inversão)* | 37 | `Formatter`, `BaseFormatter` | Baixa-Média |
| `format.CNPJFormatter` *(pós-inversão)* | 36 | `Formatter`, `BaseFormatter` | Baixa-Média |
| `format.NITFormatter` *(pós-inversão)* | 35 | `Formatter`, `BaseFormatter` | Baixa-Média |
| `format.TituloEleitoralFormatter` *(pós-inversão)* | 34 | `Formatter`, `BaseFormatter` | Baixa-Média |
| `inwords.FormatoDeMoeda` | 50 | `FormatoDeExtenso`, `FormatoDeReal`, `FormatoDeDolar`, `Messages` | Baixa-Média |
| `inwords.NumericToWordsConverter` *(+ `ThousandBlock`)* | 288 | `FormatoDeExtenso`, `Messages` | Muito Alta |
| `ResourceBundleMessageProducer` | 90 | `MessageProducer`, `SimpleValidationMessage`, `ValidationMessage`, `InvalidValue` | Média |
| `validation.BaseValidator` | 68 | `MessageProducer`, `SimpleMessageProducer`, `ValidationMessage`, `InvalidStateException`, `InvalidValue` | Média |
| `validation.RejectAllValidator` | 54 | `Validator`, `MessageProducer`, `ValidationMessage`, `InvalidStateException`, `InvalidValue` | Média |
| `validation.LogicOrComposedValidator` | 121 | `Validator`, `MessageProducer`, `ValidationMessage`, `InvalidStateException`, `InvalidValue` | Alta |
| `validation.AgenciaBancariaValidator` | 110 | `Validator`, `DigitoGenerator`, `MessageProducer`, `SimpleMessageProducer`, `ValidationMessage`, `InvalidStateException`, `AgenciaBancariaError` | Alta |

### Camada 2B — Dependem apenas da Camada 2A (mesmo integrante) + Parte 1

| Arquivo | Linhas | Dependência na Camada 2A | Complexidade `--esc` |
| --- | ---: | --- | --- |
| `tinytype.CEP` | 70 | `CEPFormatter` | Média |
| `validation.LengthValidator` | 70 | `BaseValidator` | Média |
| `validation.ie.AbstractIEValidator` | 103 | `BaseValidator` | Alta |

---

## 4. Divisão Equilibrada para a Dupla (Aluno A e Aluno B)

A divisão foi desenhada para:
1. **Equilibrar complexidade real de prova `--esc` e volume de código** (~629 linhas vs ~616 linhas). O Aluno A pega 6 formatadores curtos padronizados para compensar o peso algorítmico de `NumericToWordsConverter` (288 linhas); o Aluno B pega 7 classes médias/altas sem repetição, envolvendo listas, laços, reflexão, superclasse abstrata e algoritmo módulo 11.
2. **Zero dependência cruzada e zero conflito de Git**: Aluno A e Aluno B podem trabalhar 100% em paralelo do início ao fim.

### Aluno A — Formatadores, `CEP` e Conversão por Extenso (9 arquivos, ~629 linhas)
1. `src/main/java/br/com/caelum/stella/format/CEPFormatter.java` (40 linhas)
2. `src/main/java/br/com/caelum/stella/format/RenavamFormatter.java` (39 linhas)
3. `src/main/java/br/com/caelum/stella/format/CPFFormatter.java` (37 linhas) *(+ ajuste de constante em `CPFValidator`)*
4. `src/main/java/br/com/caelum/stella/format/CNPJFormatter.java` (36 linhas) *(+ ajuste de constante em `CNPJValidator`)*
5. `src/main/java/br/com/caelum/stella/format/NITFormatter.java` (35 linhas) *(+ ajuste de constante em `NITValidator`)*
6. `src/main/java/br/com/caelum/stella/format/TituloEleitoralFormatter.java` (34 linhas) *(+ ajuste de constante em `TituloEleitoralValidator`)*
7. `src/main/java/br/com/caelum/stella/tinytype/CEP.java` (70 linhas)
8. `src/main/java/br/com/caelum/stella/inwords/FormatoDeMoeda.java` (50 linhas)
9. `src/main/java/br/com/caelum/stella/inwords/NumericToWordsConverter.java` (288 linhas)

### Aluno B — Mensagens por Bundle, Base de Validadores e Agência Bancária (7 arquivos, ~616 linhas)
1. `src/main/java/br/com/caelum/stella/ResourceBundleMessageProducer.java` (90 linhas)
2. `src/main/java/br/com/caelum/stella/validation/BaseValidator.java` (68 linhas)
3. `src/main/java/br/com/caelum/stella/validation/RejectAllValidator.java` (54 linhas)
4. `src/main/java/br/com/caelum/stella/validation/LengthValidator.java` (70 linhas)
5. `src/main/java/br/com/caelum/stella/validation/LogicOrComposedValidator.java` (121 linhas)
6. `src/main/java/br/com/caelum/stella/validation/ie/AbstractIEValidator.java` (103 linhas)
7. `src/main/java/br/com/caelum/stella/validation/AgenciaBancariaValidator.java` (110 linhas)

---

## 5. Guia de Especificações Fortes e Pontos de Atenção no `--esc`

### Frente do Aluno A

#### 1. Os 6 Formatadores Concretos (`CEPFormatter`, `RenavamFormatter`, `CPFFormatter`, `CNPJFormatter`, `NITFormatter`, `TituloEleitoralFormatter`)
- **Inicialização estática (`Pattern`)**:
  - Declarar `FORMATED`/`FORMATTED` e `UNFORMATED`/`UNFORMATTED` como `public static final /*@ non_null @*/ Pattern` e inicializá-los em bloco `static { ... }` anotado com:
    ```java
    /*@
      @ ensures FORMATED != null && UNFORMATED != null;
      @ static_initializer
      @*/
    ```
- **Invariantes de estado**:
  - Marcar `private final /*@ spec_public @*/ BaseFormatter base;`
  - `//@ public invariant this.base != null;`
  - Invariantes conectando a configuração interna ao `BaseFormatter`: `this.base.formatted == FORMATED && this.base.unformatted == UNFORMATED;`
- **Construtor e métodos**:
  - Construtor `//@ pure` com `public normal_behavior` garantindo as ligações de `this.base`.
  - Nos métodos `format` e `unformat`: usar `also` para adicionar `public exceptional_behavior` quando `value == null` (`assignable \nothing; signals_only IllegalArgumentException;`), espelhando `BaseFormatter` e fortalecendo o contrato da interface `Formatter`.
  - Nos métodos `isFormatted` e `canBeFormatted`: herdar e preservar o contrato de `Formatter` (`requires value != null;`).

#### 2. `tinytype.CEP`
- **Bug / inconsistência real no código original**:
  - `equals` e `hashCode` tratam `this.numero == null`, sugerindo que `CEP` suportaria `null`. Porém, no construtor `CEP(String numero)`, a chamada `formatador.isFormatted(numero)` passa `numero` diretamente ao `BaseFormatter`, que exigiria `numero != null` (lançando `NullPointerException` no original!).
  - **Solução recomendada**: tratar `if (numero == null) { this.numero = null; this.numeroFormatado = null; return; }` no início do construtor (ou exigir `requires numero != null;` se optar por proibir `null`, mas tratar o `if (numero == null)` preserva a intenção explícita de `equals`/`hashCode`!).
- **Invariantes e contratos fortes**:
  - `/*@ spec_public nullable @*/` em `numero` e `numeroFormatado`.
  - `//@ public invariant (this.numero == null) <==> (this.numeroFormatado == null);`
  - `-RAC@ public represents theHashCode = \java_math(31 + ((this.numero == null) ? 0 : this.numero.hashCode()));` (seguindo o padrão validado em `LengthError` na Parte 1).
  - `getNumero()`, `getNumeroFormatado()`, `toString()`: `//@ pure`, `ensures \result == this.numero;` / `ensures \result == this.numeroFormatado;`.
  - `equals(Object obj)`: `//@ pure`, especificando reflexividade, simetria de nulidade, comparação exata de tipos (`\typeof(this) == \typeof(obj)`) e equivalência com `Objects.equals(this.numero, ((CEP) obj).numero)`.

#### 3. `inwords.FormatoDeMoeda`
- **Bug / pré-condição no construtor**:
  - Na linha 20, quando `locale` não é `US` nem `LOCALE_PT_BR`, o código faz `locale.getDisplayCountry(...)`, lançando `NullPointerException` se `locale == null` antes de chegar ao `IllegalArgumentException`.
  - Especificar `requires locale != null;` (ou checar `locale == null` lançando `IllegalArgumentException`), com 2 blocos `public normal_behavior` fortes no construtor:
    - Caso `Locale.US.equals(locale)`: `ensures this.formato instanceof FormatoDeDolar;` e pós-condições das unidades (`"dólar"`, `"dólares"`, `"centavo"`, `"centavos"`, `getCasasDecimais() == 2`).
    - Caso `Messages.LOCALE_PT_BR.equals(locale)`: `ensures this.formato instanceof FormatoDeReal;` e pós-condições das unidades (`"real"`, `"reais"`, `"centavo"`, `"centavos"`, `getCasasDecimais() == 2`).
    - Caso contrário (`!Locale.US.equals(locale) && !Messages.LOCALE_PT_BR.equals(locale)`): `public exceptional_behavior` com `signals_only IllegalArgumentException;`.
- **Invariante forte**:
  - `//@ public invariant this.formato != null && this.formato.getCasasDecimais() == 2;`
  - Nos 5 getters (`spec_pure` / `pure`): usar `also` garantindo delegação exata para `formato`.

#### 4. `inwords.NumericToWordsConverter` (e inner class `ThousandBlock`)
- **Invariantes de classe**:
  - `formato != null` e `locale != null`.
- **Achados estáticos importantes para tratar/especificar**:
  1. **`NaN` e `Infinity` em `toWords(double)`**: se `number` for `Double.NaN` ou `Double.POSITIVE_INFINITY`, `number < 0` é falso, `DecimalFormat` gera `"NaN"`/`"∞"`, e `split(number)` quebra com `ArrayIndexOutOfBoundsException` em `parts[1]` ou `NumberFormatException` em `ThousandBlock`. Exigir `!Double.isNaN(number) && !Double.isInfinite(number)` (ou lançar `IllegalArgumentException` explicitamente!).
  2. **`getCasasDecimais() == 0` em `split(double)`**: a interface `FormatoDeExtenso` (Parte 1) permite `getCasasDecimais() >= 0`. Se um formato tiver `0` casas decimais, `pattern` vira `"###,000."`, `"001.".split("[.]")` descarta strings vazias finais no Java e retorna `parts.length == 1`, estourando `parts[1]` na linha 98! Exigir `this.formato.getCasasDecimais() >= 1` em `toWords(double)` (ou tratar `parts.length == 1` no código!).
  3. **Limites aritméticos em `ThousandBlock`**:
     - `//@ public invariant 0 <= this.numberValue && this.numberValue <= 999;`
     - No construtor `ThousandBlock(String number)`: strings como `"-12"` têm `length() <= 3`, passariam pelo `if (number.length() > 3)` e gerariam `numberValue < 0`! Fortalecer a pré-condição/validação para garantir dígitos `'0'..'9'` e `0 <= numberValue <= 999`.
     - Em `getNumberUnder100(int number)`: `requires 0 <= number && number <= 99; ensures \result != null;` — o `--esc` conseguirá provar que os ramos `number <= 20` e `number <= 99` são exaustivos e que `\result` nunca retorna `null`!
- **Contratos de `toWords(long)` e `toWords(double)`**:
  - `exceptional_behavior` para `number < 0`: `assignable \nothing; signals_only IllegalArgumentException;`.
  - `behavior` para `number >= 0`: `ensures \result != null; signals_only RuntimeException;` (já que números acima do limite do `ResourceBundle` convertem `MissingResourceException` em `IllegalArgumentException`).
  - Nos laços (`for (int i = 0; i < blocks.length; i++)` e `split`): adicionar `loop_invariant`, `loop_assignable` e `decreases` garantindo `\nonnullelements(blocks)` após o preenchimento.
  - Atenção ao `Locale.getDefault()` após chamadas a `DecimalFormat` / `Messages.getString`: se o solver perder a invariante estática de `Locale`, restaurar como feito em `Messages.java` na Parte 1.

---

### Frente do Aluno B

#### 1. `ResourceBundleMessageProducer`
- **Invariante e construtor**:
  - `private final /*@ spec_public @*/ ResourceBundle bundle;`
  - `//@ public invariant this.bundle != null;`
  - Construtor `//@ pure` com `requires bundle != null; ensures this.bundle == bundle;`.
- **`messageKeyFor(Locale locale, Class<? extends InvalidValue> errorClass, InvalidValue error)`**:
  - `requires locale != null && errorClass != null && error != null;`
  - `ensures \result != null;`
- **`getMessage(InvalidValue error)`**:
  - Implementa `MessageProducer` (`also`, `requires error != null; ensures \result != null && \result.getMessage() != null;`).
  - **Dica crucial de `--esc`**: `bundle.getString(key)` tem `assignable \everything` nas especificações do JDK do OpenJML, o que pode invalidar `Locale.getDefault() != null` ou `this.bundle != null` se o campo não for `final`. Como `bundle` é `final`, ele é preservado, mas pode ser necessário `//@ assume Locale.getDefault() != null;` (ou `assert`) caso o OpenJML cobre a invariante estática de `java.util.Locale` na saída do método (mesmo fenômeno documentado no commit `9f674fc4` em `Messages.java`).

#### 2. `validation.BaseValidator`
- **Invariante e construtores**:
  - `private final /*@ spec_public @*/ MessageProducer messageProducer;`
  - `//@ public invariant this.messageProducer != null;`
  - `BaseValidator()`: `ensures this.messageProducer instanceof SimpleMessageProducer;`
  - `BaseValidator(MessageProducer messageProducer)`: `requires messageProducer != null; ensures this.messageProducer == messageProducer;`
- **`generateValidationMessages(List<InvalidValue> invalidValues)`**:
  - Pré-condição forte: `requires invalidValues != null;` e elementos não-nulos na lista (`(\forall int k; 0 <= k && k < invalidValues.size(); invalidValues.get(k) != null)`).
  - **Refatoração recomendada para `--esc`**: substituir o `for (InvalidValue invalidValue : invalidValues)` (que usa `Iterator` difícil de provar tamanho no OpenJML) por `for (int i = 0; i < invalidValues.size(); i++)` com:
    - `loop_invariant 0 <= i && i <= invalidValues.size();`
    - `loop_invariant messages != null && messages.size() == i;`
    - `decreases invalidValues.size() - i;`
  - Isso permite provar uma **pós-condição fortíssima**:
    - `ensures \result != null;`
    - `ensures \result.size() == invalidValues.size();`
    - `ensures invalidValues.isEmpty() <==> \result.isEmpty();`
- **`assertValid(List<InvalidValue> invalidValues)`**:
  - Com a pós-condição acima provada em `generateValidationMessages`, conseguimos especificar exatamente os dois comportamentos:
    - Quando `invalidValues.isEmpty()`: `normal_behavior` (não lança `InvalidStateException`!).
    - Quando `!invalidValues.isEmpty()`: `exceptional_behavior` com `signals_only InvalidStateException;` e `signals (InvalidStateException e) e.getInvalidMessages() != null && e.getInvalidMessages().size() == invalidValues.size();`!

#### 3. `validation.RejectAllValidator<T>`
- **Invariantes e construtor**:
  - `messageProducer != null` e `invalidValues != null` (com elementos não-nulos).
  - No construtor `RejectAllValidator(MessageProducer messageProducer, InvalidValue... invalidValues)`: `requires messageProducer != null && \nonnullelements(invalidValues); ensures this.invalidValues.size() == invalidValues.length;`.
- **Métodos de `Validator<T>`**:
  - Trocar os `for-each` internos por `for` indexado (ou delegar `assertValid` para `invalidMessagesFor` / `generateValidationMessages` evitando duplicação!).
  - `isEligible(T object)`: `also`, `//@ pure`, `ensures \result == true;`.
  - `invalidMessagesFor(T object)`: `ensures \result != null && \result.size() == this.invalidValues.size();`.
  - `assertValid(T value)`: `normal_behavior` se `this.invalidValues.isEmpty()`, e `exceptional_behavior` (`signals_only InvalidStateException;`) se `!this.invalidValues.isEmpty()`.
  - `generateRandomValid()`: `also public exceptional_behavior requires true; assignable \nothing; signals_only UnsupportedOperationException;`.

#### 4. `validation.LengthValidator`
- **Conexão direta com a Parte 1 (`LengthError`)**:
  - Em `LengthError` (Parte 1), o construtor exige `requires validLength >= 0;`. No código original de `LengthValidator`, `validLength` não era validado! Portanto:
    - Adicionar `//@ public invariant this.validLength >= 0;` e `//@ public invariant this.base != null;`.
    - Nos dois construtores: `requires validLength >= 0;` (e `requires messageProducer != null;` no segundo), `ensures this.validLength == validLength;`.
- **Contratos fortes de validação**:
  - `isEligible(Object object)`: `//@ pure`, `ensures \result == true;`.
  - `generateRandomValid()`: `exceptional_behavior` com `signals_only UnsupportedOperationException;`.
  - Em `getInvalidValuesFor(Object object)`: `requires object != null;` -> provar que `object.toString().length() == this.validLength ==> \result.isEmpty()` e `object.toString().length() != this.validLength ==> \result.size() == 1`!
  - Propagar isso para `invalidMessagesFor` e `assertValid` via o contrato forte de `BaseValidator`!

#### 5. `validation.LogicOrComposedValidator<T>`
- **Bug real encontrado no construtor**:
  - Nas linhas 34–53, o `for` instancia validadores via reflexão dentro de 6 blocos `catch` que apenas chamam `e.printStackTrace()`. Se ocorrer qualquer falha de reflexão, `validators[i]` permanece **`null`**, causando `NullPointerException` mais tarde em `isEligible`, `assertValid`, `invalidMessagesFor` e `generateRandomValid`!
  - **Correção recomendada**: relançar `new IllegalArgumentException("...", e)` nos blocos `catch` do construtor (e usar índice explícito do `for`), permitindo estabelecer a invariante fundamental:
    - `//@ public invariant this.validators != null && this.validators.length > 0;`
    - `//@ public invariant \nonnullelements(this.validators);`
    - `//@ public invariant this.messageProducer != null && this.invalidFormat != null;`
- **Contratos nos métodos**:
  - `setInvalidFormat(InvalidValue invalidFormat)`: `requires invalidFormat != null; assignable this.invalidFormat; ensures this.invalidFormat == invalidFormat;`.
  - `isEligible`, `invalidMessagesFor`, `assertValid`: usar laços indexados `for (int i = 0; i < this.validators.length; i++)` com `loop_invariant 0 <= i && i <= this.validators.length;` para que o `--esc` comprove ausência de `ArrayIndexOutOfBoundsException` e `NullPointerException` em todas as chamadas `this.validators[i]`.
  - `generateRandomValid()`: graças a `this.validators.length > 0 && \nonnullelements(this.validators)`, o `--esc` prova imediatamente que `validators[0].generateRandomValid()` é seguro e retorna `!= null`!

#### 6. `validation.ie.AbstractIEValidator`
- **Importância estratégica**: todas as 26+ classes `IE*Validator` da Parte 3 herdarão desta classe!
- **Invariantes e métodos abstratos**:
  - `protected final /*@ spec_public @*/ boolean isFormatted;`
  - `private final /*@ spec_public @*/ BaseValidator baseValidator;`
  - `//@ public invariant this.baseValidator != null;`
  - Anotar os métodos `abstract` para destravar as provas internas e guiar as subclasses na Parte 3:
    - `getUnformattedPattern()` e `getFormattedPattern()`: `/*@ protected normal_behavior ensures \result != null; @*/ //@ spec_pure`
    - `hasValidCheckDigits(String value)`: `/*@ protected behavior requires value != null; signals_only RuntimeException; @*/`
- **Métodos concretos**:
  - `checkForCorrectFormat(String ie, List<InvalidValue> errors)`: `requires ie != null && errors != null; ensures \result != null;`.
  - `getInvalidValues(/*@ nullable @*/ String IE)`: notar que o código aceita `IE == null` retornando lista vazia (`IE == null ==> \result.isEmpty()`).
  - `format(String value, String pattern, String validCharacters)` e `format(String value, String pattern)`: `requires value != null && pattern != null && validCharacters != null; ensures \result != null; signals_only RuntimeException;`.

#### 7. `validation.AgenciaBancariaValidator`
- **Refatoração importante para viabilizar prova aritmética no `--esc`**:
  - Em `computarDigitoVerificador(String agenciaSemDV)` (linha 98), o código original faz `agenciaSemDV.split("")` + `Integer.valueOf(algarisms[index])`. Além de `"".split("")` lançar `NumberFormatException` e `split("")` ser opaco para o solver SMT (impedindo provar propriedades sobre `rest`), o cálculo real é simplesmente o produto posicional dos caracteres `'0'..'9'` da direita para a esquerda com pesos `9, 8, ...`!
  - Substituir `split("")` + `Integer.valueOf` por acesso direto `agenciaSemDV.charAt(index) - '0'` permite especificar e provar estaticamente com `--esc`:
    - `requires agenciaSemDV != null && agenciaSemDV.length() > 0 && agenciaSemDV.length() <= 9;`
    - `requires (\forall int k; 0 <= k && k < agenciaSemDV.length(); '0' <= agenciaSemDV.charAt(k) && agenciaSemDV.charAt(k) <= '9');`
    - No laço: `loop_invariant -1 <= index && index < agenciaSemDV.length() && sum >= 0;` (garantindo que `sum >= 0`, logo `0 <= rest && rest < 11`!).
    - Pós-condição forte: `ensures \result != null && \result.length() == 1;` e `ensures \result.equals("X") || ('0' <= \result.charAt(0) && \result.charAt(0) <= '9');`!
  - Com isso + o contrato já provado de `DigitoGenerator.generate(4)` na Parte 1 (que garante 4 caracteres entre `'1'` e `'9'`), o `--esc` conseguirá provar `generateRandomValid()` de ponta a ponta (substituindo `String.format("%s-%s", ...)` por `agenciaSemDigitos + "-" + ...`, o que ainda dá `ensures \result.length() == 6;`!).
- **Inicialização estática (`COM_DV` e `SEM_DV`)**:
  - Usar bloco `static { ... }` com `/*@ static_initializer @*/` garantindo `COM_DV != null && SEM_DV != null;`.

---

## 6. Ordem de Execução e Verificação com `--esc`

Como não há dependências entre **Aluno A** e **Aluno B**, cada integrante segue sua própria sequência interna:

### Sequência do Aluno A
1. Quebrar o ciclo das constantes `Pattern` e anotar os 6 formatadores (`CEPFormatter` -> `RenavamFormatter` -> `CPFFormatter` -> `CNPJFormatter` -> `NITFormatter` -> `TituloEleitoralFormatter`).
2. Anotar `tinytype.CEP` (usando o contrato recém-provado de `CEPFormatter`).
3. Anotar `inwords.FormatoDeMoeda`.
4. Anotar `inwords.NumericToWordsConverter` (começando pela inner class `ThousandBlock` e métodos auxiliares privados até `toWords(long)` e `toWords(double)`).

### Sequência do Aluno B
1. Anotar `ResourceBundleMessageProducer` (fechando o pacote raiz).
2. Anotar `validation.BaseValidator` (peça base da frente B).
3. Anotar `validation.RejectAllValidator` e `validation.LengthValidator`.
4. Anotar `validation.LogicOrComposedValidator` e `validation.ie.AbstractIEValidator`.
5. Anotar `validation.AgenciaBancariaValidator`.

### Comando padrão de verificação estática (`--esc`)
Ao concluir cada arquivo, rodar tanto a verificação individual quanto os testes unitários do Maven (para garantir que eventuais refatorações mantiveram 100% do comportamento esperado):

```bash
# Verificação formal estática (ESC) de um arquivo
/home/pedro/OJ/openjml --esc -cp src/main/java:src/main/resources src/main/java/br/com/caelum/stella/CAMINHO/Classe.java

# Regressão funcional rápida com JUnit
mvn test
```

> **Meta de aceite de cada classe**: saída limpa (`exit code 0`, zero *verify* warnings/errors) no `--esc` e 100% dos testes unitários do `stella-core` passando.

---

## 7. Prévia da Parte 3 (O que ficará destravado)

Com a conclusão da Parte 2:
- Todos os validadores principais de documentos nacionais (`CPFValidator`, `CNPJValidator`, `NITValidator`, `RenavamValidator`, `AcceptAnyValidator`) e os `tinytype`s restantes (`CPF`, `CNPJ`) estarão com 100% das suas dependências anotadas.
- Todos os **28 validadores estaduais de Inscrição Estadual (`validation.ie.IE*Validator`)** estarão destravados por `AbstractIEValidator` e `LogicOrComposedValidator`, abrindo caminho para fechar `Estado`, `Regiao` e `TituloEleitoralValidator` na última etapa.
