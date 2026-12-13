# Study Plan

A Study Plan é uma linguagem de domínio específico (DSL — Domain-Specific Language) declarativa, desenvolvida com o propósito de facilitar a criação e a organização de planejamentos de estudo.

A linguagem permite definir matérias, estabelecer prioridades, organizar tópicos e determinar a quantidade de Pomodoros destinados ao estudo e à revisão de conteúdos. A partir dessas informações, o interpretador gera um planejamento consolidado, apresentando a distribuição do tempo e a carga total de estudos.

## Programação Funcional

Inicialmente desenvolvida em Python utilizando o Lark como gerador de parser, a Study Plan foi reimplementada em Clojure, seguindo os princípios do paradigma de programação funcional e sem utilizar geradores externos de parser.

A implementação utiliza uma biblioteca própria de Parser Combinators, permitindo construir parsers complexos a partir da composição de funções menores, genéricas e reutilizáveis.

### Conceitos da Programação Funcional Aplicados

- Funções puras;
- Funções de alta ordem;
- Funções de primeira classe;
- Imutabilidade;
- Closures;
- Recursão;
- Composição de funções;
- Transformação e redução de coleções;
- Separação entre processamento e efeitos colaterais.

## Exemplo de utilização

Um programa escrito na Study Plan possui a seguinte estrutura:

```clj
Materia "Programacao" {
    Prioridade: Alta;

    Topico "Recursividade" {
        Estudar: 3 Pomodoros;
        Revisar: 1 Pomodoro;
    }

    Topico "Programacao Funcional" {
        Estudar: 4 Pomodoros;
    }
}

Materia "Banco de Dados" {
    Prioridade: Media;

    Topico "SQL" {
        Estudar: 2 Pomodoros;
        Revisar: 1 Pomodoro;
    }
}
```

Após o processamento, o interpretador apresenta um relatório contendo os totais de estudo e revisão por tópico, matéria e planejamento.

> [!NOTE]
>
> O interpretador considera que cada Pomodoro corresponde a 25 minutos.

## Arquitetura e Funcionamento

```mermaid
flowchart TD
    A["Código-fonte (.study)"] --> B["Parser"]
    C["Parser Combinators"] --> B

    B -->|Sucesso| D["AST"]
    B -->|Falha| E["Erro sintático com posição"]

    D --> F["Verificador de tipos"]

    F -->|Sem erros| G["Interpretador"]
    F -->|Com erros| H["Erros semânticos"]

    G --> I["Planejamento de estudos"]
```

## Estrutura do Projeto

```bash
.
├── deps.edn
├── examples
│   ├── example.study
│   ├── invalid_priority.study
│   ├── invalid.study
│   └── invalid_syntax.study
├── README.md
├── src
│   └── study_plan
│       ├── checker.clj
│       ├── combinators.clj
│       ├── core.clj
│       ├── interpreter.clj
│       └── parser.clj
└── test
    └── study_plan
        ├── checker_test.clj
        ├── combinators_test.clj
        ├── errors_test.clj
        ├── interpreter_test.clj
        ├── parser_test.clj
        └── test_runner.clj
```

## Como Executar

> [!IMPORTANT]
>
> Pré-requisitos:
>
> - Java JDK;
> - Clojure CLI oficial.

### Executando um Programa

Para executar um programa basta, na raíz do projeto, executar:

```bash
clojure -M:run <arquivo.study>
```

Teste com um exemplo:

```bash
clojure -M:run examples/example.study
```

#### Visualizando a AST

Para visualizar a AST, basta adicionar o argumento `--ast` na frente:

```bash
clojure -M:run examples/example.study --ast
```

#### Verificando erros semânticos

```bash
clojure -M:run examples/invalid.study
```

#### Verificando erros sintáticos

```bash
clojure -M:run examples/invalid_syntax.study
```

#### Verificando prioridade inválida

```bash
clojure -M:run examples/invalid_priority.study
```

### Executando os Testes

Para executar todas as suítes de testes unitários:

```bash
clojure -M:test
```
