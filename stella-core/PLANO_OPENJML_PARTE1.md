# Plano de Anotação com OpenJML — Parte 1 (Base de Menor Dependência)

Este documento define o plano inicial para a anotação do projeto **stella-core** com **OpenJML** (disciplina de *Lógica Aplicada à Engenharia de Software*), estruturado para trabalho em dupla.

---

## 1. Por que começar pelas classes com menos dependências?

Na verificação formal modular com **OpenJML** (especialmente em **ESC** — *Extended Static Checking*), para provar o comportamento de uma classe `A` que chama métodos de uma classe `B`, o verificador depende dos contratos JML (`requires`, `ensures`, `assignable`, `pure`, `invariant`) de `B`. Se `B` não estiver anotada, o OpenJML assume especificações fracas ou restritivas demais, gerando falsos positivos e impedindo a prova de `A`.

Ao começar de baixo para cima (**bottom-up**), pelas **classes e interfaces folha** (0 ou 1 dependência interna), conseguimos:
1. Anotar e verificar cada arquivo de forma isolada, sem precisar tocar nas classes chamadoras.
2. Construir a fundação de contratos que destrava o restante do projeto (só `DigitoGenerator`, `DigitoPara` e `MessageProducer` são usados por mais de 34 classes cada).
3. Dividir o trabalho entre 2 pessoas sem conflitos de arquivos no Git.

---

## 2. Mapa de Dependências da Base do Projeto

O `stella-core` possui **83 arquivos Java** em `src/main/java`. Abaixo estão os arquivos com menor acoplamento interno (sem dependências de outras classes do próprio projeto, ou dependendo apenas da Camada 0):

### Camada 0 — Zero dependências internas (7 arquivos)

| Arquivo | Tipo | Linhas | Usado por | Imports externos (JDK) | Adequação ao OpenJML |
| --- | --- | ---: | ---: | --- | --- |
| `br.com.caelum.stella.ValidationMessage` | Interface | 14 | 22 classes | Nenhum | Excelente |
| `br.com.caelum.stella.validation.InvalidValue` | Interface | 7 | 18 classes | Nenhum | Excelente |
| `br.com.caelum.stella.inwords.FormatoDeExtenso` | Interface | 39 | 6 classes | Nenhum | Excelente |
| `br.com.caelum.stella.format.Formatter` | Interface | 60 | 8 classes | Nenhum | Excelente |
| `br.com.caelum.stella.DigitoGenerator` | Classe | 15 | 35 classes | `java.util.Random` | Muito boa (laço + pós-condição de tamanho) |
| `br.com.caelum.stella.DigitoPara` | Classe | 202 | 34 classes | `List`, `LinkedList`, `ArrayList`, `Map`, `HashMap`, `Arrays`, `Collections` | Excelente para lógica/invariantes (principal classe algorítmica da Fase 1) |
| `br.com.caelum.stella.inwords.Messages` | Classe (`final`) | 45 | 2 classes | `ResourceBundle`, `Locale`, `Map`, `HashMap`, `Collections` | Moderada (usa `ResourceBundle`; focar em contratos básicos e exceções) |

### Camada 1 — Dependem apenas da Camada 0

