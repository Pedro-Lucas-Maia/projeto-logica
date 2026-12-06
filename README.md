# Caelum Stella Core — Especificação Formal e Verificação Estática com OpenJML

Este repositório apresenta a especificação formal em **JML (Java Modeling Language)** e a verificação estática estendida (**ESC — Extended Static Checking**) do módulo **`stella-core`** da biblioteca [Caelum Stella](https://github.com/caelum/caelum-stella), desenvolvida na disciplina de **Lógica Aplicada à Engenharia de Software**.

O Caelum Stella fornece algoritmos de validação, formatação, tipos de domínio (*TinyTypes*) e conversão numérica por extenso para documentos e valores monetários brasileiros (CPF, CNPJ, NIT/PIS, Renavam, Título Eleitoral, Agência Bancária, CEP e Inscrições Estaduais de todas as 27 Unidades Federativas).

---

## 1. Escopo e Cobertura Alcançada

Todo o código-fonte de produção do módulo `stella-core` (**83 de 83 arquivos `.java` — 100% de cobertura**) foi formalmente especificado e provado estaticamente com o **OpenJML 21 (`--esc`)** utilizando o solver SMT **Z3**, sem uso de cláusulas `assume`, mantendo **100% da suíte original de 747 testes unitários** passando sem regressões.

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

- **Contratos fortes orientados à intenção do domínio**: uso de `public normal_behavior` e `public exceptional_behavior` separando explicitamente condições de sucesso, rejeição de validação (`InvalidStateException`) e entradas ilegais (`IllegalArgumentException`, `IllegalStateException`, `UnsupportedOperationException`, `NoSuchElementException`).
- **Invariantes e encapsulamento**: definição de `public invariant` e `static invariant`, inicialização controlada de constantes `Pattern`, `List` e `ResourceBundle` via `static_initializer`, além de reforço de imutabilidade (`final` e coleções não modificáveis) em estados internos de validadores, regiões e *TinyTypes*.
- **Controle de efeitos colaterais e pureza**: anotações `pure` e `spec_pure` em métodos livres de efeitos observáveis, combinadas com cláusulas `assignable` e representação de campos modelo (`modelString` e `theHashCode` com aritmética modular `\java_math`).
- **Provas de laços e terminação**: especificação sistemática de `loop_invariant`, `loop_assignable` e funções variantes `decreases` em todos os laços de cálculo de dígitos, verificação de caracteres, formatação e composição de validadores.
- **Correção e ausência de vacuidade**: todas as verificações foram conferidas com `--progress` sem uso de `assume`, assegurando `Invalid: 0`, `Infeasible: 0` e `Timeout: 0`.

---

## 3. Bugs Reais Encontrados e Refatorações para Verificação Estática

Durante o processo de prova formal com `--esc`, foram detectados defeitos latentes no código legado e aplicadas refatorações pontuais que preservam integralmente a API pública e a intenção original do sistema:

1. **Falha silenciosa de reflexão em `LogicOrComposedValidator`**: o construtor capturava 6 exceções de reflexão apenas com `e.printStackTrace()`, permitindo posições `null` no array `validators` e causando `NullPointerException` posterior nos métodos de validação. As falhas passaram a lançar `IllegalArgumentException` explicitamente, estabelecendo a invariante `\nonnullelements`.
2. **Defeito no código eleitoral `28` (Exterior / `ZZ`) em `TituloEleitoralValidator`**: `hasCodigoDeEstadoInvalido` e `generateRandomValid` aceitavam e sorteavam o código `28`, mas `calculaDigitos` invocava `Estado.deCodigoEleitoral("28")` (cujo `enum` cobre apenas `01` a `27`), disparando `IllegalStateException`. A verificação de substituição de dígito (`SP`/`MG`) foi corrigida via código eleitoral, preservando o suporte a eleitores do Exterior.
3. **Tratamento de entradas degeneradas em `NumericToWordsConverter` e `AgenciaBancariaValidator`**: proteção explícita contra `NaN`/`Infinity` na conversão por extenso e substituição de `String.split("")` (que falhava para cadeia vazia e era opaco ao solver SMT) por aritmética posicional direta sobre caracteres (`charAt(i) - '0'`), viabilizando a prova aritmética completa do módulo 11.
4. **Imutabilidade, nulidade e remoção de sombreamento**: padronização de imutabilidade/nulidade em `CEP`, `CPF`, `CNPJ` e `Regiao` (`Collections.unmodifiableSet`), além da eliminação de atributos e métodos redundantes sombreados em `IERioGrandeDoSulValidator` e `IESaoPauloProdutorRuralValidator` em relação a `AbstractIEValidator`.
5. **Adequações estruturais para o OpenJML 21**:
   - Desacoplamento e inicialização explícita de constantes `Pattern` via `static_initializer`.
   - Substituição de métodos `abstract` em constantes anônimas de `enum` (`AcceptAnyValidator.Documento` e `Estado`) por despacho concreto `switch (this)`, contornando restrição de checagem de tipos do OpenJML 21 em enums sinteticamente marcados como `abstract`.
   - Substituição de `EnumSet.of` com varargs genéricos, `String.format` e laços `for-each` (`Iterator`) por construções explícitas e laços indexados verificáveis pelo Z3.

---

## 4. Estrutura do Projeto

```text
.
├── LICENSE.txt
├── README.md
├── pom.xml
└── stella-core/
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/br/com/caelum/stella/   # 83 classes especificadas em JML
        │   └── resources/
        └── test/
            └── java/br/com/caelum/stella/   # 747 testes unitários (JUnit 4)
```

---

## 5. Como Executar a Verificação (`--esc`) e os Testes

### Pré-requisitos
- **Java**: JDK 21 (embutido/compatível com a distribuição do OpenJML 21)
- **OpenJML**: versão `21.0.29` (com prover Z3 incluso)
- **Apache Maven**: 3.8+

### 5.1. Verificação Estática Formal (`--esc`)

A partir do diretório do módulo `stella-core`:

```bash
cd stella-core

# 1. Verificar uma classe específica com relatório de progresso e viabilidade
openjml --esc --progress -cp src/main/java:src/main/resources \
  src/main/java/br/com/caelum/stella/validation/TituloEleitoralValidator.java

# 2. Verificar um pacote completo (ex.: todos os 32 validadores de Inscrição Estadual)
openjml --esc --progress --timeout=60 -cp src/main/java:src/main/resources \
  src/main/java/br/com/caelum/stella/validation/ie/*.java

# 3. Verificar modularmente todos os pacotes do stella-core (83/83 classes)
for pkg in \
  "src/main/java/br/com/caelum/stella/*.java" \
  "src/main/java/br/com/caelum/stella/format/*.java" \
  "src/main/java/br/com/caelum/stella/inwords/*.java" \
  "src/main/java/br/com/caelum/stella/tinytype/*.java" \
  "src/main/java/br/com/caelum/stella/type/*.java" \
  "src/main/java/br/com/caelum/stella/validation/error/*.java" \
  "src/main/java/br/com/caelum/stella/validation/ie/*.java"; do
  openjml --esc --progress --timeout=60 -cp src/main/java:src/main/resources $pkg
done

for f in src/main/java/br/com/caelum/stella/validation/*.java; do
  openjml --esc --progress --timeout=60 -cp src/main/java:src/main/resources "$f"
done
```

> **Nota:** recomenda-se a execução modular por pacote/classe acima (em vez de passar os 83 arquivos simultaneamente para uma única instância do solver), evitando saturação de memória/contexto do Z3 ao acumular todas as invariantes estáticas do sistema numa única sessão. Caso o binário `openjml` não esteja no `PATH`, substitua pelo caminho local da instalação (ex.: `/caminho/para/openjml`).

### 5.2. Execução dos Testes Unitários (Regressão Funcional)

A partir da raiz do repositório (ou de dentro de `stella-core`):

```bash
mvn test
```

Resultado esperado: **`Tests run: 747, Failures: 0, Errors: 0, Skipped: 0`**.

---

## 6. Autores e Licença

**Especificação Formal JML e Verificação Estática (`--esc`):**
- Flawbert Lorran
- Pedro Lucas Maia de Paiva

**Projeto Original:** [Caelum Stella](https://github.com/caelum/caelum-stella), distribuído sob a licença **Apache License 2.0** (veja [LICENSE.txt](LICENSE.txt)).
