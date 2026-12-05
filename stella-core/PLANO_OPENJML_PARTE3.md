# Plano de Anotação com OpenJML — Parte 3 (Fechamento Completo do `stella-core`)

Este documento dá sequência ao [PLANO_OPENJML_PARTE2.md](file:///home/pedro/Faculdade/Logica/Projetos/projeto-logica/stella-core/PLANO_OPENJML_PARTE2.md) e constitui o **último plano** de especificação formal do módulo **stella-core** com **OpenJML 21 (`--esc`)**, cobrindo 100% das classes restantes na disciplina de *Lógica Aplicada à Engenharia de Software*.

---

## 1. Panorama Pós-Fase 2 e Escopo Final (100% do Pacote Core)

Com o fechamento das Partes 1 e 2 (mais os ajustes finos na `master` em `ValidationMessage`, `SimpleValidationMessage`, `RejectAllValidator` e `DigitoPara.addDigito`), o `stella-core` encontra-se com **42 dos 83 arquivos `.java` anotados e provados no `--esc`**:

- **100% concluídos**:
  - Pacote raiz `br.com.caelum.stella` (6/6 arquivos)
  - Pacote `br.com.caelum.stella.format` (8/8 arquivos)
  - Pacote `br.com.caelum.stella.inwords` (7/7 arquivos)
  - Pacote `br.com.caelum.stella.validation.error` (8/8 arquivos)
  - Infraestrutura de `validation` e `tinytype` (13 arquivos: `Validator`, `InvalidValue`, `InvalidStateException`, `BaseValidator`, `RejectAllValidator`, `LengthValidator`, `LogicOrComposedValidator`, `AgenciaBancariaValidator`, `AbstractIEValidator`, `CEP`)

Restam exatamente **41 arquivos (`4.283` linhas)** para atingir **83/83 arquivos anotados (100% do `stella-core`)**:
1. **Validadores de documentos nacionais (5 arquivos)**: `CPFValidator`, `CNPJValidator`, `NITValidator`, `RenavamValidator` e `AcceptAnyValidator`.
2. **TinyTypes restantes (2 arquivos)**: `tinytype.CPF` e `tinytype.CNPJ`.
3. **Todos os validadores estaduais de Inscrição Estadual (31 arquivos em `validation.ie`)**: 29 subclasses diretas de `AbstractIEValidator` + 2 validadores compostos (`IEPernambucoValidator` e `IESaoPauloValidator`).
4. **Geografia e Título Eleitoral (3 arquivos)**: `type.Estado`, `type.Regiao` e `validation.TituloEleitoralValidator`.

---

## 2. Ajustes Arquiteturais Importantes para o OpenJML 21 (`--esc`)

Durante o mapeamento estático das 41 classes restantes com o OpenJML 21, dois pontos estruturais foram identificados (e um terceiro em `DigitoPara.addDigito` já foi corrigido diretamente na `master` no commit `34d4a2e5`):

### 2.1. Limitação do OpenJML 21 em `enum` com métodos `abstract` (`AcceptAnyValidator.Documento` e `type.Estado`)
Ao executar o OpenJML 21 sobre `enum`s que declaram métodos `abstract` sobrescritos por constantes anônimas (`CPF { ... }` ou `AC(12, "24") { ... }`), o verificador falha imediatamente na checagem de tipos com:
```text
error: The type <Enum> in the specification matches a Java type with different modifiers: abstract
```
Isso ocorre porque o `javac` adiciona internamente a flag `ACC_ABSTRACT` ao `enum` quando há métodos abstratos nas constantes.

**Modificação permitida (preservando 100% da API pública e comportamento original)**:
- Em `AcceptAnyValidator.Documento` e em `type.Estado`, remover os corpos anônimos das constantes e transformar `getValidator(...)` / `getIEValidator(...)` em métodos concretos usando `switch (this)` (com `default: throw new IllegalStateException(...);`).
- A assinatura pública, as constantes do `enum`, `values()` e `valueOf(...)` permanecem 100% idênticos para todos os clientes e testes.

### 2.2. Sombreamento redundante de campos em `IERioGrandeDoSulValidator` e `IESaoPauloProdutorRuralValidator`
Diferente das outras 27 subclasses de `AbstractIEValidator`, essas duas classes redeclaram `private final boolean isFormatted;` e `private final BaseValidator baseValidator;`, sombreando os campos da superclasse `AbstractIEValidator` sem chamar `super(isFormatted)` / `super(messageProducer, isFormatted)`.
- **Em `IERioGrandeDoSulValidator`**: os métodos `getInvalidValues`, `checkForCorrectFormat`, `isEligible`, `assertValid` e `invalidMessagesFor` são cópias idênticas de `AbstractIEValidator`. Basta remover os campos/métodos duplicados e delegar aos construtores `super(...)`, reduzindo atrito de prova.
- **Em `IESaoPauloProdutorRuralValidator`**: remover os campos/métodos duplicados e chamar `super(messageProducer, isFormatted)`, **mantendo apenas `checkForCorrectFormat` sobrescrito** (pois no modo não-formatado ele remove o prefixo `'P'` com `ie.replaceAll("\\D", "")` antes do cálculo do dígito).

---

## 3. Mapa Completo de Dependências da Parte 3 (41 Arquivos)

Seguindo a ordem *bottom-up* exigida pelo `--esc`:

### Camada 3A — Zero dependências pendentes (dependem apenas das Partes 1 e 2) — 33 arquivos

| Arquivo(s) | Linhas | Depende de (Partes 1 e 2) | Complexidade `--esc` |
| --- | ---: | --- | --- |
| `validation.CPFValidator` | 214 | `Validator`, `CPFFormatter`, `DigitoPara`, `DigitoGenerator`, `CPFError` | Alta |
| `validation.CNPJValidator` | 184 | `Validator`, `CNPJFormatter`, `DigitoPara`, `DigitoGenerator`, `CNPJError` | Alta |
| `validation.NITValidator` | 140 | `Validator`, `NITFormatter`, `DigitoPara`, `DigitoGenerator`, `NITError` | Média-Alta |
| `validation.RenavamValidator` | 161 | `Validator`, `RenavamFormatter`, `DigitoPara`, `DigitoGenerator`, `RenavamError` | Média-Alta |
| 19 `validation.ie.IE*Validator` *(padrão)* | 1.519 | `AbstractIEValidator`, `DigitoPara`, `DigitoGenerator` | Baixa-Média |
| 4 `validation.ie.IE*Validator` *(sub-validadores PE/SP: `IEPernambucoAntiga`, `IEPernambucoNova`, `IESaoPauloComercioIndustria`, `IESaoPauloProdutorRural`)* | 346 | `AbstractIEValidator`, `DigitoPara`, `DigitoGenerator` | Média-Alta |
| 6 `validation.ie.IE*Validator` *(regras especiais: `IEAmapa`, `IEBahia`, `IEDistritoFederal`, `IEGoias`, `IERioGrandeDoSul`, `IETocantins`)* | 656 | `AbstractIEValidator`, `DigitoPara`, `DigitoGenerator` | Média-Alta |

*(Os 19 validadores IE padrão da Camada 3A são: `IEAcre`, `IEAlagoas`, `IEAmazonas`, `IECeara`, `IEEspiritoSanto`, `IEMaranhao`, `IEMatoGrossoDoSul`, `IEMatoGrosso`, `IEMinasGerais`, `IEPara`, `IEParaiba`, `IEParana`, `IEPiaui`, `IERioDeJaneiro`, `IERioGrandeDoNorte`, `IERondonia`, `IERoraima`, `IESantaCatarina` e `IESergipe`.)*

### Camada 3B — Dependem apenas da Camada 3A (mesmo integrante) — 5 arquivos

| Arquivo | Linhas | Dependências na Camada 3A | Complexidade `--esc` |
| --- | ---: | --- | --- |
| `tinytype.CPF` | 128 | `CPFValidator` *(+ `CPFFormatter`)* | Média-Alta |
| `tinytype.CNPJ` | 129 | `CNPJValidator` *(+ `CNPJFormatter`)* | Média-Alta |
| `validation.AcceptAnyValidator` | 85 | `CPFValidator`, `CNPJValidator` | Alta |
| `validation.ie.IEPernambucoValidator` | 73 | `IEPernambucoAntigaValidator`, `IEPernambucoNovaValidator` *(+ `LogicOrComposedValidator`)* | Média |
| `validation.ie.IESaoPauloValidator` | 73 | `IESaoPauloComercioIndustriaValidator`, `IESaoPauloProdutorRuralValidator` *(+ `LogicOrComposedValidator`)* | Média |

### Camada 3C — Camada Final de Estados/Regiões e Título Eleitoral — 3 arquivos

| Arquivo | Linhas | Dependências nas Camadas 3A/3B/3C | Complexidade `--esc` |
| --- | ---: | --- | --- |
| `type.Estado` | 272 | `type.Regiao` (mútua) + instancia os 27 `IE*Validator` estaduais | Muito Alta |
| `type.Regiao` | 44 | `type.Estado` (mútua) | Média |
| `validation.TituloEleitoralValidator` | 243 | `type.Estado` *(+ `TituloEleitoralFormatter`, `DigitoPara`, `DigitoGenerator`)* | Muito Alta |

> **Nota sobre paralelismo em `type.Estado`**: como `Estado.getIEValidator(MessageProducer, boolean)` exige `requires messageProducer != null; assignable \everything; ensures \result != null; signals_only RuntimeException;`, esse contrato é compatível tanto com construtores `IE*Validator` ainda não anotados no classpath quanto com os construtores anotados após o merge. Assim, **Aluno A e Aluno B podem trabalhar 100% em paralelo em branches separadas**, rodando uma validação conjunta final dos 83 arquivos após o merge.

---

## 4. Divisão Equilibrada para a Dupla (Aluno A e Aluno B)

A divisão equilibra rigorosamente **quantidade de arquivos (20 vs 21)**, **volume de linhas (2.171 vs 2.112 linhas — 50,7% vs 49,3%)** e **complexidade real de prova no `--esc`** (cada aluno recebe 1 refatoração de `enum` abstrato, 1 validador composto `LogicOrComposedValidator` completo, 3 validadores estaduais com regras especiais e um bloco pesado de domínio sem dependências cruzadas):

### Aluno A — Documentos Nacionais, TinyTypes e IEs Norte/Nordeste I (20 arquivos, 2.171 linhas)

**Bloco Nacional + TinyTypes + Composição de Documentos (7 arquivos, 1.041 linhas):**
1. `src/main/java/br/com/caelum/stella/validation/CPFValidator.java` (214 linhas)
2. `src/main/java/br/com/caelum/stella/validation/CNPJValidator.java` (184 linhas)
3. `src/main/java/br/com/caelum/stella/validation/NITValidator.java` (140 linhas)
4. `src/main/java/br/com/caelum/stella/validation/RenavamValidator.java` (161 linhas)
5. `src/main/java/br/com/caelum/stella/tinytype/CPF.java` (128 linhas)
6. `src/main/java/br/com/caelum/stella/tinytype/CNPJ.java` (129 linhas)
7. `src/main/java/br/com/caelum/stella/validation/AcceptAnyValidator.java` (85 linhas)

**Bloco IE Composto de Pernambuco (3 arquivos, 222 linhas):**
8. `src/main/java/br/com/caelum/stella/validation/ie/IEPernambucoAntigaValidator.java` (71 linhas)
9. `src/main/java/br/com/caelum/stella/validation/ie/IEPernambucoNovaValidator.java` (78 linhas)
10. `src/main/java/br/com/caelum/stella/validation/ie/IEPernambucoValidator.java` (73 linhas)

**Bloco IE Regras Especiais I (3 arquivos, 314 linhas):**
11. `src/main/java/br/com/caelum/stella/validation/ie/IEAmapaValidator.java` (101 linhas)
12. `src/main/java/br/com/caelum/stella/validation/ie/IEBahiaValidator.java` (117 linhas)
13. `src/main/java/br/com/caelum/stella/validation/ie/IETocantinsValidator.java` (96 linhas)

**Bloco IE Padrão I (7 arquivos, 594 linhas):**
14. `src/main/java/br/com/caelum/stella/validation/ie/IEAcreValidator.java` (90 linhas)
15. `src/main/java/br/com/caelum/stella/validation/ie/IEAlagoasValidator.java` (84 linhas)
16. `src/main/java/br/com/caelum/stella/validation/ie/IEAmazonasValidator.java` (74 linhas)
17. `src/main/java/br/com/caelum/stella/validation/ie/IECearaValidator.java` (88 linhas)
18. `src/main/java/br/com/caelum/stella/validation/ie/IEMaranhaoValidator.java` (91 linhas)
19. `src/main/java/br/com/caelum/stella/validation/ie/IEParaValidator.java` (83 linhas)
20. `src/main/java/br/com/caelum/stella/validation/ie/IEParaibaValidator.java` (84 linhas)

---

### Aluno B — IEs Centro-Sul/Nordeste II, Geografia (`Estado`/`Regiao`) e Título Eleitoral (21 arquivos, 2.112 linhas)

**Bloco IE Composto de São Paulo (3 arquivos, 270 linhas):**
1. `src/main/java/br/com/caelum/stella/validation/ie/IESaoPauloComercioIndustriaValidator.java` (84 linhas)
2. `src/main/java/br/com/caelum/stella/validation/ie/IESaoPauloProdutorRuralValidator.java` (113 linhas)
3. `src/main/java/br/com/caelum/stella/validation/ie/IESaoPauloValidator.java` (73 linhas)

**Bloco IE Regras Especiais II (3 arquivos, 342 linhas):**
4. `src/main/java/br/com/caelum/stella/validation/ie/IEDistritoFederalValidator.java` (99 linhas)
5. `src/main/java/br/com/caelum/stella/validation/ie/IEGoiasValidator.java` (107 linhas)
6. `src/main/java/br/com/caelum/stella/validation/ie/IERioGrandeDoSulValidator.java` (136 linhas)

**Bloco IE Padrão II (12 arquivos, 941 linhas):**
7. `src/main/java/br/com/caelum/stella/validation/ie/IEEspiritoSantoValidator.java` (82 linhas)
8. `src/main/java/br/com/caelum/stella/validation/ie/IEMatoGrossoDoSulValidator.java` (84 linhas)
9. `src/main/java/br/com/caelum/stella/validation/ie/IEMatoGrossoValidator.java` (79 linhas)
10. `src/main/java/br/com/caelum/stella/validation/ie/IEMinasGeraisValidator.java` (84 linhas)
11. `src/main/java/br/com/caelum/stella/validation/ie/IEParanaValidator.java` (78 linhas)
12. `src/main/java/br/com/caelum/stella/validation/ie/IEPiauiValidator.java` (83 linhas)
13. `src/main/java/br/com/caelum/stella/validation/ie/IERioDeJaneiroValidator.java` (74 linhas)
14. `src/main/java/br/com/caelum/stella/validation/ie/IERioGrandeDoNorteValidator.java` (85 linhas)
15. `src/main/java/br/com/caelum/stella/validation/ie/IERondoniaValidator.java` (71 linhas)
16. `src/main/java/br/com/caelum/stella/validation/ie/IERoraimaValidator.java` (73 linhas)
17. `src/main/java/br/com/caelum/stella/validation/ie/IESantaCatarinaValidator.java` (74 linhas)
18. `src/main/java/br/com/caelum/stella/validation/ie/IESergipeValidator.java` (74 linhas)

**Bloco Geográfico e Título Eleitoral — Camada 3C (3 arquivos, 559 linhas):**
19. `src/main/java/br/com/caelum/stella/type/Regiao.java` (44 linhas)
20. `src/main/java/br/com/caelum/stella/type/Estado.java` (272 linhas)
21. `src/main/java/br/com/caelum/stella/validation/TituloEleitoralValidator.java` (243 linhas)

---

## 5. Guia de Especificações Fortes e Pontos de Atenção no `--esc`

### 5.1. Padrão Geral para os 29 Validadores de IE (`extends AbstractIEValidator`)
Aplicável tanto ao **Aluno A** quanto ao **Aluno B**:
- **Inicialização estática (`Pattern`)**:
  - Declarar `FORMATED` e `UNFORMATED` como `public static final /*@ non_null @*/ Pattern` e inicializá-los em bloco `static { ... }` com:
    ```java
    /*@
      @ ensures FORMATED != null;
      @ ensures UNFORMATED != null;
      @ static_initializer
      @*/
    ```
  - Isso elimina todos os avisos `Use a static_initializer clause` e permite provar imediatamente `getFormattedPattern()` e `getUnformattedPattern()` com:
    ```java
    /*@
      @ also
      @ protected normal_behavior
      @   assignable \nothing;
      @   ensures \result == FORMATED;
      @*/
    //@ spec_pure
    ```
- **Construtores**:
  - `//@ pure` com `public normal_behavior`:
    - `IEXxxValidator()`: `ensures this.isFormatted && this.baseValidator != null;`
    - `IEXxxValidator(boolean isFormatted)`: `ensures this.isFormatted == isFormatted && this.baseValidator != null;`
    - `IEXxxValidator(MessageProducer messageProducer, boolean isFormatted)`: `requires messageProducer != null; ensures this.isFormatted == isFormatted && this.baseValidator.messageProducer == messageProducer;`
- **Métodos de cálculo e `hasValidCheckDigits(String unformattedIE)`**:
  - `hasValidCheckDigits`: `/*@ also protected behavior requires unformattedIE != null; assignable \everything; signals_only RuntimeException; @*/`.
  - Métodos privados `calculaDigito` / `calculaDigitos`: `requires iESemDigito != null; assignable \everything; ensures \result != null; signals_only RuntimeException;`. (Graças ao ajuste em `DigitoPara.addDigito` na `master`, encadeamentos `String digito1 = digitoPara.calcula(); digitoPara.addDigito(digito1);` passam direto no Z3!)
- **`generateRandomValid()`**:
  - `/*@ also public behavior assignable \everything; ensures \result != null; signals_only RuntimeException; @*/` (e quando `!this.isFormatted`, pode-se fortalecer garantindo o tamanho exato da `String` gerada quando `calculaDigito` tiver pós-condição ou no ramo sem `MaskFormatter`).
- **Casos especiais de IE**:
  - **`IEPernambucoValidator` (Aluno A) e `IESaoPauloValidator` (Aluno B)**: marcar `private final /*@ spec_public @*/ LogicOrComposedValidator<String> baseValidator;` com `//@ public invariant this.baseValidator != null;`. Notar que ambos aceitam `value == null` em `assertValid` (não lança exceção) e `invalidMessagesFor` (retorna lista vazia `ensures \result.isEmpty();`), delegando `value != null` para `baseValidator`. No construtor, passar as classes explicitamente no varargs (`new LogicOrComposedValidator<String>(messageProducer, isFormatted, IEPernambucoAntigaValidator.class, IEPernambucoNovaValidator.class)`) para facilitar a prova de `\nonnullelements(validatorClasses)`!
  - **`IEGoiasValidator` e `IEDistritoFederalValidator` (Aluno B)**: em `Random.nextInt(bound)`, o JDK do OpenJML garante `0 <= \result && \result < bound`, provando segurança de acesso ao array `segundoDigitosPossiveis[segundoDigitoSorteado]` em Goiás.

---

### 5.2. Guia Específico — Frente do Aluno A

#### 1. `CPFValidator`, `CNPJValidator`, `NITValidator` e `RenavamValidator`
- **Campos `final` e invariantes**:
  - Tornar `isFormatted`, `isIgnoringRepeatedDigits` (em CPF/CNPJ) e `messageProducer` `private final /*@ spec_public @*/`! (Em `CNPJValidator`, `NITValidator` e `RenavamValidator`, esses campos não tinham `final`, o que faria o Z3 perder `this.messageProducer != null` após qualquer chamada `assignable \everything`!).
  - `//@ public invariant this.messageProducer != null;`
  - Inicializar `FORMATED`/`FORMATTED` e `UNFORMATED`/`UNFORMATTED` em bloco `static { ... }` com `/*@ static_initializer @*/` (e remover o `import CNPJFormatter` não utilizado em `RenavamValidator`).
- **Atenção às diferenças reais de `null` entre eles (cobridas pelos testes!)**:
  - **`CPFValidator`**: `getInvalidValues(null)` retorna 1 erro (`CPFError.INVALID_DIGITS`), logo `cpf == null` **rejeita** em `assertValid` e retorna `!isEmpty()` em `invalidMessagesFor`! Já `isEligible(null)` retorna `false` (`normal_behavior`).
  - **`CNPJValidator`**: `getInvalidValues(null)` retorna lista vazia (`cnpj == null` é aceito em `assertValid` e retorna `isEmpty()` em `invalidMessagesFor`), e `isEligible(null)` retorna `false`.
  - **`NITValidator` e `RenavamValidator`**: `getInvalidValues(null)` retorna lista vazia (`null` aceito em `assertValid`/`invalidMessagesFor`), porém `isEligible` **não** possui guarda de `null` — manter `requires value != null;` herdado de `Validator<String>`.
- **Laço `hasAllRepeatedDigits(String)` (em `CPFValidator` e `CNPJValidator`)**:
  - `/*@ private normal_behavior requires doc != null; assignable \nothing; ensures (doc.length() <= 1) ==> \result; ensures \result <==> (\forall int k; 1 <= k && k < doc.length(); doc.charAt(k) == doc.charAt(0)); @*/` (`//@ pure`) com `loop_invariant 1 <= i && i <= doc.length();` (tomando cuidado com `doc.isEmpty()`, onde `i = 1` nem entra no laço).

#### 2. `tinytype.CPF` e `tinytype.CNPJ`
- Seguir exatamente o padrão já validado em [CEP.java](file:///home/pedro/Faculdade/Logica/Projetos/projeto-logica/stella-core/src/main/java/br/com/caelum/stella/tinytype/CEP.java):
  - Em `CNPJ.java`, tornar `private final /*@ spec_public @*/ String numeroFormatado;` (`final` estava faltando na linha 21!).
  - `requires numero != null;` no construtor (pois `CPFFormatter`/`CNPJFormatter.isFormatted(numero)` exige `numero != null`), estabelecendo `//@ public invariant this.numero != null && this.numeroFormatado != null;`.
  - Representar `modelString` e `//-RAC@ public represents theHashCode = \java_math(31 + this.numero.theHashCode);`, provando `equals`, `hashCode`, `toString`, `getNumero` e `getNumeroFormatado` com `normal_behavior` forte.
  - Em `CPF.isValido()` e `CNPJ.isValid()`: especificar `public behavior assignable \everything; signals_only RuntimeException;`.

#### 3. `validation.AcceptAnyValidator`
- **Refatoração do `enum Documento`**: substituir os corpos anônimos `CPF { ... }` e `CNPJ { ... }` por `switch (this)` concreto em `getValidator(MessageProducer messageProducer, boolean isFormatted)` com `requires messageProducer != null; ensures \result != null;`.
- Tornar `private final /*@ spec_public @*/ List<Validator<String>> validators;` com `//@ public invariant this.validators != null;`.
- Nos construtores: exigir `requires documentos != null && \nonnullelements(documentos);` (e `requires messageProducer != null;`), trocando o `for-each` por `for (int i = 0; i < documentos.length; i++)`.
- Em `invalidMessagesFor` e `isEligible`: trocar os `for-each` sobre `validators` por `for` indexado (`int i = 0; i < size && i < this.validators.size(); i++`), tratando elemento nulo defensivamente como em `BaseValidator` por conta do `assignable \everything`.
- Em `generateRandomValid()`: substituir `validators.iterator().next().generateRandomValid()` por verificação `if (this.validators.isEmpty()) throw new java.util.NoSuchElementException();` seguida de `this.validators.get(0).generateRandomValid()`, preservando a mesma exceção quando vazio e destravando a prova sem `Iterator`.

---

### 5.3. Guia Específico — Frente do Aluno B

#### 1. `type.Estado` e `type.Regiao` (verificar juntos no `--esc`)
- **Em `Estado.java`**:
  - Converter o método `public abstract Validator<String> getIEValidator(...)` e os 27 blocos anônimos nas constantes em um único `switch (this)` concreto (eliminando o erro de modificador `abstract` do OpenJML 21 em `enum`), especificando:
    ```java
    /*@
      @ public behavior
      @   requires messageProducer != null;
      @   assignable \everything;
      @   ensures \result != null;
      @   signals_only RuntimeException;
      @*/
    ```
  - Especificar invariante `//@ public invariant this.codigoEleitoral != null;` (ou checar nulidade / garantir via construtor privado `requires codigoEleitoral != null; ensures this.codigoIBGE == codigoIBGE && this.codigoEleitoral == codigoEleitoral;`).
  - `getCodigoIBGE()` e `getCodigoEleitoral()`: `//@ spec_pure` com `ensures \result == this.codigoIBGE;` / `ensures \result == this.codigoEleitoral;`.
  - Em `regiao()` e `deCodigoEleitoral(/*@ nullable @*/ String codigo)`: substituir os `for-each` sobre `Regiao.values()` e `Estado.values()` por `for` indexado (`for (int i = 0; i < estados.length; i++)`) com `loop_invariant 0 <= i && i <= estados.length;`.
- **Em `Regiao.java`**:
  - `private final /*@ spec_public @*/ Set<Estado> estados;` com `//@ public invariant this.estados != null;`.
  - No construtor privado `Regiao(Estado... estados)`: `requires estados != null && estados.length > 0 && \nonnullelements(estados);`.
  - `estados()`: `//@ spec_pure`, `ensures \result == this.estados && \result != null;`.
  - `compostaPor(/*@ nullable @*/ Estado estado)`: `public behavior ensures estado == null ==> !\result; signals_only RuntimeException;` (checando `if (estado == null) return false;` caso `Set.contains` exija ou lance `NPE` em `EnumSet` — nota: `EnumSet.contains(null)` em Java retorna `false`!).

#### 2. `validation.TituloEleitoralValidator`
- **Campos `final` e inicialização estática**:
  - Tornar `isFormatted` e `messageProducer` `private final /*@ spec_public @*/` com `//@ public invariant this.messageProducer != null;`.
  - Mover a inicialização de `FORMATED`, `UNFORMATED` e `estadosSubstitoresDigito` para um bloco `static { ... }` anotado com `/*@ ensures FORMATED != null && UNFORMATED != null && estadosSubstitoresDigito != null; static_initializer @*/`.
- **Pontos de atenção nos métodos internos**:
  - `hasCodigoDeEstadoInvalido(String tituloDeEleitor)`: exige `tituloDeEleitor != null && tituloDeEleitor.length() >= 4;`.
  - `calculaDigitos(String tituloSemDigito)`: exige `tituloSemDigito != null && tituloSemDigito.length() >= 2;`. Notar que `Estado.deCodigoEleitoral(codigoEstado)` só é chamado no ramo `else` de `hasCodigoDeEstadoInvalido` (códigos `01..28`); **atenção a um bug latente real no código original**: o código `28` (Exterior / `ZZ`, listado no Javadoc da linha 68 e sorteado em `generateRandomValid()` na linha 235 com `nextInt(28) + 1`!) **não existe no `enum Estado`** (que vai de `01` a `27` — `Estado.TO` é `"27"`)!
    - **Bug real descoberto**: se `generateRandomValid()` sortear `28` (1/28 de chance!) ou validar um título do Exterior (`"28"`), `hasCodigoDeEstadoInvalido` retorna `false` (aceita `28`), mas na linha 174 `Estado.deCodigoEleitoral("28")` **lança `IllegalStateException`**!
    - **Correção limpa preservando a regra oficial do TSE**: em `calculaDigitos`, em vez de `estadosSubstitoresDigito.contains(Estado.deCodigoEleitoral(codigoEstado))` (que quebra para `"28"`), verificar `codigoEstado.equals(Estado.SP.getCodigoEleitoral()) || codigoEstado.equals(Estado.MG.getCodigoEleitoral())` (ou capturar/tratar `"28"` sem explodir `IllegalStateException`)! Isso corrige o bug real do código original para o código `28` (Exterior) mantendo o vínculo com `Estado.SP` e `Estado.MG`!
  - Em `generateRandomValid()`: substituir `String.format("%02d", new Random().nextInt(28) + 1)` por:
    ```java
    final int codigo = new Random().nextInt(28) + 1;
    final String digitosEstado = (codigo < 10 ? "0" : "") + codigo;
    ```
    Isso gera exatamente `"01"` a `"28"`, evita a opacidade de `String.format(String, Object...)` no OpenJML e facilita a prova completa do método!

---

## 6. Ordem de Execução e Verificação Final

### Sequência do Aluno A (20 arquivos)
1. **Camada 3A — Validadores Nacionais**: `CPFValidator` -> `CNPJValidator` -> `NITValidator` -> `RenavamValidator`.
2. **Camada 3B — Dependentes Nacionais**: `tinytype.CPF` -> `tinytype.CNPJ` -> `AcceptAnyValidator` *(após converter `Documento` para `switch`)*.
3. **Camada 3A/3B — Bloco Pernambuco**: `IEPernambucoAntigaValidator` -> `IEPernambucoNovaValidator` -> `IEPernambucoValidator`.
4. **Camada 3A — Demais IEs (10 estados)**: `IEAmapaValidator`, `IEBahiaValidator`, `IETocantinsValidator`, `IEAcreValidator`, `IEAlagoasValidator`, `IEAmazonasValidator`, `IECearaValidator`, `IEMaranhaoValidator`, `IEParaValidator`, `IEParaibaValidator`.

### Sequência do Aluno B (21 arquivos)
1. **Camada 3A/3B — Bloco São Paulo**: `IESaoPauloComercioIndustriaValidator` -> `IESaoPauloProdutorRuralValidator` *(limpando campos sombreados)* -> `IESaoPauloValidator`.
2. **Camada 3A — IEs Especiais e Padrão (15 estados)**: `IERioGrandeDoSulValidator` *(delegando para `AbstractIEValidator`)*, `IEDistritoFederalValidator`, `IEGoiasValidator`, seguidos dos 12 estados padrão (`ES`, `MS`, `MT`, `MG`, `PR`, `PI`, `RJ`, `RN`, `RO`, `RR`, `SC`, `SE`).
3. **Camada 3C — Fechamento Geográfico e Eleitoral**: `Regiao` + `Estado` *(convertendo `getIEValidator` para `switch` e verificando os dois juntos)* -> `TituloEleitoralValidator`.

### Comandos de Verificação (`--esc` e Testes)

```bash
# Verificação estática individual (ou de par mútuo como Estado + Regiao)
/home/pedro/OJ/openjml --esc --progress -cp src/main/java:src/main/resources src/main/java/br/com/caelum/stella/CAMINHO/Classe.java

# Regressão funcional completa com JUnit (747 testes)
mvn test
```

Ao final do merge das duas frentes na `master`, executar uma bateria `--esc` por pacote sobre todos os **83 arquivos** de `src/main/java/br/com/caelum/stella`, garantindo **100% do pacote `stella-core` formalmente especificado e verificado sem falhas (`Invalid: 0, Infeasible: 0`)**.