| Arquivo | Tipo | Linhas | Dependência interna | Imports externos (JDK) | Adequação ao OpenJML |
| --- | --- | ---: | --- | --- | --- |
| `br.com.caelum.stella.SimpleValidationMessage` | Classe | 26 | `ValidationMessage` | Nenhum | Excelente (imutável, sem JDK extra) |
| `br.com.caelum.stella.validation.error.LengthError` | Classe | 60 | `InvalidValue` | Nenhum | Excelente (`equals`, `hashCode`, `validLength`) |
| `br.com.caelum.stella.validation.InvalidStateException` | Classe | 32 | `ValidationMessage` | `List`, `Arrays` | Muito boa |
| `br.com.caelum.stella.inwords.FormatoDeReal` | Classe | 30 | `FormatoDeExtenso` | Nenhum | Excelente (herança de contratos) |
| `br.com.caelum.stella.inwords.FormatoDeDolar` | Classe | 33 | `FormatoDeExtenso` | Nenhum | Excelente (herança de contratos) |
| `br.com.caelum.stella.inwords.FormatoDeInteiro` | Classe | 33 | `FormatoDeExtenso` | Nenhum | Excelente (herança de contratos) |
| `br.com.caelum.stella.inwords.InteiroSemFormato` | Classe | 34 | `FormatoDeExtenso` | Nenhum | Excelente (herança de contratos) |
| `br.com.caelum.stella.format.LeftSideZerosFormatter` | Classe | 56 | `Formatter` | Nenhum | Muito boa (laço `while`, exceção, `formattedLength`) |
| `br.com.caelum.stella.format.BaseFormatter` | Classe | 72 | `Formatter` | `Pattern`, `Matcher` | Boa (contratos de nulidade e `signals`, atenção com regex no ESC) |
| `br.com.caelum.stella.validation.Validator` | Interface | 50 | `ValidationMessage` | `List` | Excelente (destrava 19 classes) |
| `br.com.caelum.stella.MessageProducer` | Interface | 24 | `ValidationMessage`, `InvalidValue` | Nenhum | Excelente (destrava 46 classes) |
| `br.com.caelum.stella.SimpleMessageProducer` | Classe | 42 | `MessageProducer`, `SimpleValidationMessage`, `ValidationMessage`, `InvalidValue` | Nenhum | Boa (todas as deps já estarão anotadas) |

> **Enums de erro (opcionais na Parte 1):** Os 7 enums em `br.com.caelum.stella.validation.error.*` (`CPFError`, `CNPJError`, `IEError`, `NITError`, `RenavamError`, `TituloEleitoralError`, `AgenciaBancariaError`) têm entre 8 e 15 linhas e só implementam `InvalidValue`. São triviais e podem ser incluídos como fechamento rápido.

### Armadilhas a EVITAR nesta primeira fase
- **`br.com.caelum.stella.type.Regiao`**: parece ter só 1 dependência (`Estado`), mas `Estado` possui **30 dependências** (todos os validadores de Inscrição Estadual, formando ciclo). **Não começar por `type.*`.**
- **`br.com.caelum.stella.tinytype.CEP` / `CPF` / `CNPJ`**: dependem de formatadores concretos e validadores completos que, por sua vez, dependem de várias camadas.
- **`br.com.caelum.stella.validation.ie.*` e validadores de documentos**: dependem de 5 a 10 classes internas cada. Devem ficar para a Parte 2, após a Camada 0 e 1 estarem prontas.

---

## 3. Divisão Sugerida para a Dupla (Sem Conflito de Arquivos)

A divisão abaixo equilibra volume de código e complexidade de provas JML, mantendo conjuntos de arquivos completamente disjuntos:

### Integrante A — Núcleo Algorítmico e Formatadores (~345 linhas, 5 arquivos)
Foco em invariantes de classe, invariantes de laço, aritmética e comportamento excepcional:
1. `src/main/java/br/com/caelum/stella/DigitoGenerator.java` (15 linhas)
2. `src/main/java/br/com/caelum/stella/DigitoPara.java` (202 linhas)
3. `src/main/java/br/com/caelum/stella/format/Formatter.java` (60 linhas)
4. `src/main/java/br/com/caelum/stella/format/LeftSideZerosFormatter.java` (56 linhas)
5. `src/main/java/br/com/caelum/stella/format/BaseFormatter.java` (72 linhas)

