# JReadify 📚

**JReadify** é um gerador modular de e-books (**PDF**, **EPUB** e **HTML**) a partir de capítulos em **Markdown (`.md`)**, desenvolvido em **Java 17**, **Maven Multi-Module**, **JPMS (Java Platform Module System)** e **Spring Boot 3**.

O projeto consolida na prática a jornada completa do livro *"Desbravando SOLID: Práticas avançadas para códigos de qualidade em Java moderno"* (Alexandre Aquiles), evoluindo de um CLI monolítico até uma **Arquitetura Hexagonal (Ports & Adapters)** protegida por módulos JPMS e testes arquiteturais automatizados com **ArchUnit**.

---

## 🏛️ Arquitetura Hexagonal (Ports & Adapters)

O hexágono central (`jreadify-core`) concentra o modelo de domínio imutável (`record`) e os casos de uso, completamente isolados de frameworks de entrega (CLI/Web), bancos de dados e bibliotecas de renderização/geração (iText, Epublib, Jsoup).

```mermaid
flowchart LR
    subgraph Driving["Adaptadores Primários (Driving)"]
        CLI["jreadify-cli (Commons CLI + Spring)"]
        WEB["jreadify-web (Spring Boot REST + JPA/H2)"]
    end

    subgraph Hexagon["Hexágono Central (jreadify-core)"]
        IN_PORT["Driving Ports (JReadify / JReadifyParams)"]
        DOMAIN["Domínio Imutável (Ebook, Chapter, EbookFormat)"]
        OUT_PORT["Driven Ports & SPIs (MarkdownRepository, MarkdownRenderer, EbookAssembler, Plugins)"]
        IN_PORT --> DOMAIN
        IN_PORT --> OUT_PORT
    end

    subgraph Driven["Adaptadores Secundários (Driven & Plugins)"]
        FS["FileSystemMarkdownRepository (Sistema de Arquivos)"]
        DB["DatabaseMarkdownRepository (Spring Data JPA / H2)"]
        MD["MD2HtmlRender (CommonMark - encapsulado)"]
        PDF["jreadify-pdf (iText html2pdf)"]
        EPUB["jreadify-epub (Epublib)"]
        HTML["jreadify-html (Java Templates)"]
        PARADIZO["tema-paradizo (Jsoup CSS Theme)"]
        STATS["estatisticas-ebook (Jsoup + Iterator)"]
    end

    CLI --> IN_PORT
    WEB --> IN_PORT
    CLI -.-> FS
    WEB -.-> DB

    FS -.-> OUT_PORT
    DB -.-> OUT_PORT
    MD -.-> OUT_PORT
    PDF -.-> OUT_PORT
    EPUB -.-> OUT_PORT
    HTML -.-> OUT_PORT
    PARADIZO -.-> OUT_PORT
    STATS -.-> OUT_PORT
```

---

## 🧩 Grafo Acíclico de Módulos (Maven & JPMS)

Todas as dependências apontam exclusivamente em direção à estabilidade (`jreadify-core`), respeitando **ADP**, **SDP** e **SAP**:

```mermaid
flowchart TD
    CLI["jreadify.cli"] --> CORE["jreadify.core"]
    WEB["jreadify-web (Spring Boot)"] --> CORE

    PDF["jreadify.pdf"] --> CORE
    EPUB["jreadify.epub"] --> CORE
    HTML["jreadify.html"] --> CORE

    PARADIZO["br.com.paradizo.tema"] --> CORE
    STATS["br.com.cognitio.estatisticas"] --> CORE

    CLI -. "runtime / ServiceLoader" .-> PDF
    CLI -. "runtime / ServiceLoader" .-> EPUB
    CLI -. "runtime / ServiceLoader" .-> HTML

    WEB -. "runtime / ServiceLoader" .-> PDF
    WEB -. "runtime / ServiceLoader" .-> EPUB
    WEB -. "runtime / ServiceLoader" .-> HTML
```

| Módulo | Papel Arquitetural | JPMS (`module-info.java`) | Pacotes Exportados |
| :--- | :--- | :--- | :--- |
| `jreadify-core` | Domínio, Aplicação, Portas e SPIs | `jreadify.core` | `jreadify.domain`, `jreadify.application`, `jreadify.plugin` (`jreadify.md` e `builder` ocultos) |
| `jreadify-pdf` | Adaptador Secundário PDF (iText) | `jreadify.pdf` | *Nenhum* (`provides EbookAssembler`) |
| `jreadify-epub` | Adaptador Secundário EPUB (Epublib) | `jreadify.epub` | *Nenhum* (`provides EbookAssembler`) |
| `jreadify-html` | Adaptador Secundário HTML | `jreadify.html` | *Nenhum* (`provides EbookAssembler`) |
| `jreadify-cli` | Adaptador Primário CLI | `jreadify.cli` | *Nenhum* (`opens` seletivo ao Spring) |
| `jreadify-web` | Adaptador Primário Web REST | *Unnamed Module* (Híbrido) | Fat JAR Spring Boot 3 |
| `tema-paradizo` | Plugin Externo (`AfterRenderPlugin`) | `br.com.paradizo.tema` | *Nenhum* (`provides AfterRenderPlugin`) |
| `estatisticas-ebook` | Plugin Externo (`AfterGeneratePlugin`) | `br.com.cognitio.estatisticas` | *Nenhum* (`provides AfterGeneratePlugin`) |

---

## 🛠️ Pré-requisitos e Build Multi-Módulo

- **Java JDK 17+**
- **Apache Maven 3.8+**

### 1. Compilar, testar (incluindo ArchUnit) e instalar o Reactor principal

