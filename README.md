# Caelum Stella Core — Especificação Formal e Verificação Estática com OpenJML

Este repositório apresenta a especificação formal em **JML (Java Modeling Language)** e a verificação estática estendida (**ESC — Extended Static Checking**) do módulo **`stella-core`** da biblioteca [Caelum Stella](https://github.com/caelum/caelum-stella), desenvolvida na disciplina de **Lógica Aplicada à Engenharia de Software**.

O Caelum Stella fornece algoritmos de validação, formatação, tipos de domínio (*TinyTypes*) e conversão numérica por extenso para documentos e valores monetários brasileiros (CPF, CNPJ, NIT/PIS, Renavam, Título Eleitoral, Agência Bancária, CEP e Inscrições Estaduais de todas as 27 Unidades Federativas).

---

## 1. Escopo e Cobertura Alcançada

Todo o código-fonte de produção do módulo `stella-core` (**83 de 83 arquivos `.java` — 100% de cobertura**) foi formalmente especificado e provado estaticamente com o **OpenJML 21 (`--esc`)** utilizando o solver SMT **Z3**, mantendo **100% da suíte original de 747 testes unitários** passando sem regressões.

| Pacote | Arquivos | Principais Componentes Especificados | Status `--esc` |
| --- | :---: | --- | :---: |
| `br.com.caelum.stella` | 7 | `DigitoPara`, `DigitoGenerator`, `ValidationMessage`, `SimpleValidationMessage`, `MessageProducer`, `SimpleMessageProducer`, `ResourceBundleMessageProducer` | 100% Verificado |
| `br.com.caelum.stella.format` | 9 | `Formatter`, `BaseFormatter`, `LeftSideZerosFormatter`, `CPFFormatter`, `CNPJFormatter`, `NITFormatter`, `CEPFormatter`, `RenavamFormatter`, `TituloEleitoralFormatter` | 100% Verificado |
| `br.com.caelum.stella.inwords` | 8 | `NumericToWordsConverter` (+ `ThousandBlock`), `FormatoDeExtenso`, `FormatoDeMoeda`, `FormatoDeReal`, `FormatoDeDolar`, `FormatoDeInteiro`, `InteiroSemFormato`, `Messages` | 100% Verificado |
| `br.com.caelum.stella.tinytype` | 3 | `CPF`, `CNPJ`, `CEP` (`equals`, `hashCode`, `theHashCode`, `modelString`) | 100% Verificado |
| `br.com.caelum.stella.type` | 2 | `Estado` (27 UFs e fábrica de validadores estaduais), `Regiao` | 100% Verificado |
| `br.com.caelum.stella.validation` | 14 | `Validator`, `BaseValidator`, `CPFValidator`, `CNPJValidator`, `NITValidator`, `RenavamValidator`, `TituloEleitoralValidator`, `AgenciaBancariaValidator`, `AcceptAnyValidator`, `LogicOrComposedValidator`, `LengthValidator`, `RejectAllValidator`, `InvalidValue`, `InvalidStateException` | 100% Verificado |
| `br.com.caelum.stella.validation.error` | 8 | `CPFError`, `CNPJError`, `NITError`, `RenavamError`, `TituloEleitoralError`, `AgenciaBancariaError`, `IEError`, `LengthError` | 100% Verificado |
| `br.com.caelum.stella.validation.ie` | 32 | `AbstractIEValidator` + todos os validadores estaduais e compostos (`IESaoPaulo*`, `IEPernambuco*`, `AC`..`TO`) | 100% Verificado |
| **Total** | **83** | **Pacote `stella-core` completo** | **83/83 (100%)** |

---

## 2. Metodologia de Especificação Formal

A anotação foi conduzida de forma modular **bottom-up** em 3 fases (das classes utilitárias e interfaces base sem dependências até os validadores compostos e tipos geográficos), permitindo que o verificador estático aproveitasse os contratos já provados nas camadas inferiores:

- **Contratos fortes orientados à intenção do domínio**: uso de `public normal_behavior` e `public exceptional_behavior` separando explicitamente condições de sucesso, rejeição de validação (`InvalidStateException`) e entradas ilegais (`IllegalArgumentException`, `UnsupportedOperationException`, `NoSuchElementException`).
- **Invariantes e encapsulamento**: definição de `public invariant` e `static invariant`, inicialização controlada de constantes `Pattern` e `ResourceBundle` via `static_initializer`, além de reforço de imutabilidade (`final`) em estados internos de validadores e *TinyTypes*.
- **Controle de efeitos colaterais e pureza**: anotações `pure` e `spec_pure` em métodos livres de efeitos observáveis, combinadas com cláusulas `assignable` e representação de campos modelo (`modelString` e `theHashCode` com aritmética modular `\java_math`).
- **Provas de laços e terminação**: especificação sistemática de `loop_invariant`, `loop_assignable` e funções variantes `decreases` em todos os laços de cálculo de dígitos, formatação e composição de validadores.
- **Ausência de vacuidade**: todas as verificações foram conferidas com `--progress`, assegurando `Invalid: 0` e `Infeasible: 0` (nenhuma prova aceita por contradição nas pré-condições).

---

## 3. Bugs Reais Encontrados e Refatorações para Verificação Estática

Durante o processo de prova formal com `--esc`, foram detectados defeitos latentes no código legado e aplicadas refatorações pontuais que preservam integralmente a API pública e a intenção original do sistema:

1. **Falha silenciosa de reflexão em `LogicOrComposedValidator`**: o construtor capturava 6 exceções de reflexão apenas com `e.printStackTrace()`, permitindo posições `null` no array `validators` e causando `NullPointerException` posterior nos métodos de validação. As falhas passaram a lançar `IllegalArgumentException` explicitamente, estabelecendo a invariante `\nonnullelements`.
2. **Defeito no código eleitoral `28` (Exterior / `ZZ`) em `TituloEleitoralValidator`**: `hasCodigoDeEstadoInvalido` e `generateRandomValid` aceitavam/sorteavam o código `28`, mas `calculaDigitos` invocava `Estado.deCodigoEleitoral("28")` (cujo `enum` cobre apenas `01` a `27`), disparando `IllegalStateException`. A checagem de substituição de dígito (`SP`/`MG`) foi corrigida sem quebrar para títulos do Exterior.
3. **Tratamento de entradas degeneradas em `NumericToWordsConverter` e `AgenciaBancariaValidator`**: proteção explícita contra `NaN`/`Infinity` na conversão por extenso e substituição de `String.split("")` (que falhava para cadeia vazia e era opaco ao solver SMT) por aritmética posicional direta sobre caracteres (`charAt(i) - '0'`), viabilizando a prova aritmética completa do módulo 11.
4. **Inconsistência de nulidade/imutabilidade em `CEP`, `CPF` e `CNPJ`** e **sombreamento redundante de atributos** em `IERioGrandeDoSulValidator` e `IESaoPauloProdutorRuralValidator` em relação a `AbstractIEValidator`.
5. **Adequações estruturais para o OpenJML 21**:
   - Desacoplamento de constantes circulares `Pattern` entre pares `*Formatter` e `*Validator`.
   - Substituição de métodos `abstract` em constantes anônimas de `enum` (`AcceptAnyValidator.Documento` e `Estado`) por despacho concreto `switch (this)`, contornando restrição do verificador de tipos do OpenJML 21 com enums marcados sinteticamente como `abstract`.
   - Substituição de `for-each` (`Iterator`) por laços indexados para viabilizar invariantes sobre tamanho e elementos de listas.

---

## 4. Como Executar a Verificação (`--esc`) e os Testes

### Pré-requisitos
- **Java**: JDK 21 (embutido/compatível com a distribuição do OpenJML 21)
- **OpenJML**: versão `21.0.29` (com prover Z3 incluso)
- **Apache Maven**: 3.8+

### 4.1. Verificação Estática Formal (`--esc`)
A partir do diretório do módulo `stella-core`:

```bash
cd stella-core

# Verificar uma classe específica com relatório de progresso e viabilidade
openjml --esc --progress -cp src/main/java:src/main/resources \
  src/main/java/br/com/caelum/stella/validation/CPFValidator.java

# Verificar um pacote completo (ex.: validadores de Inscrição Estadual)
openjml --esc --progress -cp src/main/java:src/main/resources \
  src/main/java/br/com/caelum/stella/validation/ie/*.java

# Verificar todas as 83 classes do stella-core
openjml --esc --progress --timeout=60 -cp src/main/java:src/main/resources \
  $(find src/main/java -name "*.java" | sort)
```

*(Caso o binário do OpenJML não esteja no `PATH`, substitua `openjml` pelo caminho da instalação local, ex.: `/caminho/para/openjml`.)*

### 4.2. Execução dos Testes Unitários (Regressão Funcional)

```bash
cd stella-core
mvn test
```

Resultado esperado: **`Tests run: 747, Failures: 0, Errors: 0, Skipped: 0`**.

---

## 5. Autores e Licença

**Especificação Formal JML e Verificação Estática (`--esc`):**
- Flawbert Lorran
- Pedro Lucas Maia de Paiva

**Projeto Original:** [Caelum Stella](https://github.com/caelum/caelum-stella), distribuído sob a licença **Apache License 2.0** (veja [LICENSE.txt](LICENSE.txt)).