### Integrante B — Contratos de Validação, Mensagens e Extenso (~375 linhas, 12 arquivos curtos)
Foco em especificações de interfaces, subtipagem comportamental (`also`), imutabilidade, `equals`/`hashCode` e exceções:
1. `src/main/java/br/com/caelum/stella/ValidationMessage.java` (14 linhas)
2. `src/main/java/br/com/caelum/stella/SimpleValidationMessage.java` (26 linhas)
3. `src/main/java/br/com/caelum/stella/validation/InvalidValue.java` (7 linhas)
4. `src/main/java/br/com/caelum/stella/validation/error/LengthError.java` (60 linhas)
5. `src/main/java/br/com/caelum/stella/validation/InvalidStateException.java` (32 linhas)
6. `src/main/java/br/com/caelum/stella/MessageProducer.java` (24 linhas)
7. `src/main/java/br/com/caelum/stella/SimpleMessageProducer.java` (42 linhas)
8. `src/main/java/br/com/caelum/stella/validation/Validator.java` (50 linhas)
9. `src/main/java/br/com/caelum/stella/inwords/FormatoDeExtenso.java` (39 linhas)
10. `src/main/java/br/com/caelum/stella/inwords/FormatoDeReal.java` (30 linhas)
11. `src/main/java/br/com/caelum/stella/inwords/FormatoDeDolar.java` (33 linhas)
12. `src/main/java/br/com/caelum/stella/inwords/FormatoDeInteiro.java` (33 linhas)
13. `src/main/java/br/com/caelum/stella/inwords/InteiroSemFormato.java` (34 linhas)

*(Opcional para o Integrante B ao final: `inwords/Messages.java` e os 7 enums de `validation/error/`.)*

---

## 4. O que Anotar em Cada Arquivo (Guia de Especificações JML)

### Integrante A

1. **`DigitoGenerator`**
   - `generate(int quantidade)`:
     - `requires quantidade >= 0;`
     - `ensures \result != null && \result.length() == quantidade;`
     - `ensures (\forall int k; 0 <= k && k < \result.length(); '1' <= \result.charAt(k) && \result.charAt(k) <= '9');`
     - No laço `for`: `loop_invariant 0 <= i && i <= quantidade && digitos.length() == i;` e `decreases quantidade - i;`.

2. **`DigitoPara`**
   - **Invariantes de classe (`invariant`)**:
     - `numero != null;`
     - `multiplicadores != null && !multiplicadores.isEmpty();`
     - `substituicoes != null;`
     - `modulo > 0;`
   - **Construtor `DigitoPara(String trecho)`**:
     - `requires trecho != null;` (e idealmente apenas dígitos `'0'..'9'`).
     - `ensures numero.size() == trecho.length() && modulo == 11 && !complementar && !somarIndividual;`
   - **Métodos fluentes (`comMultiplicadoresDeAte`, `comMultiplicadores`, `complementarAoModulo`, `trocandoPorSeEncontrar`, `mod`, `somandoIndividualmente`, `addDigito`)**:
     - Pré-condições importantes:
       - `comMultiplicadoresDeAte(int inicio, int fim)`: `requires inicio <= fim;` (garante que `multiplicadores` não fique vazia!).
       - `comMultiplicadores(Integer... multiplicadoresEmOrdem)`: `requires multiplicadoresEmOrdem != null && multiplicadoresEmOrdem.length > 0;` (e sem elementos `null`).
       - `mod(int modulo)`: `requires modulo > 0;` (evita divisão por zero em `soma % modulo`!).
       - `trocandoPorSeEncontrar(String substituto, Integer... i)`: `requires i != null;`
       - `addDigito(String digito)`: `requires digito != null;` (string numérica válida).
     - Pós-condições: `ensures \result == this;` e atualização dos campos via `assignable`.
   - **Métodos auxiliares privados (`spec_public` ou `helper` / `pure`)**:
     - `somaDigitos(int total)`: `//@ pure` — `requires 0 <= total && total < 100; ensures \result == (total / 10) + (total % 10);`
     - `proximoMultiplicador(int multiplicadorDaVez)`: `//@ pure` — `requires 0 <= multiplicadorDaVez && multiplicadorDaVez < multiplicadores.size(); ensures 0 <= \result && \result < multiplicadores.size();`
   - **`calcula()`**:
     - `ensures \result != null;` (caso `substituicoes` não armazene valores `null`).
     - Invariante de laço sobre `multiplicadorDaVez` (`0 <= multiplicadorDaVez && multiplicadorDaVez < multiplicadores.size()`).