Na raiz do repositório:

```bash
mvn clean install
```

### 2. Compilar e empacotar os plugins externos

```bash
mvn -f tema-paradizo/pom.xml clean package
mvn -f estatistica-ebook/pom.xml clean package
```

---

## 💻 Executando o `jreadify-cli` (via JPMS Modulepath)

Extraia a distribuição gerada pelo módulo `jreadify-cli`:

```bash
mkdir -p /tmp/jreadify-dist
unzip -o jreadify-cli/target/jreadify-cli-1.0-SNAPSHOT-distribution.zip -d /tmp/jreadify-dist
```

### Execução padrão (sem plugins)

```bash
/tmp/jreadify-dist/jreadify.sh -d ./livro-exemplo -f pdf -o /tmp/livro.pdf
/tmp/jreadify-dist/jreadify.sh -d ./livro-exemplo -f epub -o /tmp/livro.epub
/tmp/jreadify-dist/jreadify.sh -d ./livro-exemplo -f html -o /tmp/livro-html
```

### Plugar `tema-paradizo` e `estatisticas-ebook` no `--module-path`

Basta copiar os JARs modulares dos plugins (e a dependência modular `jsoup`) para `libs/`:

```bash
cp tema-paradizo/target/tema-paradizo-1.0-SNAPSHOT.jar /tmp/jreadify-dist/libs/
cp estatistica-ebook/target/estatisticas-ebook-1.0-SNAPSHOT.jar /tmp/jreadify-dist/libs/
cp tema-paradizo/target/libs/*.jar /tmp/jreadify-dist/libs/

/tmp/jreadify-dist/jreadify.sh -d ./livro-exemplo -f pdf -o /tmp/livro-estilizado.pdf
```

### Opções de Linha de Comando

| Opção | Flag Longa | Descrição | Default |
| :--- | :--- | :--- | :--- |
| `-d` | `--dir <path>` | Diretório contendo os arquivos `.md` do livro | Diretório atual |
| `-f` | `--format <fmt>` | Formato de saída (`pdf`, `epub` ou `html`) | `pdf` |
| `-o` | `--output <path>` | Caminho do arquivo/diretório de saída | `book.{format}` |
| `-v` | `--verbose` | Exibe *stacktrace* detalhado em caso de erro | `false` |

---

## 🌐 Executando o `jreadify-web` (Spring Boot REST API)

Suba a aplicação Web (com banco **H2 em memória** já pré-populado via `data.sql`):

```bash
mvn -pl jreadify-web spring-boot:run
```

Ou via JAR executável:

```bash
java -jar jreadify-web/target/jreadify-web-1.0-SNAPSHOT.jar
```

### Principais Endpoints (`http://localhost:8080`)

- **Listar livros cadastrados**:
  ```bash
  curl -s http://localhost:8080/api/books
  ```
- **Consultar capítulos de um livro**:
  ```bash
  curl -s http://localhost:8080/api/books/1
  ```
- **Gerar e baixar e-book (PDF, EPUB ou HTML compactado em `.zip`)**:
  ```bash
  curl -OJ http://localhost:8080/api/books/1/ebooks/pdf
  curl -OJ http://localhost:8080/api/books/1/ebooks/epub
  curl -OJ http://localhost:8080/api/books/1/ebooks/html
  ```
- **Cadastrar novo livro com validação (Bean Validation + RFC 7807 `ProblemDetail`)**:
  ```bash
  curl -X POST http://localhost:8080/api/books \
    -H "Content-Type: application/json" \
    -d '{
      "title": "Clean Architecture em Java",
      "chapters": [
        {
          "chapterOrder": 1,
          "title": "Introdução",
          "markdownContent": "# Introdução\n\nIsolando regras de negócio."
        }
      ]
    }'
  ```

---

## 🔌 Como Estender o JReadify

### Criar um Novo Plugin (`AfterRenderPlugin` ou `AfterGeneratePlugin`)

1. Crie um projeto Maven dependendo apenas de `jreadify:jreadify-core` (`<scope>provided</scope>`).
2. Implemente `jreadify.plugin.AfterRenderPlugin` (transformação `String -> String` de cada capítulo HTML) ou `jreadify.plugin.AfterGeneratePlugin` (pós-processamento sobre o `Ebook` imutável).
3. Declare o provedor no `module-info.java` (e opcionalmente em `META-INF/services/` para uso via classpath):
   ```java
   module meu.plugin {
       requires jreadify.core;
       provides jreadify.plugin.AfterRenderPlugin with meu.plugin.MeuPlugin;
   }
   ```
4. Copie o `.jar` gerado (e suas dependências de runtime) para o diretório `libs/` da distribuição.

### Adicionar um Novo Formato de E-book (`EbookAssembler`)

1. Adicione a constante correspondente em `EbookFormat` (se aplicável) e crie um módulo `jreadify-novoformato` dependendo de `jreadify-core`.
2. Implemente `jreadify.application.EbookAssembler` (`accept(EbookFormat)` e `assemble(Ebook)`).
3. Registre o serviço em `module-info.java` (`provides jreadify.application.EbookAssembler with ...`) e em `META-INF/services/jreadify.application.EbookAssembler`.
4. Tanto o `ServiceLoader` no JPMS quanto o `BeanFactoryPostProcessor` do Spring descobrirão o novo gerador automaticamente.

---

## 📄 Licença & Créditos

Distribuído sob a licença MIT. Veja [LICENSE](LICENSE) para mais detalhes.
Baseado na obra *"Desbravando SOLID: Práticas avançadas para códigos de qualidade em Java moderno"* de Alexandre Aquiles (Editora Casa do Código).