3. **`format.Formatter`** (interface)
   - `isFormatted(String value)` e `canBeFormatted(String value)`: marcar como `//@ pure` (ou `spec_pure`), definindo se aceitam `@Nullable` ou `requires value != null;`.
   - `format(String value)`: `normal_behavior` quando `value != null && canBeFormatted(value)` (`ensures \result != null;`) e `exceptional_behavior` com `signals_only IllegalArgumentException;` quando `value == null || !canBeFormatted(value)`.
   - `unformat(String value)`: mesma estrutura (`normal_behavior` / `exceptional_behavior` com `IllegalArgumentException`).

4. **`format.LeftSideZerosFormatter`**
   - Invariante: `formattedLength >= 0;` (e `requires formattedLength >= 0;` no construtor).
   - `format(String value)`:
     - `also` herdando `Formatter`.
     - Pós-condição forte: `ensures \result.length() == formattedLength;`
     - Invariante no `while`: `loop_invariant formated != null && formated.length() <= formattedLength;` e `decreases formattedLength - formated.length();`.
   - `unformat(String value)`: atenção que o código atual faz `Integer.valueOf(value)` (pode lançar `NumberFormatException` se `value` não for numérico ou estourar `int` — ótimo ponto para documentar no relatório da disciplina!).

5. **`format.BaseFormatter`**
   - Invariante: `formatted != null && formattedReplacement != null && unformatted != null && unformattedReplacement != null;`.
   - Construtor: `requires` de não-nulidade para os 4 parâmetros e `ensures` de atribuição.
   - `format` / `unformat`: especificar o comportamento excepcional para `value == null` (`signals (IllegalArgumentException) true;`).

---

### Integrante B

1. **`ValidationMessage` e `SimpleValidationMessage`**
   - Em `ValidationMessage`: `//@ pure` em `getMessage()` (e definir se pode ser `@Nullable` ou `ensures \result != null;`).
   - Em `SimpleValidationMessage`:
     - `//@ spec_public` em `message` (ou `model` field na interface).
     - Construtor: `ensures this.message == message;`.
     - `getMessage()` e `toString()`: `//@ pure`, `ensures \result == this.message;`.

2. **`InvalidValue` e `LengthError`**
   - Em `InvalidValue`: `//@ pure`, `ensures \result != null;` em `name()`.
   - Em `LengthError`:
     - `//@ spec_public` em `validLength`.
     - Construtor: `requires validLength >= 0;` (ou irrestrito se quiser cobrir qualquer `int`), `ensures this.validLength == validLength;`.
     - `getValidLength()`: `//@ pure`, `ensures \result == validLength;`.
     - `name()`: `also`, `ensures \result.equals("INVALID_LENGTH");`.
     - `equals(Object obj)` e `hashCode()`: `//@ pure`, especificando reflexividade (`obj == this ==> \result`), nulidade (`obj == null ==> !\result`) e igualdade por `validLength`.

3. **`InvalidStateException`**
   - Invariante: `validationMessages != null;`.
   - Construtores: `requires validationMessage != null;` / `requires validationMessages != null;`.
   - `getInvalidMessages()`: `//@ pure`, `ensures \result == validationMessages && \result != null;`.

4. **`MessageProducer` e `SimpleMessageProducer`**
   - Em `MessageProducer`: `requires invalidValue != null; ensures \result != null;`.
   - Em `SimpleMessageProducer`: `also`, `requires error != null && error.name() != null; ensures \result != null && \result.getMessage() != null;`.

5. **`Validator<T>`**
   - `isEligible(T object)`: `//@ pure`.
   - `invalidMessagesFor(T object)`: `ensures \result != null;`.
   - `assertValid(T object)`: `signals_only InvalidStateException;` (lança exceção quando há mensagens inválidas).
   - `generateRandomValid()`: `ensures \result != null;`.

6. **`FormatoDeExtenso` e suas 4 implementações (`FormatoDeReal`, `FormatoDeDolar`, `FormatoDeInteiro`, `InteiroSemFormato`)**
   - Na interface `FormatoDeExtenso`:
     - Todos os 5 métodos são `//@ pure`.
     - Os 4 getters de `String` têm `ensures \result != null;`.
     - `getCasasDecimais()` tem `ensures \result >= 0;`.
   - Nas 4 classes concretas:
     - Usar `also` e especificar os valores exatos retornados (ex.: em `FormatoDeReal`, `ensures \result == 2;` e `ensures \result.equals("real");`).

---

## 5. Ordem de Execução e Fluxo de Trabalho Recomendado

1. **Alinhar o ambiente OpenJML** (mesma versão do OpenJML e JDK nos computadores da dupla; definir se o foco será `--esc`, `--rac` ou ambos).
2. **Etapa 1 — Interfaces da Camada 0** (rápido, ~30 min):
   - Integrante A anota `Formatter`.
   - Integrante B anota `ValidationMessage`, `InvalidValue`, `FormatoDeExtenso`, `MessageProducer`, `Validator`.
   - Rodar `openjml --check` (checagem de sintaxe e tipos JML) em conjunto para garantir que os contratos base compilam limpos.
3. **Etapa 2 — Classes simples da Camada 0 e 1**:
   - Integrante A: `DigitoGenerator` -> `LeftSideZerosFormatter` -> `BaseFormatter`.
   - Integrante B: `SimpleValidationMessage` -> `LengthError` -> `InvalidStateException` -> `FormatoDe*` (4 classes) -> `SimpleMessageProducer`.
   - Validar cada arquivo isoladamente com OpenJML (`--esc` e/ou `--rac` usando os testes JUnit existentes em `src/test/java/`).
4. **Etapa 3 — Classe principal da Fase 1**:
   - Integrante A foca em `DigitoPara` (e o Integrante B pode revisar/ajudar nas provas de laço e coleções, já que é a classe mais rica da Parte 1).
5. **Revisão e Registro de Achados**:
   - Anotar quaisquer bugs reais ou pré-condições implícitas descobertos pelo OpenJML (ex.: `DigitoPara.mod(0)` causaria `ArithmeticException`; `DigitoPara.comMultiplicadoresDeAte(5, 2)` deixaria a lista vazia e causaria `IndexOutOfBoundsException`; `LeftSideZerosFormatter.unformat` pode falhar com `NumberFormatException` ou overflow de `int`). Esse tipo de achado costuma valer muito na avaliação de disciplinas de Lógica Aplicada à Engenharia de Software!

---

## 6. Dicas Práticas para Evitar Travamentos no OpenJML

- **Coleções e Regex no ESC**: `java.util.regex.Pattern/Matcher`, `String.matches`, `LinkedList` e `HashMap` podem ter especificações parciais nas bibliotecas do OpenJML para ESC. Se o solver (Z3/CVC) der *timeout* ou *unknown* nesses pontos específicos:
  - Verifique primeiro com `--rac` (Runtime Assertion Checking) rodando os testes unitários já existentes em `src/test/java`.
  - Documente quais propriedades foram provadas estaticamente (`--esc`) e quais foram verificadas em tempo de execução (`--rac`).
- **Não-nulidade padrão**: No JML/OpenJML, referências são `/*@ non_null @*/` por padrão. Sempre que um método ou parâmetro aceitar `null` explicitamente (como `BaseFormatter.format(null)` que lança `IllegalArgumentException` ou `LengthError.equals(null)`), lembre-se de anotar com `/*@ nullable @*/`.
- **Visibilidade em especificações**: Campos `private` usados em `invariant` ou `ensures` de métodos `public` precisam da anotação `/*@ spec_public @*/`.

---

## 7. Próximo Passo (Prévia da Parte 2)

Com a Parte 1 concluída, estarão destravados naturalmente:
- Os formatadores concretos: `CEPFormatter`, `RenavamFormatter`, `CPFFormatter`, `CNPJFormatter`, `NITFormatter`, `TituloEleitoralFormatter`.
- A base dos validadores: `BaseValidator`, `LengthValidator`, `RejectAllValidator`.
- O conversor por extenso: `NumericToWordsConverter` e `FormatoDeMoeda`.
