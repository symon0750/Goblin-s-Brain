# Goblin Android (Uso Pessoal) — Especificação Funcional e Técnica

> **Estado do projeto:** Pré-implementação (documentação técnica, arquitetura oficial e planejamento concluídos; implementação ainda **não autorizada**).  
> **Versão da especificação:** 1.3 — Consolidação Definitiva das Diretrizes Arquiteturais (`Clean Architecture pragmática + MVVM + UDF`, `ARQ-001`..`ARQ-012` e proteção automatizada em módulo único `:app`; inclui alinhamento dos diagramas de sequência e `ARQ-003`).  
> **Última revisão documental:** 2026-12-31.  
> **Plataforma:** Android nativo (Kotlin, Jetpack Compose, Room, SQLite).  
> **Diretriz arquitetural obrigatória:** Clean Architecture pragmática + MVVM + UDF (ver Seção 4 e `ADR-001`/`ADR-012`).  
> **Escopo desta execução:** Exclusivamente documental neste `README.md`. Nenhum código-fonte, layout, banco de dados, migração, dependência ou configuração foi alterado.

---

## Sumário

1. [Estado atual do repositório (inspeção real)](#1-estado-atual-do-repositório-inspeção-real)
2. [Visão geral do sistema](#2-visão-geral-do-sistema)
3. [Requisitos e especificação funcional completa](#3-requisitos-e-especificação-funcional-completa)
4. [Arquitetura](#4-arquitetura)
5. [Diagramas](#5-diagramas)
6. [Modelo de dados](#6-modelo-de-dados)
7. [Estratégia de recorrência](#7-estratégia-de-recorrência)
8. [Inteligência artificial e transcrição de voz](#8-inteligência-artificial-e-transcrição-de-voz)
9. [Desempenho e longevidade](#9-desempenho-e-longevidade)
10. [Estratégia de testes](#10-estratégia-de-testes)
11. [Plano de implementação](#11-plano-de-implementação)
12. [Matriz de rastreabilidade](#12-matriz-de-rastreabilidade)
13. [Riscos, decisões arquiteturais (ADRs) e pendências](#13-riscos-decisões-arquiteturais-adrs-e-pendências)
14. [Referências oficiais](#14-referências-oficiais)

---

## 1. Estado atual do repositório (inspeção real)

A inspeção completa do repositório foi realizada diretamente nos arquivos do projeto antes da redação deste documento.

### 1.1. Estrutura encontrada

- **Arquivos na raiz:** `.env.example`, `.gitignore`, `build.gradle.kts`, `debug.keystore.base64`, `gradle.properties`, `gradlew`, `metadata.json`, `settings.gradle.kts`, além dos diretórios `app/`, `gradle/` e `public/`.
- **Módulo Gradle:** apenas `:app` (`rootProject.name = "My Application"` em `settings.gradle.kts`).
- **Código-fonte existente (`app/src/main/java/com/example/`):**
  - `MainActivity.kt` — template padrão do Android Studio com `enableEdgeToEdge()`, `MyApplicationTheme`, `Scaffold` e `Greeting("Android")`.
  - `ui/theme/Color.kt`, `ui/theme/Theme.kt`, `ui/theme/Type.kt` — tema Material 3 padrão (`MyApplicationTheme`, cores `Purple*`/`Pink*`, dynamic color em Android 12+).
- **Testes existentes:**
  - `app/src/test/java/com/example/ExampleUnitTest.kt` e `ExampleRobolectricTest.kt` (teste de fumaça lendo `R.string.app_name` em SDK 36).
  - `app/src/androidTest/java/com/example/ExampleInstrumentedTest.kt`.
  - `app/src/test/resources/robolectric.properties`.
- **Recursos e manifesto:**
  - `app/src/main/res/values/strings.xml` — apenas `<string name="app_name">My Application</string>`.
  - `app/src/main/AndroidManifest.xml` — nenhuma `<uses-permission>` declarada; `android:allowBackup="true"` apontando para `res/xml/backup_rules.xml` e `res/xml/data_extraction_rules.xml` (ambos apenas com comentários de exemplo).
  - Ícones launcher padrão (`ic_launcher*`).
- **Documentação anterior:**
  - Não existia `README.md` na raiz do repositório.
  - Único documento funcional localizado: `public/assets/aistudio/especificacao_funcional_goblin_android_v0.1_129db9e6.md` (anexo original, **mantido intacto** e integralmente incorporado neste `README.md`). Não há outros arquivos Markdown redundantes no repositório.

### 1.2. Configuração de build e dependências já presentes no template

| Item | Valor verificado no repositório |
|---|---|
| AGP | `9.1.1` |
| Gradle Wrapper | `9.3.1` |
| Kotlin / Compose Plugin | `2.4.21` |
| KSP | `2.3.14` |
| `namespace` / `applicationId` | `com.example` / `com.example` (pendente de personalização na etapa de implementação) |
| `minSdk` / `compileSdk` / `targetSdk` | `24` / `37` / `37` |
| Java compatibility | `JavaVersion.VERSION_11` |
| Compose BOM | `2026.06.01` (`material3`, `icons-core`, `icons-extended`, `ui`, `tooling-preview`) |
| Lifecycle | `2.8.7` (`runtime-ktx`, `runtime-compose`, `viewmodel-compose`) |
| Activity Compose | `1.10.1` |
| Room | `2.7.0` (`room-runtime`, `room-ktx`, `ksp room-compiler`) |
| Coroutines | `1.10.2` (`core`, `android`, `test`) |
| Networking / JSON | Retrofit `2.12.0`, Converter Moshi `2.12.0`, Moshi Kotlin `1.15.2` + `ksp moshi-kotlin-codegen`, OkHttp `4.10.0`, Logging Interceptor `4.10.0` |
| Firebase (pré-declarado no template) | Firebase BOM `35.1.0` (`firebase-ai`, `firebase-appcheck-recaptcha`, `firebase-appcheck-debug`), plugin `google-services` `4.5.0` com `missingGoogleServicesStrategy = WARN` e `googleServices.missing.passthrough=true` |
| Segredos | `secrets-gradle-plugin` `2.0.1` lendo `.env` / `.env.example` (atualmente `GEMINI_API_KEY` está **comentado**) |
| Testes | JUnit `4.13.2`, Robolectric `4.16.1`, `androidx.test:core` `1.6.1`, `runner` `1.6.2`, `ext:junit` `1.3.0`, Espresso `3.7.0`, `compose-ui-test-junit4` |
| Dependências **comentadas** em `app/build.gradle.kts` | `navigation-compose` (`2.8.9`), `datastore-preferences` (`1.1.7`), `accompanist-permissions` (`0.37.3`), `coil-compose` (`2.7.0`), CameraX, Play Services Location, `firebase-firestore`, `firebase-auth`, Credentials/GoogleID |
| `gradle.properties` relevante | `android.nonTransitiveRClass=true`, `org.gradle.caching=true`, `org.gradle.configuration-cache=true`, `kotlin.compiler.execution.strategy=in-process` |

### 1.3. O que já existe vs. o que não existe

- **Existe:** esqueleto Android Compose compilável de template, catálogo de versões (`libs.versions.toml`) com Room/Retrofit/Moshi/Firebase AI já declarados, `metadata.json` vazio (`name`/`description` vazios) e a especificação funcional anexada.
- **Não existe:** qualquer tela, ViewModel, entidade ou banco Room, DAO, migração, caso de uso, repositório, camada de IA, módulo de recorrência, serviço de transcrição, exportador/importador, permissões no manifesto, arquivo `.env` ativo ou `google-services.json`.

> **Observação de segurança:** `app/build.gradle.kts` contém `signingConfigs` gerenciados pela plataforma e **não devem ser removidos nem modificados** em futuras etapas de implementação. Além disso, `metadata.json` preserva `majorCapabilities: ["MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API"]`.

---

## 2. Visão geral do sistema

### 2.1. Objetivo

Reproduzir funcionalmente as **nove ferramentas do Goblin Tools** em um único aplicativo Android nativo para **uso exclusivamente pessoal**, preservando seus comportamentos, interações, fluxos e integrações entre ferramentas, com **apenas duas extensões aprovadas**:

1. **Tarefas recorrentes** integradas ao Magic ToDo e ao Taskmaster, com reprodução completa da estrutura de subtarefas em cada ocorrência.
2. **Transcrição de voz** exclusivamente interna ao **Compiler** (em português brasileiro).

### 2.2. Público de utilização

- Usuário único (uso estritamente pessoal, individual, sem contas, login ou colaboração).

### 2.3. Escopo funcional (as 9 ferramentas)

1. **Magic ToDo:** gerenciamento, organização e decomposição de tarefas com níveis de detalhamento (*Spiciness*), categorias por emoji, abas, estimativas, priorização, templates, desfazer/refazer, operações em lote, exportação/importação e **recorrência com reprodução de subtarefas**.
2. **Formalizer:** transformação de textos conforme tom e estilo desejados, com *Spiciness*, favoritos, tons personalizados e comparação lado a lado.
3. **Judge:** interpretação emocional, intenção e tom de mensagens, diferenciando interpretação provável de certeza, com sugestão de resposta e continuidade por interações sucessivas.
4. **Taskmaster:** execução orientada de tarefas do Magic ToDo, uma por vez, com temporizador baseado em estimativa, sugestão contextual da próxima tarefa e decomposição quando houver dificuldade.
5. **Professor:** explicação de assuntos, conceitos ou perguntas com exemplos e controle de profundidade/simplicidade.
6. **Consultant:** apoio à tomada de decisão com contexto, opções, prós, contras e recomendação fundamentada.
7. **Estimator:** estimativa aproximada de duração de atividades com ajuste de intensidade e aplicação opcional a tarefas do Magic ToDo.
8. **Compiler:** transformação de pensamentos desorganizados em lista de ações executáveis revisáveis para envio ao Magic ToDo, incluindo **transcrição de voz interna em português brasileiro**.
9. **Chef:** sugestão de receitas a partir de ingredientes, equipamentos, habilidade culinária e informações complementares, com envio ao Magic ToDo.

### 2.4. Limitações e restrições do projeto

- Aplicativo exclusivamente Android (sem web, PWA, desktop ou iOS).
- Desenvolvimento nativo em Kotlin e Jetpack Compose.
- Persistência local em Room/SQLite (sem nuvem para dados de tarefas).
- Sem autenticação, colaboração multiusuário ou compartilhamento por links hospedados.
- Sem sincronização entre dispositivos nesta versão.
- Sem sistema independente de hábitos (Atoms é referência conceitual apenas para recorrência com repetição de subtarefas).
- Sem calendário independente, sistema de anotações ou assistente geral de conversação.
- Sem ditado global, teclado flutuante, integração com outros apps ou overlay do Android (Wispr Flow é referência conceitual apenas para a transcrição dentro do Compiler).
- Sem módulos adicionais fora do escopo definido.
- Funcionalidade offline para consulta e gerenciamento de tarefas já armazenadas; IA e transcrição remota (se escolhida) exigem rede apenas sob demanda.

### 2.5. Referências de produto e engenharia

| Referência | Responsabilidade no projeto | O que adotamos | O que **não** adotamos |
|---|---|---|---|
| **Goblin Tools** | Produto, funcionalidades, UX e organização das 9 ferramentas | Todas as 9 ferramentas, slider *Spiciness*, tons do Formalizer, comparação lado a lado, emojis automáticos, abas, bulk actions, exportações (`Markdown`, `iCal`, arquivo/JSON, `Todoist CSV`) | Conta Pro/nuvem paga, web/iOS, sincronização entre dispositivos |
| **AppFlowy** | Engenharia, arquitetura, separação de responsabilidades, persistência local-first e manutenção de longo prazo | Filosofia *local-first* (SQLite como fonte de verdade isolada da rede), **Clean Architecture pragmática + MVVM + UDF** com fronteiras verificáveis automaticamente, modularização vertical por feature, estado reativo granular, contratos plugáveis de storage/provedores, migrações explícitas e versionadas | Stack Rust/FFI, Flutter, RocksDB, CRDT (`yrs`), infraestrutura de sync/backend colaborativo |
| **Atoms** | Exclusivamente o conceito de tarefas recorrentes com repetição de subtarefas | Reprodução da árvore de subtarefas a cada nova ocorrência com independência histórica | Rastreador de hábitos independente, streaks/pontuação de hábitos |
| **Wispr Flow** | Exclusivamente a experiência de transcrição de voz no Compiler | Botão de microfone contextual, captura fluida em `pt-BR`, cancelamento seguro sem perder texto e revisão antes do envio | Ditado global, teclado próprio, overlay sobre outros aplicativos |

---

## 3. Requisitos e especificação funcional completa

Esta seção incorpora **integralmente** o conteúdo de `especificacao_funcional_goblin_android_v0.1_129db9e6.md`, preservando todos os identificadores para rastreabilidade.

### 3.1. Requisitos funcionais

#### RF-001 — Magic ToDo

**Objetivo:** permitir a criação, organização, decomposição e acompanhamento de tarefas.

| ID | Requisito |
|---|---|
| RF-001.1 | Criar tarefas manualmente. |
| RF-001.2 | Editar e excluir tarefas. |
| RF-001.3 | Marcar tarefas como concluídas ou não concluídas. |
| RF-001.4 | Adicionar, editar e remover subtarefas. |
| RF-001.5 | Decompor tarefas automaticamente utilizando IA. |
| RF-001.6 | Ajustar o nível de detalhamento da decomposição (Spiciness). |
| RF-001.7 | Reordenar tarefas por arrastar e soltar. |
| RF-001.8 | Associar categorias automáticas às tarefas principais, utilizando emojis. |
| RF-001.9 | Filtrar tarefas por categoria. |
| RF-001.10 | Ocultar tarefas concluídas. |
| RF-001.11 | Estimar a duração individual das tarefas. |
| RF-001.12 | Estimar a duração das tarefas em conjunto. |
| RF-001.13 | Priorizar tarefas utilizando IA. |
| RF-001.14 | Organizar tarefas em listas independentes, representadas por abas. |
| RF-001.15 | Renomear e excluir abas. |
| RF-001.16 | Remover abas vazias. |
| RF-001.17 | Marcar todas as tarefas de uma lista como não concluídas. |
| RF-001.18 | Limpar estimativas, tarefas concluídas ou toda a lista. |
| RF-001.19 | Disponibilizar desfazer e refazer operações. |
| RF-001.20 | Disponibilizar operações em lote. |
| RF-001.21 | Disponibilizar templates de tarefas e listas. |
| RF-001.22 | Exportar e importar informações das listas. |

**Detalhes comportamentais obrigatórios:**
- A intensidade do *Spiciness* deverá influenciar a quantidade/granularidade de etapas sugeridas pela IA (ex.: escala discreta de 1 a 5 pimentas, fiel ao Goblin Tools).
- O detalhamento poderá ser ajustado sem precisar reconstruir a lista inteira.
- As tarefas deverão manter sua hierarquia de subtarefas.
- Operações de exclusão e limpeza deverão ter confirmação ou possibilidade de desfazer, conforme o comportamento de referência.
- **Avaliação dos formatos de exportação do Goblin Tools (conforme solicitado em RF-001.22):**

| Formato | Suporte na referência Goblin Tools | Recomendação técnica neste app | Finalidade |
|---|---|---|---|
| **JSON próprio versionado** | *Save/Load from file* usa arquivo próprio (`.goblin`, formato sem especificação aberta documentada) | **Obrigatório (v1)** — envelope próprio documentado | Backup/restauração fiel (listas, tarefas, subtarefas, estimativas, prioridades, `due_date`, regras recorrentes e histórico) |
| **Markdown (`.md`)** | Confirmado na web (checklists `- [ ]`) | **Obrigatório (v1)** | Leitura humana e exportação para apps de notas |
| **iCalendar Tasks (`VTODO`, `.ics`)** | Confirmado na web (tarefas sem data obrigatória) | **Obrigatório (v1)** | Importação em apps de tarefas/calendário; quando houver `due_date`, preenche `DUE` |
| **iCalendar Events (`VEVENT`, `.ics`)** | Confirmado na web (agenda consecutiva a partir de 9h do dia seguinte usando estimativas) | **Recomendado (v1)** | Blocos sugeridos no calendário externo com subtarefas na `DESCRIPTION` |
| **CSV compatível com Todoist** | Confirmado na web (hierarquia por `INDENT`) | **Recomendado (v1)** | Portabilidade prática para Todoist mantendo subtarefas |
| **Notion / Asana / TickTick / Amazing Marvin** | Confirmados no menu web | **Fora da v1 (avaliação futura)** | Apenas sob demanda real do usuário, para evitar manter serializadores sem uso |
| **Copiar texto / Imprimir (Android Print)** | Confirmados na web | **Incluído na v1** | Compartilhamento nativo via `ACTION_SEND` e `PrintManager` |

#### RF-002 — Formalizer

**Objetivo:** reformular textos conforme o estilo ou tom desejado.

- Campo para inserir texto.
- Seleção do tom desejado (tons de referência do Goblin Tools: *mais profissional*, *mais educado*, *menos sarcástico*, *mais técnico*, *mais acessível/simples*, *mais direto*, *mais formal*, *mais informal*, *mais amigável*, *mais apaixonado*, *mais raivoso*, *lista em tópicos*, *mais sociável*, além de tons personalizados salvos localmente).
- Conversão do texto.
- Ajuste da intensidade do estilo (*Spiciness*).
- Geração de novas versões.
- Favoritar tons.
- Comparar diferentes tons lado a lado (em telas compactas, carrossel/abas deslizáveis ou split vertical; em telas médias/expandidas, colunas lado a lado).
- Retornar da comparação para o modo individual.
- Copiar o resultado (e compartilhar via mecanismo nativo do Android).
- Permitir modificação do texto e nova transformação.

#### RF-003 — Judge

**Objetivo:** analisar a interpretação emocional de uma mensagem.

- Inserção de uma mensagem.
- Análise de emoção, intenção e tom.
- Apresentação da interpretação (diferenciando explicitamente **interpretação provável** de certeza sobre a intenção de outra pessoa).
- Opção de sugerir uma resposta.
- Continuação da análise por meio de interações sucessivas (encadeamento de contexto local).

#### RF-004 — Taskmaster

**Objetivo:** auxiliar na execução das tarefas do Magic ToDo, conduzindo o usuário por uma tarefa de cada vez.

| ID | Requisito |
|---|---|
| RF-004.1 | Selecionar uma lista do Magic ToDo. |
| RF-004.2 | Exibir as tarefas disponíveis dessa lista. |
| RF-004.3 | Permitir escolher a próxima tarefa. |
| RF-004.4 | Iniciar temporizador baseado na estimativa. |
| RF-004.5 | Gerar estimativa automaticamente quando não houver uma. |
| RF-004.6 | Concluir tarefas durante a execução. |
| RF-004.7 | Sugerir a próxima tarefa. |
| RF-004.8 | Considerar prazos, categorias e horário do dia nas sugestões. |
| RF-004.9 | Permitir decomposição da tarefa atual quando o usuário estiver com dificuldade. |

- O temporizador deverá apresentar o progresso da execução, sem impedir que o usuário interrompa (pause) ou retome uma atividade.

#### RF-005 — Professor

**Objetivo:** explicar assuntos de maneira compreensível.

- Campo para inserir assunto, conceito ou pergunta.
- Geração de explicação.
- Exemplos para facilitar o entendimento.
- Controle de profundidade e simplicidade.
- Possibilidade de solicitar novamente uma explicação.

#### RF-006 — Consultant

**Objetivo:** auxiliar na tomada de decisões.

- Campo para descrever a situação.
- Informações adicionais sobre o contexto.
- Análise de opções.
- Apresentação de prós e contras.
- Recomendação fundamentada nas informações recebidas.

#### RF-007 — Estimator

**Objetivo:** estimar quanto tempo uma tarefa ou atividade poderá exigir.

- Inserção de atividade.
- Ajuste de intensidade.
- Geração de estimativa.
- Nova geração de estimativa.
- Integração com as tarefas do Magic ToDo (a estimativa só é armazenada quando o usuário solicita sua aplicação a uma tarefa).

#### RF-008 — Compiler

**Objetivo:** transformar pensamentos desorganizados em ações executáveis.

- Campo amplo para inserir pensamentos.
- Processamento do texto pela IA.
- Identificação de ações executáveis.
- Organização das ações em uma lista.
- Revisão dos resultados (obrigatória antes do envio — `RN-008`).
- Envio das tarefas ao Magic ToDo.

**Extensão aprovada — Transcrição de voz no Compiler:**
- Disponibilizar botão de microfone dentro do Compiler.
- Capturar a fala do usuário (idioma `pt-BR`).
- Transcrever a fala para texto.
- Inserir a transcrição no campo do Compiler.
- Permitir revisão e edição antes do processamento.
- Permitir cancelar a gravação.
- Preservar o texto já digitado ao iniciar ou cancelar uma gravação.
- Exclusivamente interna ao Compiler (sem integração com teclado, outras aplicações ou sobreposição do Android).

#### RF-009 — Chef

**Objetivo:** sugerir receitas utilizando os ingredientes disponíveis.

- Campo para inserir ingredientes.
- Campo para informações complementares (restrições, porções, preferências).
- Informações sobre equipamentos disponíveis.
- Consideração da habilidade culinária.
- Geração de sugestão de receita.
- Envio do resultado ao Magic ToDo (como tarefa principal com etapas/ingredientes em subtarefas).

#### RF-010 — Tarefas recorrentes

**Objetivo:** permitir que qualquer tarefa criada no Magic ToDo seja configurada para se repetir automaticamente, reproduzindo sua estrutura de subtarefas, sem criar uma ferramenta ou lista independente.

| Sub-requisito | Detalhamento preservado da especificação v0.1 |
|---|---|
| **RF-010.1 — Configuração** | Repetir diariamente, em dias específicos da semana, semanalmente, mensalmente ou em intervalo personalizado; data de início e, opcionalmente, data de término ou quantidade de ocorrências. |
| **RF-010.2 — Reprodução das subtarefas** | Cada ocorrência recebe título principal, categoria, estimativa de duração, prioridade, estrutura completa de subtarefas e estimativas individuais das subtarefas quando existentes; cada ocorrência é independente das demais. |
| **RF-010.3 — Comportamento das subtarefas** | Subtarefas nascem não concluídas; alterações numa ocorrência não afetam outras; alterações na estrutura original afetam apenas as próximas ocorrências, preservando o histórico anterior. |
| **RF-010.4 — Edição e exclusão** | Permitir: editar somente uma ocorrência; editar a definição recorrente para próximas ocorrências; excluir uma ocorrência específica; encerrar uma recorrência; excluir definitivamente a definição e suas ocorrências futuras. Ocorrências históricas concluídas deverão ser preservadas. |
| **RF-010.5 — Atrasos e não executadas** | Ocorrência não concluída continua disponível como atrasada; nova data de repetição não conclui, exclui nem substitui automaticamente a anterior; ocorrências individualizadas podem ser concluídas, ignoradas (`SKIPPED`) ou excluídas explicitamente. |
| **RF-010.6 — Integração** | **Magic ToDo:** definição pertence à tarefa original; ocorrências aparecem na mesma lista; gerenciamento e histórico consultável acontecem ali. **Taskmaster:** executa ocorrências disponíveis como tarefas independentes com subtarefas individuais e temporizador alimentado pela estimativa; conclusão reflete no Magic ToDo; sugestões consideram atrasadas e disponíveis; **não** cria nem administra regras de recorrência. |
| **RF-010.7 — Integridade** | Sem ocorrências duplicadas; sem perda após reiniciar; edição da definição não reescreve histórico; conclusão de uma não afeta outra; processamento idempotente; geração futura sob demanda (sem materializar todo o futuro no banco). |

### 3.2. Integração entre ferramentas

| Origem | Destino | Comportamento |
|---|---|---|
| Compiler | Magic ToDo | Enviar ações identificadas (e revisadas) como tarefas. |
| Chef | Magic ToDo | Enviar o resultado como tarefa ou lista de etapas. |
| Magic ToDo | Estimator | Estimar duração de tarefas. |
| Estimator | Magic ToDo | Aplicar estimativa à tarefa selecionada. |
| Magic ToDo | Taskmaster | Disponibilizar tarefas (incluindo ocorrências recorrentes) para execução. |
| Taskmaster | Magic ToDo | Atualizar a conclusão da tarefa executada. |
| Formalizer | Compartilhamento | Copiar ou compartilhar resultado. |
| Judge | Resposta | Gerar sugestões de resposta. |
| Professor | Resultado | Apresentar explicação e exemplos. |
| Consultant | Resultado | Apresentar análise e recomendação. |

O compartilhamento entre ferramentas deverá manter a informação original sempre que possível, evitando que uma transformação por IA substitua dados sem autorização.

### 3.3. Recursos complementares

| Recurso | Implementação planejada |
|---|---|
| Templates de tarefas | Armazenados localmente (`task_templates` e `task_template_items`). |
| Histórico das ferramentas | Histórico local consultável (`tool_history` e `execution_sessions` finalizadas). |
| Compartilhamento de listas | Mecanismo nativo do Android (`Intent.ACTION_SEND` / `FileProvider`). |
| Tons personalizados | Configurações e exemplos personalizados locais (`custom_tones`). |
| Sincronização entre dispositivos | Não implementada nesta versão. |

### 3.3.1. Auditoria de fidelidade ao produto de referência (controle de escopo)

Para não apresentar suposições ou adaptações técnicas como recursos confirmados do Goblin Tools original, cada item adicional/sensível é classificado abaixo:

| Recurso / Atributo | Classificação | Evidência / Justificativa |
|---|---|---|
| **9 ferramentas** (*Magic ToDo, Formalizer, Judge, Taskmaster, Professor, Consultant, Estimator, Compiler, Chef*) | **Confirmado na referência oficial** (web e página Google Play) | Listadas em `goblin.tools`, `android.goblin.tools/Taskmaster` e Play Store. |
| **Botão *Prioritize* com IA (reordenação)** | **Confirmado apenas na versão web** (comportamento detalhado no Android não verificado) | Menu inferior do Magic ToDo web possui ação *Prioritize*; não há evidência pública de etiquetas corporativas fixas (*High/Medium/Low*). |
| **Campo estruturado `priority` (`NONE..URGENT`)** | **Adaptação técnica** (não confirmada na UI do Goblin Tools) | Usado internamente para registrar priorização e alimentar `TaskSuggestionScorer` do Taskmaster e regras recorrentes (`RF-010.2`). **Padrão:** `NONE` (oculto na UI quando não definido, evitando poluir o visual fiel ao Goblin Tools). |
| **Datas de vencimento (`due_date` / `due_time`)** | **Adaptação técnica necessária** (divergência web × Taskmaster) | Magic ToDo web documenta **ausência** de datas de vencimento (exportações iCal/CSV saem sem datas). A página oficial do **Taskmaster Android** menciona sugestões considerando *deadlines* (prazos). Como o app exige prazos e recorrência (`RF-004.8`, `RF-010`), `due_date`/`due_time` existem como campos **opcionais** em tarefas avulsas e obrigatórios em ocorrências recorrentes. |
| **Comportamento interno de datas/prioridades no app Android pago** | **Hipótese ainda não verificada** | O binário pago da Google Play não é publicamente inspecionável. Se o proprietário do app quiser ajustes com base no uso pessoal do app oficial, isso está aberto na Seção 13.4. |
| **Templates embutidos** | **Confirmado na versão web** | Magic ToDo web possui repositório de templates comuns prontos (adicionar na aba atual ou em nova aba). |
| **Templates customizáveis do usuário** | **Confirmado no Goblin Tools Pro** (reproduzido localmente sem conta) | Exigido em `RF-001.21`; armazenado localmente em `task_templates`/`task_template_items`. |
| **Histórico das ferramentas** | **Confirmado no Goblin Tools Pro** (últimos 50 resultados/ferramenta) | Adaptado localmente em SQLite (`tool_history` e `execution_sessions`) sem limite arbitrário de 50, porém sempre paginado sob demanda. |
| **Tons personalizados no Formalizer** | **Confirmado no Goblin Tools Pro** | Armazenados localmente em `custom_tones`. |
| **Undo/Redo no Magic ToDo** | **Requerido na especificação funcional (`RF-001.19`)** | Implementado localmente via Command Pattern limitado (30 ações). |
| **Exportação Markdown / iCal `VTODO` e `VEVENT` / CSV Todoist / Copy / Print** | **Confirmado na versão web** | Documentados na página oficial do Magic ToDo. |
| **Backup/Restauração em JSON próprio versionado + SHA-256** | **Adaptação técnica necessária** | Substitui o arquivo proprietário `.goblin` (formato não documentado publicamente) para cumprir `RNF-010` e `RNF-016` com validação de integridade. |
| **Tarefas recorrentes com subtarefas (`RF-010`)** | **Extensão aprovada** (referência conceitual: Atoms) | Não faz parte do Goblin Tools original. |
| **Transcrição de voz interna no Compiler (`RF-008`)** | **Extensão aprovada** (referência conceitual: Wispr Flow) | Não faz parte do Goblin Tools original. |

### 3.4. Requisitos não funcionais

| ID | Requisito |
|---|---|
| RNF-001 | Executar exclusivamente no Android. |
| RNF-002 | Utilizar Kotlin e Jetpack Compose. |
| RNF-003 | Utilizar banco de dados local com Room e SQLite. |
| RNF-004 | Preservar os dados entre encerramentos e atualizações do aplicativo. |
| RNF-005 | Implementar migrações versionadas e seguras. |
| RNF-006 | Evitar carregamento desnecessário de registros históricos. |
| RNF-007 | Otimizar consultas e utilizar índices adequados. |
| RNF-008 | Não realizar operações pesadas na thread principal. |
| RNF-009 | Não perder alterações durante falhas de conexão ou operações de IA. |
| RNF-010 | Permitir backup e restauração dos dados. |
| RNF-011 | Manter separação entre regras de negócio e infraestrutura. |
| RNF-012 | Implementar testes automatizados para regras críticas. |
| RNF-013 | Tratar permissões e erros de transcrição adequadamente. |
| RNF-014 | Permitir substituição do provedor de IA sem reescrever as ferramentas. |
| RNF-015 | Preservar a integridade dos dados mesmo diante de falhas ou encerramentos inesperados. |
| RNF-016 | **Persistência e longevidade:** suportar anos de uso e grande volume via identificadores estáveis, datas consistentes, separação definição × ocorrência, histórico preservado, migrações compatíveis, índices, exportação completa, backup restaurável, exclusão lógica quando necessária e consultas limitadas ao contexto solicitado. |
| RNF-017 | **Inteligência artificial:** entradas/saídas estruturadas quando necessário, validação antes de alterar registros, revisão do usuário, tratamento de erros/indisponibilidade, não mutação automática sem ação correspondente, desacoplamento total e proibição de chaves de API embutidas no código-fonte ou em texto aberto no APK. |
| RNF-018 | **Transcrição:** suporte a português brasileiro (`pt-BR`), permitir revisão e manter texto existente no Compiler; avaliar reconhecimento local vs. remoto considerando desempenho, precisão, disponibilidade e privacidade. |

### 3.5. Regras de negócio fundamentais

| ID | Regra |
|---|---|
| RN-001 | O Magic ToDo é a fonte principal das tarefas. |
| RN-002 | O Taskmaster utiliza as tarefas existentes, sem duplicá-las. |
| RN-003 | Toda ocorrência recorrente é independente. |
| RN-004 | A definição recorrente não é uma ocorrência executável. |
| RN-005 | A conclusão de uma ocorrência não afeta outras. |
| RN-006 | As subtarefas são reproduzidas em cada nova ocorrência. |
| RN-007 | Alterações futuras na definição não reescrevem o histórico. |
| RN-008 | Tarefas geradas pelo Compiler precisam ser revisadas antes de serem adicionadas. |
| RN-009 | A estimativa é uma previsão, não um prazo obrigatório. |
| RN-010 | Resultados de IA não substituem automaticamente os dados originais. |
| RN-011 | As ferramentas compartilham registros somente por integrações definidas. |
| RN-012 | O aplicativo não depende da disponibilidade de IA para consultar e gerenciar tarefas já armazenadas. |

### 3.6. Critérios de aceitação

| ID | Critério |
|---|---|
| CA-001 | Criar, editar e excluir tarefas. |
| CA-002 | Decompor tarefas e editar subtarefas. |
| CA-003 | Reordenar tarefas e utilizar filtros. |
| CA-004 | Estimar tarefas individualmente e em conjunto. |
| CA-005 | Executar tarefas pelo Taskmaster e atualizar o Magic ToDo. |
| CA-006 | Utilizar corretamente cada uma das nove ferramentas. |
| CA-007 | Enviar resultados do Compiler ao Magic ToDo. |
| CA-008 | Transcrever fala dentro do Compiler. |
| CA-009 | Criar tarefas recorrentes com subtarefas. |
| CA-010 | Gerar ocorrências sem duplicação. |
| CA-011 | Preservar a independência das ocorrências. |
| CA-012 | Atualizar futuras ocorrências sem modificar o histórico. |
| CA-013 | Executar tarefas recorrentes pelo Taskmaster. |
| CA-014 | Preservar os dados após encerramento e reinicialização. |
| CA-015 | Restaurar corretamente um backup. |
| CA-016 | Executar migrações sem perda de informações. |
| CA-017 | Manter a utilização das funções básicas quando a IA estiver indisponível. |

#### Testes especiais de recorrência (obrigatórios)

- **Teste A — Repetição normal:** uma tarefa com 4 subtarefas é repetida. A segunda ocorrência apresenta as mesmas 4 subtarefas, todas não concluídas.
- **Teste B — Independência:** concluir a primeira ocorrência não conclui a segunda.
- **Teste C — Modificação:** adicionar uma 5ª subtarefa à definição afeta as próximas ocorrências, sem modificar as anteriores.
- **Teste D — Atraso:** deixar uma ocorrência pendente até chegar a próxima data de repetição não apaga a ocorrência anterior.
- **Teste E — Persistência:** encerrar e reabrir o aplicativo não gera ocorrências duplicadas nem perde o histórico.
- **Teste F — Integração:** uma ocorrência pode ser iniciada e concluída pelo Taskmaster, com o estado atualizado no Magic ToDo.

### 3.7. Exclusões explícitas

- Não desenvolver rastreador de hábitos.
- Não desenvolver calendário independente.
- Não desenvolver sistema de anotações.
- Não desenvolver assistente geral de conversação.
- Não desenvolver integrações globais de voz.
- Não desenvolver teclado próprio.
- Não desenvolver aplicativo para desktop.
- Não desenvolver interface web.
- Não desenvolver colaboração ou compartilhamento por links hospedados.
- Não desenvolver sincronização entre dispositivos nesta versão.

---

## 4. Arquitetura

> **Contrato obrigatório do projeto:** a arquitetura não é um adendo nem apenas referência ilustrativa — é uma **diretriz fundamental obrigatória** que governa a estrutura de pacotes, a implementação de todas as funcionalidades, os testes automatizados e o critério de conclusão de cada etapa.

### 4.1. Decisão arquitetural oficial

A arquitetura oficial e única do aplicativo é:

**Clean Architecture pragmática + MVVM + UDF (Unidirectional Data Flow)**, com persistência *local-first* (Room/SQLite como fonte única de verdade).

Papel exato de cada conceito:
- **Clean Architecture (pragmática):** define a separação de responsabilidades entre camadas, o isolamento das regras de negócio no núcleo de domínio e a **direção obrigatória das dependências** (de fora para dentro).
- **MVVM (Model-View-ViewModel):** organiza a camada de apresentação separando telas declarativas (Jetpack Compose) de `ViewModel`s responsáveis por gerenciar estado de tela e encaminhar ações do usuário à camada `Application`.
- **UDF (Unidirectional Data Flow):** garante fluxo unidirecional explícito: a interface emite **eventos/intenções** para o `ViewModel` → o `ViewModel` aciona casos de uso em `Application` → o resultado persiste/atualiza o estado → um `UiState` imutável retorna para a UI via `StateFlow`.

**Restrição de padrão:** **não** adotar MVC como padrão adicional, **não** misturar padrões arquiteturais concorrentes (ex.: MVI separado ou presenters) e **não** criar arquitetura híbrida sem ADR formalmente aprovado.

### 4.2. Fronteiras obrigatórias das camadas

| Camada | Pacotes em `:app` | Responsabilidades obrigatórias | Dependências permitidas | Dependências e práticas **proibidas** |
|---|---|---|---|---|
| **App (Composition Root)** | `app/` | Ponto único de composição: `Application`, `MainActivity`, `AppContainer` (injeção manual por construtor), `NavHost` e `Routes`. Conecta implementações concretas às portas/repositórios de `domain/` e inicializa o app. | `feature/`, `application/`, `domain/`, `data/`, `core/` | Conter regras de negócio, lógica de tela extensa ou consultas SQL diretas |
| **Presentation / Feature** | `core/designsystem/`, `core/ui/`, `feature/*` | Telas Jetpack Compose, componentes visuais reutilizáveis, `ViewModel`s, `UiState` imutável, recebimento de eventos do usuário, encaminhamento de operações à camada `Application`, exibição de resultados/erros e permissões visuais (`RECORD_AUDIO`). | `application/`, `domain/model/`, `core/common/`, `core/designsystem/`, `core/ui/`, Compose/Material 3/Android UI | Acessar `data/*`, `domain/repository/*`, `domain/port/*`, `domain/service/*`, DAOs/Room/SQLite/DataStore diretamente; executar regras de negócio; implementar cálculos de recorrência ou priorização; conhecer implementações concretas de IA, transcrição (`STT`) ou persistência; importar classes internas de outra `feature/*` |
| **Application** | `application/usecase/` | Casos de uso coesos (comandos e consultas `Flow`), orquestração de operações, coordenação de fluxos entre ferramentas, coordenação de transações via contrato de `Domain` e aplicação das regras de negócio por meio dos modelos e serviços de `domain/`. | `domain/` (`model`, `service`, `repository`, `port`), `core/common/`, `kotlinx.coroutines` | Depender de Jetpack Compose, Android UI/`Context`/`View`, Room, SQL, DAOs, `data/`, `feature/` ou `app/`; concentrar regras de negócio em `ViewModel`s |
| **Domain** | `domain/model/`, `domain/service/`, `domain/repository/`, `domain/port/` | Entidades e modelos de domínio, regras de negócio e invariantes (`RN-001`..`RN-012`), serviços determinísticos (`RecurrenceScheduleCalculator`, `TaskSuggestionScorer`, `UndoRedoStack`), contratos de repositórios e portas de integração (`AiGateway`, `AiProvider`, `SpeechTranscriber`, `TransactionRunner`, `ExportWriter`, `BackupStorage`). | Apenas Kotlin stdlib, `kotlinx.coroutines`, `java.time` (desugaring) e `core/common/` | **Qualquer** dependência de Android SDK, Compose, Room, SQLite, Retrofit, OkHttp, Moshi, Firebase, provedores externos, `application/`, `data/`, `feature/` ou `app/` |
| **Data / Infrastructure** | `data/local/`, `data/repository/`, `data/ai/`, `data/speech/`, `data/export/` | Banco Room (`AppDatabase`), entidades SQLite, DAOs, `Migration`s, `UserPreferencesDataStore`, implementações concretas dos repositórios e transações (`@Transaction` / `withTransaction`), adaptadores de IA (`AiGatewayImpl`, provedores) e transcrição (`AndroidSpeechTranscriber`), integrações com APIs, exportação/importação/backup e mapeadores entidade ↔ modelo de domínio (`SystemClock`). | `domain/`, `core/common/`, Room, Moshi/OkHttp/Retrofit/Firebase AI, Android APIs (`SpeechRecognizer`, SAF, DataStore) | Compose, `ViewModel`, `feature/`, `application/` ou `app/` |

> **Observação sobre `core/common/`:** é Kotlin **puro** (`AppError`, `AppResult`, `Clock`, `DispatchersProvider`, `IdGenerator`). Não pode depender de Android SDK, Compose, Room nem das camadas `application/`, `data/`, `feature/` ou `app/`.

### 4.3. Direção obrigatória das dependências

Regras estritas de grafo acíclico direcionado (DAG):
1. `Presentation` (`feature/*`, `core/designsystem/`, `core/ui/`) **→** `Application` e modelos necessários de `Domain` (`domain/model/` apenas — nunca `domain/repository/`, `domain/port/` ou `domain/service/`).
2. `Application` **→** `Domain` (e `core/common/`).
3. `Data` **→** `Domain` (implementa contratos de `domain/repository/` e `domain/port/`).
4. `Domain` **→** *nenhuma outra camada* (apenas `core/common/` e Kotlin stdlib/`kotlinx.coroutines`/`java.time`).
5. `App` (`app/`) é o **único** ponto de composição autorizado a conectar `Presentation`, `Application`, `Domain` e `Data`.
6. **Isolamento entre Features:** nenhuma `feature.<A>` pode importar diretamente telas, `ViewModel`s ou componentes internos de `feature.<B>`.

Toda integração entre ferramentas (ex.: `Compiler → Magic ToDo`, `Chef → Magic ToDo`, `Estimator ↔ Magic ToDo`, `Taskmaster ↔ Magic ToDo`) ocorre exclusivamente por:
- **Casos de uso** em `application/usecase/` apoiados nos contratos e modelos de `domain/`;
- **Navegação** via rotas string e argumentos simples coordenados pelo `NavHost` em `app/`.

### 4.4. Organização e modularização pragmática

- **Módulo Gradle único `:app` inicialmente:** builds mais rápidos, menos boilerplate e manutenção simples para um app pessoal — nenhum módulo Gradle adicional deve ser criado sem justificativa técnica objetiva (ex.: tempo de build ou reuso entre apps).
- **Fronteiras internas explícitas:** separação por camada (`app/`, `core/`, `domain/`, `application/`, `data/`) e organização vertical por funcionalidade em `feature/*`.
- **Anti-overengineering (regra de parcimônia):** é proibido criar interfaces, classes base genéricas, *mappers* ou casos de uso artificiais apenas para aumentar a contagem de arquivos. Toda abstração criada precisa ter uma **responsabilidade clara e justificativa técnica identificável** (ex.: isolar I/O/infraestrutura, proteger invariante, desacoplar provedor plugável ou permitir teste unitário puro).

```text
com.example/                       # namespace mantido; applicationId ajustado na Etapa 1
├── app/                           # Composition Root: Application, MainActivity, AppContainer, NavHost, Routes
├── core/
│   ├── common/                    # Kotlin puro: AppError, AppResult, Clock, DispatchersProvider, IdGenerator
│   ├── designsystem/              # Tokens M3, SpicinessSlider, ConfirmDialog, Empty/ErrorState
│   └── ui/                        # AdaptiveScaffold (NavBar / NavRail), UndoSnackbar
├── domain/                        # Kotlin puro (zero Android SDK, Compose, Room, Retrofit, Firebase)
│   ├── model/                     # TaskList, TaskItem, Subtask, RecurrenceRule, ExecutionSession, ...
│   ├── port/                      # AiGateway, AiProvider, SpeechTranscriber, TransactionRunner, ExportWriter, BackupStorage
│   ├── repository/                # TaskRepository, RecurrenceRepository, SessionRepository, HistoryRepository, ...
│   └── service/                   # RecurrenceScheduleCalculator, TaskSuggestionScorer, UndoRedoStack
├── application/                   # Orquestração de comandos/consultas (zero Compose, Android UI, Room ou data/)
│   └── usecase/
│       ├── todo/                  # Observe, CRUD, Decompose, Estimate, Prioritize, Bulk, Template, Export/Import
│       ├── recurrence/            # ConvertToRecurring, Materialize, EditScope, EndRule, DeleteRule
│       ├── taskmaster/            # ObserveAvailable, SuggestNext, Start/Pause/ResumeSession, CompleteTask
│       ├── tools/                 # Formalize, Judge, Explain, Consult, TranscribeVoice, Compile, SendCompiled, Estimate, Chef
│       └── backup/                # ExportBackupUseCase, RestoreBackupUseCase
├── data/                          # Infrastructure (implementa contratos de domain/)
│   ├── local/
│   │   ├── db/                    # AppDatabase, Converters, Migrations
│   │   ├── entity/                # Entidades Room (Seção 6) + mappers entidade <-> domínio
│   │   ├── dao/                   # DAOs especializados (uso restrito a data/)
│   │   └── prefs/                 # UserPreferencesDataStore (tema, provedor ativo, última aba)
│   ├── repository/                # Implementações Room + @Transaction
│   ├── ai/                        # AiGatewayImpl, PromptTemplates, SchemaValidators, providers/
│   ├── speech/                    # AndroidSpeechTranscriber (pt-BR), adaptadores futuros
│   └── export/                    # BackupJsonCodec, MarkdownExporter, ICalExporter, TodoistCsvExporter
└── feature/                       # Presentation (Compose + ViewModel + UDF; isoladas entre si)
    ├── magictodo/                 # Tela, componentes, MagicToDoViewModel, modais de recorrência/templates
    ├── taskmaster/                # Execução guiada, timer pausável, TaskmasterViewModel
    ├── formalizer/                # Transformação, favoritos, comparação lado a lado
    ├── judge/                     # Análise emocional, sugestões de resposta, multi-turno
    ├── professor/                 # Explicações com profundidade ajustável
    ├── consultant/                # Contexto, opções, prós/contras, recomendação
    ├── estimator/                 # Estimativa isolada + picker para aplicar no Magic ToDo
    ├── compiler/                  # Brain dump + microfone interno pt-BR + tela de revisão obrigatória
    ├── chef/                      # Ingredientes/equipamentos/habilidade + envio ao Magic ToDo
    └── settings/                  # Histórico geral das ferramentas, backup/restauração, provedor de IA
```

### 4.5. Injeção de dependência (Composition Root)

- **`AppContainer` manual por construtor** em `app/` (sem Hilt/Dagger/Koin nesta versão): transparente, inicialização preguiçosa (*lazy*) por componente, conexão explícita de implementações concretas (`data/`) às portas (`domain/`) e substituição trivial por *fakes* em testes unitários e Robolectric.

### 4.6. Gerenciamento de estado (MVVM + UDF)

- **Ciclo unidirecional (UDF):** `View (Compose)` emite eventos selados (`UiEvent`/ações do `ViewModel`) → `ViewModel` aciona casos de uso em `application/usecase/` → estado retorna em `StateFlow<FeatureUiState>` imutável coletado com `collectAsStateWithLifecycle()`.
- **Fonte reativa única via `Application`:** listas de tarefas, subtarefas, ocorrências e regras recorrentes são observadas pelos `ViewModel`s exclusivamente por meio de `Flow` exposto por **casos de uso de consulta em `application/usecase/`** (ex.: `ObserveMagicToDoUseCase`, `ObserveAvailableTasksUseCase`), que delegam aos contratos de `domain/repository/` (implementados pelo Room em `data/repository/`). Fluxo obrigatório: **`Presentation → Application → Domain Repository Contract → Data Implementation → Room`**, com o retorno reativo seguindo exatamente o caminho inverso (**`Room → Data Implementation → Domain Repository Contract → Application → Presentation`**). **Nenhum `ViewModel` observa repositórios do `Domain` diretamente**; mutações refletem automaticamente em **Magic ToDo** e **Taskmaster** (`RN-001`, `RN-002`).
- **Estados selados:** operações assíncronas de IA e transcrição usam `sealed interface` (`Idle`, `Loading`/`Listening`, `Success`, `Error`), impedindo estados impossíveis e preservando sempre o texto digitado (`RNF-009`, `RN-010`).
- **Undo/Redo no Magic ToDo (`RF-001.19`):** `UndoRedoStack` em `domain/service/` (Command Pattern em memória, limite de 30 comandos reversíveis) orquestrado pelos casos de uso em `application/usecase/todo/`, sobrevivendo à rotação via `ViewModel`. Ações irreversíveis exibem diálogo de confirmação explícito.
- **Temporizador do Taskmaster (`RF-004.4`):** estado baseado em timestamps reais persistido em **`execution_sessions`** (`state`, `planned_duration_seconds`, `accumulated_elapsed_seconds`, `last_resumed_at_ms`, `paused_at_ms`, `ended_at_ms`), garantindo retomada após pausa, troca de app ou *process death*.

### 4.7. Navegação entre as 9 ferramentas

- **Coordenada exclusivamente pelo `NavHost` em `app/`** usando **rotas string estruturadas** (`Routes.kt`, `ADR-009`), sem acoplamento direto entre `feature/*` e sem adicionar plugin `kotlinx-serialization` (pois `Moshi` já está ativo).
- Em telas **Compact** (smartphones): barra de navegação principal enxuta (*Magic ToDo*, *Taskmaster*, *Compiler* e menu/folha *"Ferramentas"* com as 9 ferramentas + *Histórico/Backup/Configurações*).
- Em telas **Medium/Expanded** (tablets/foldables): `NavigationRail` ou drawer lateral fixo exibindo as 9 ferramentas.

### 4.8. Tratamento de erros

Hierarquia selada `AppError` (em `core/common/`, Kotlin puro):
- `NetworkUnavailable`, `AiTimeout`, `AiRateLimited`, `AiInvalidResponse(rawSummary)`, `AiProviderNotConfigured`, `AiSafetyRefusal`
- `SpeechPermissionDenied(permanently)`, `SpeechUnavailable`, `SpeechNoMatch`, `SpeechAudioError`
- `StorageReadError`, `StorageWriteError`, `BackupCorrupted(reason)`, `BackupVersionUnsupported(version)`
- `DatabaseConstraintError`, `EntityNotFound`

**Regra invariante:** nenhuma falha de IA, rede, parse ou STT apaga texto digitado ou altera silenciosamente registros do Room (`RNF-009`, `RN-010`, `RN-012`).

### 4.9. Arquitetura verificável automaticamente (Konsist e alternativa ArchUnit)

Para que a arquitetura seja um **contrato executado**, e não apenas texto, as fronteiras entre pacotes devem ser verificadas automaticamente pela suíte `./gradlew :app:testDebugUnitTest` desde a **Etapa 1** (`ADR-012`).

#### Avaliação técnica de compatibilidade com o projeto real

Versões verificadas diretamente em `gradle/libs.versions.toml`, `app/build.gradle.kts` e `gradle/wrapper/gradle-wrapper.properties`:
- **Kotlin:** `2.4.21`
- **JUnit:** `4.13.2`
- **Gradle Wrapper:** `9.3.1` (runtime do Gradle 9 exige **JDK 17+**)
- **Android `compileOptions`:** `JavaVersion.VERSION_11` (bytecode Android compilado em Java 11; **distinto** do JDK de runtime que executa Gradle/testes JVM)
- **AGP:** `9.1.1`

| Ferramenta | Compatibilidade Kotlin `2.4.21` | Compatibilidade JUnit `4.13.2` | Requisito Java (runtime) | Tipo de análise | Recomendação e trade-offs |
|---|---|---|---|---|---|
| **Konsist** (`com.lemonappdev:konsist`) | **Compatível:** parser embutido (`kotlin-compiler-embeddable`); matriz oficial cobre Kotlin `2.3.x` e `2.4.x` (`1.0.0-beta.1` inclusive empacota `2.4.21`) | **Suporte nativo** a JUnit 4 (`@Test` padrão) | `0.17.3` (estável): **Java 11+**; `0.18.1` (estável) e `1.0.0-beta.1` (beta): **Java 17+** | **Código-fonte (AST/PSI Kotlin)** | **Ferramenta primária recomendada:** excelente legibilidade para idiomatismos Kotlin (`object`, *top-level functions*, extensões, Compose), valida imports/pacotes/nomenclatura/anotações/visibilidade sem esperar geração de bytecode. Na Etapa 1, preferir **`0.18.1` estável** (JDK 17+ do Gradle 9.3.1) ou **`0.17.3`** se houver restrição a Java 11; evitar versão `beta` (`1.0.0-beta.1`) em produção enquanto não estabilizar. |
| **ArchUnit** (`com.tngtech.archunit:archunit` + `archunit-junit4` `1.5.1`) | **Compatível** (independe do compilador Kotlin) | **Suporte nativo** via `ArchUnitRunner` (`archunit-junit4`) | **Java 11+** (suporta bytecode Java 11 e superiores) | **Bytecode JVM compilado (ASM)** | **Alternativa/fallback oficial:** não depende de `kotlin-compiler-embeddable` nem de versão beta e valida dependências efetivamente resolvidas no bytecode. Trade-off: menos ergonômico para regras de código-fonte Kotlin (funções *top-level*, *typealias*, imports sem uso e nomes *mangled*). |

#### Limitação conhecida e mitigação honesta
Nenhuma ferramenta estática detecta 100% de **regras de negócio disfarçadas** dentro de um `ViewModel` quando escritas apenas com stdlib Kotlin pura. Portanto, a proteção combina:
1. **Testes automatizados (`ARQ-001`..`ARQ-012`)** bloqueando qualquer violação estrutural de camada, pacote, import, ciclos de dependência, isolamento entre Features, localização de `*UseCase` / `*Dao` / `*RepositoryImpl` / `*ViewModel` e exposição mutável de `MutableStateFlow`.
2. **Revisão técnica obrigatória por etapa** garantindo que cálculos de domínio, invariantes de recorrência e priorização residam exclusivamente em `domain/service/` e `application/usecase/` (e nunca dentro de `ViewModel`s).

#### Regras arquiteturais automatizáveis (identificadores `ARQ-*`)

| ID | Regra obrigatória | Verificação automatizada (`ArchitectureTest`) |
|---|---|---|
| **ARQ-001** | `domain/` é Kotlin puro | Nenhum arquivo em `..domain..` importa `android..`, `androidx..`, `com.google.firebase..`, `retrofit2..`, `okhttp3..`, `com.squareup.moshi..`, `..data..`, `..application..`, `..feature..` ou `..app..` |
| **ARQ-002** | `application/` não depende de UI nem infraestrutura | Nenhum arquivo em `..application..` importa `androidx.compose..`, `android..`, `androidx.room..`, `..data..`, `..feature..` ou `..app..` |
| **ARQ-003** | `Presentation`/`Feature` depende **somente** de dependências permitidas (allowlist + denylist) | Em `..feature..`, `..core.designsystem..` e `..core.ui..`: **proibir** `..data..`, `..domain.repository..`, `..domain.port..`, `..domain.service..`, `androidx.room..`, `androidx.datastore..`, `retrofit2..`, `okhttp3..`, `com.google.firebase..`, `android.speech..` e impls concretas de IA/transcrição; **verificar explicitamente a allowlist** de imports internos/externos: apenas `..application..`, `..domain.model..`, `..core.common..`, `..core.designsystem..`, `..core.ui..`, Kotlin stdlib, `kotlinx.coroutines`, Compose/Material 3 e Android UI permitida |
| **ARQ-004** | `Data` depende apenas de `Domain` e `core/common` | Nenhum arquivo em `..data..` importa `androidx.compose..`, `androidx.lifecycle.ViewModel`, `..feature..`, `..application..` ou `..app..` |
| **ARQ-005** | Isolamento total entre `Features` | Nenhum arquivo em `..feature.<X>..` importa qualquer classe de `..feature.<Y>..` (`X != Y`) |
| **ARQ-006** | DAOs restritos à camada `Data` | Interfaces/classes `@Dao` ou `*Dao` residem exclusivamente em `..data.local.dao..` e só são referenciadas por `..data.local.db..` e `..data.repository..` |
| **ARQ-007** | Casos de uso restritos a `Application` | Classes `*UseCase` residem exclusivamente em `..application.usecase..` e não importam Compose, Android UI ou `..data..` |
| **ARQ-008** | Convenção MVVM + UDF nos `ViewModel`s | Classes `*ViewModel` residem em `..feature..`, estendem `ViewModel`, não expõem `MutableStateFlow` público, **têm dependências internas restritas (allowlist) a `..application.usecase..`, `..domain.model..` e `..core.common..`** (impedindo `..data..`, `..domain.repository..`, `..domain.port..`, `..domain.service..` e DAOs) e não concentram regras de negócio ou casos de uso (verificado em conjunto com revisão técnica) |
| **ARQ-009** | `core/common/` é Kotlin puro | Nenhum arquivo em `..core.common..` importa `android..`, `androidx..`, `..domain..`, `..application..`, `..data..`, `..feature..` ou `..app..` |
| **ARQ-010** | `app/` é o único Composition Root | Somente classes em `..app..` podem combinar imports de `..feature..`, `..application..`, `..domain..` e `..data..` ou instanciar implementações concretas de infraestrutura |
| **ARQ-011** | Implementações de repositório e portas pertencem a `Data` | Classes `*RepositoryImpl` (ou qualquer implementação concreta de interfaces em `..domain.repository..`) residem exclusivamente em `..data.repository..`; adaptadores concretos de `..domain.port..` residem em `..data.ai..`, `..data.speech..`, `..data.export..` ou `..data.repository..` (`RoomTransactionRunner`) |
| **ARQ-012** | Grafo de dependências acíclico (DAG) | Ausência de ciclos de importação entre pacotes de camada (`app`, `feature`, `application`, `domain`, `data`, `core.common`) e entre subpacotes de `feature/*` |

#### Organização e execução de `ArchitectureTest`

- **Localização:** `app/src/test/java/com/example/architecture/ArchitectureTest.kt` (em módulo Gradle único `:app`, usando escopo de código-fonte de produção via `Konsist.scopeFromProduction()`).
- **Framework de execução:** JUnit 4 padrão (`testImplementation`, sem emulador ou `androidTest/`).
- **Comando único:** `./gradlew :app:testDebugUnitTest` (executado junto à suíte unitária e Robolectric).
- **Critério de aprovação:** cada regra `ARQ-001`..`ARQ-012` corresponde a um método `@Test` dedicado (Seção 12.2), com **zero violações** permitidas. Qualquer falha bloqueia o encerramento da etapa correspondente.
- **Fallback oficial:** caso o `Konsist` apresente incompatibilidade de parser/JDK na Etapa 1, os mesmos 12 contratos são implementados com `ArchUnit` (`archunit-junit4 1.5.1`) no mesmo pacote `com.example.architecture`.

### 4.10. Bibliotecas complementares avaliadas (justificativa técnica)

> **Lembrete:** nenhuma dependência foi adicionada ou descomentada nesta execução documental.

| Biblioteca | Situação no template | Recomendação | Justificativa técnica |
|---|---|---|---|
| `androidx.navigation:navigation-compose` (`2.8.9`) | Comentada em `app/build.gradle.kts` | **Habilitar na Etapa 1** | Backstack nativo e navegação entre as 9 ferramentas coordenada por `app/` (`Routes.kt`, `ADR-009`) |
| `androidx.datastore:datastore-preferences` (`1.1.7`) | Comentada em `app/build.gradle.kts` | **Habilitar na Etapa 1** | Persistência assíncrona leve de preferências em `data/local/prefs/` fora do SQLite relacional |
| `Moshi` (`1.15.2` + `ksp`) | **Já ativa** no template | **Manter (decisão consolidada — ADR-009)** | Já configurada com KSP para JSON de IA, payload de `tool_history` e backup JSON; evita segunda biblioteca de serialização |
| `androidx.room:room-testing` (`2.7.0`) | Não listada | **Adicionar na Etapa 1** | Obrigatória para `MigrationTestHelper` validar migrações SQLite reais (`RNF-005`, `CA-016`) |
| `com.lemonappdev:konsist` (`0.18.1` estável; ou `0.17.3` se Java 11) | Não listada (`testImplementation`) | **Adicionar na Etapa 1 (`ADR-012`)** | Verificação automatizada das fronteiras arquiteturais (`ARQ-001`..`ARQ-012`) com JUnit 4; fallback oficial: `archunit-junit4` (`1.5.1`) |
| `androidx.paging:paging-runtime` / `paging-compose` | Não listada | **Avaliar apenas na Etapa 6 (opcional)** | Útil se o histórico (`tool_history` / ocorrências concluídas) crescer a milhares de linhas; para listas ativas, `LIMIT/OFFSET` + índices já bastam |
| `androidx.work:work-runtime-ktx` | Não listada | **Opcional (não obrigatória)** | Materialização sob demanda ao abrir/retomar o app já garante corretude e idempotência (`RF-010.7`). Só adicionar se houver requisito futuro de notificações/lembretes em background |
| *Core library desugaring* (`java.time`) | Não listada | **Habilitar na Etapa 1** | Como `minSdk = 24`, dá acesso seguro a `LocalDate`, `LocalTime`, `ZoneId` e `YearMonth` em `domain/` sem biblioteca extra |
| `com.squareup.okhttp3:mockwebserver` | Não listada (`testImplementation`) | **Adicionar na Etapa 3** | Testar timeouts, HTTP 429/500 e JSON malformado nos adaptadores de IA sem rede real |
| `app.cash.turbine:turbine` | Não listada (`testImplementation`) | **Opcional na Etapa 1** | Facilita asserções determinísticas sobre `Flow` / `StateFlow` nos testes unitários |
| `sh.calvin.reorderable:reorderable` (ou `pointerInput` nativo) | Não listada | **Avaliar na Etapa 2** | Drag-and-drop acessível e suave em `LazyColumn` para `RF-001.7`; implementação nativa Compose evita dependência externa se simples o bastante |

---

## 5. Diagramas

Todos os diagramas abaixo representam fielmente a arquitetura, entidades e fluxos propostos para este projeto.

> **Distinção entre dependência de código e interação funcional:** os **Diagramas 5.2 e 5.3** representam **dependências arquiteturais de código-fonte** (direção permitida de imports/pacotes em `:app`). Já os **Diagramas 5.1, 5.4 e 5.7.x** representam **interações funcionais, fluxos de execução e navegação do usuário** entre ferramentas — nunca autorização para imports diretos entre `feature/*` ou acessos diretos de UI à camada `data/`.

### 5.1. Diagrama de contexto do sistema

```mermaid
flowchart LR
    User(["Usuário Pessoal\n(Uso individual, Android)"])

    subgraph App["Aplicativo Android Nativo\n(Kotlin + Jetpack Compose)"]
        Core["9 Ferramentas Goblin Tools\n+ Recorrência com Subtarefas\n+ Transcrição interna no Compiler"]
        LocalDB[("Room / SQLite Local\n(Fonte de verdade)")]
    end

    AiProviders["Provedores de IA Remotos/Locais\n(Gemini / Firebase AI Logic /\nOpenAI-compat / Ollama)"]
    AndroidSpeech["Serviço de Voz Android\n(SpeechRecognizer pt-BR /\non-device ou nuvem do SO)"]
    SAF["Armazenamento / Apps Externos\n(SAF: JSON, .md, .ics, CSV,\nIntent.ACTION_SEND)"]

    User <-->|"Interage com tarefas,\ntextos, voz e timer"| Core
    Core <-->|"Leitura e escrita\ntransacional local"| LocalDB
    Core -->|"Prompts estruturados\n(sob demanda, opcional)"| AiProviders
    AiProviders -->|"JSON validado\n(revisado pelo usuário)"| Core
    Core -->|"Áudio do microfone\n(somente dentro do Compiler)"| AndroidSpeech
    AndroidSpeech -->|"Texto transcrito pt-BR"| Core
    Core <-->|"Exportar / Importar /\nBackup / Restaurar"| SAF
```

### 5.2. Diagrama de arquitetura em camadas e direção das dependências

```mermaid
flowchart TB
    subgraph AppRoot["App — Composition Root (app/)"]
        Composition["Application · MainActivity · AppContainer · NavHost / Routes"]
    end

    subgraph Presentation["Presentation Layer (core/designsystem/, core/ui/, feature/*)"]
        Screens["9 Telas das Ferramentas\n+ Configurações / Histórico"]
        ViewModels["ViewModels (MVVM)\nStateFlow UiState imutável"]
        Screens -->|"Eventos UI (UDF)"| ViewModels
        ViewModels -->|"UiState imutável (UDF)"| Screens
    end

    subgraph Application["Application Layer (application/usecase/)"]
        UC_Todo["todo/\n(CRUD, Decompose, Estimate, Bulk, Template, Export)"]
        UC_Rec["recurrence/\n(Convert, Materialize, EditScope, End, Delete)"]
        UC_Task["taskmaster/\n(SuggestNext, SessionLifecycle, Complete)"]
        UC_Tools["tools/\n(Formalize, Judge, Explain, Consult,\nCompile, Estimate, Chef)"]
        UC_Data["backup/\n(ExportBackup, RestoreBackup)"]
    end

    subgraph Domain["Domain Layer (domain/ — Kotlin puro, zero dependências externas)"]
        Models["model/\n(TaskItem, Subtask, RecurrenceRule,\nExecutionSession, TaskTemplate, ...)"]
        Services["service/\n(RecurrenceScheduleCalculator,\nTaskSuggestionScorer, UndoRedoStack)"]
        Ports["repository/ e port/\n(Contratos de Repositório,\nAiGateway, AiProvider, SpeechTranscriber,\nExportWriter, BackupStorage)"]
    end

    subgraph Data["Data / Infrastructure Layer (data/)"]
        RoomDB[("local/db + entity + dao\n(Room / SQLite + WAL + FKs)")]
        Prefs["local/prefs\n(DataStore Preferences)"]
        Repos["repository/\n(Implementações Room + @Transaction)"]
        AiAdapters["ai/\n(AiGatewayImpl + Providers + Validators)"]
        SttAdapter["speech/\n(AndroidSpeechTranscriber pt-BR)"]
        Codecs["export/\n(JSON, Markdown, iCal, CSV)"]
    end

    Composition --> Presentation
    Composition --> Application
    Composition --> Data
    Composition --> Domain

    ViewModels --> Application
    ViewModels -->|"modelos imutáveis"| Models
    Application --> Domain
    Repos --> RoomDB
    Data -.->|"implementa contratos"| Ports
```

> **Invariante visual:** `Domain` não possui setas saindo para `Application`, `Presentation`, `Data` ou `App`; `Presentation` nunca aponta para `Data`; e `App` é o único nó conectado às quatro camadas.

### 5.3. Diagrama de componentes / módulos internos em `:app` (Features isoladas)

```mermaid
flowchart TB
    AppRoot["app/ (Composition Root)\nMainActivity · Application · AppContainer · NavHost · Routes"]

    subgraph Core["core/"]
        Common["common/ (Kotlin puro)\nAppError · AppResult · Clock · Dispatchers · UUID"]
        Design["designsystem/ e ui/\nTheme · SpicinessSlider · AdaptiveScaffold"]
    end

    subgraph Features["feature/ (Presentation — isoladas entre si, sem imports cruzados)"]
        F1["magictodo/"]
        F2["taskmaster/"]
        F3["formalizer/"]
        F4["judge/"]
        F5["professor/"]
        F6["consultant/"]
        F7["estimator/"]
        F8["compiler/"]
        F9["chef/"]
        F10["settings/"]
    end

    subgraph AppLayer["application/ (Application)"]
        UseCases["usecase/\ntodo · recurrence · taskmaster · tools · backup"]
    end

    subgraph DomainPkg["domain/ (Domain — Kotlin puro)"]
        DModel["model/ · service/ · repository/ · port/"]
    end

    subgraph DataPkg["data/ (Infrastructure)"]
        DRoom["local/ (db · entity · dao · prefs)"]
        DRepo["repository/"]
        DAi["ai/ (AiGatewayImpl · validators · providers)"]
        DStt["speech/ (AndroidSpeechTranscriber pt-BR)"]
        DExp["export/ (JSON · MD · ICS · CSV)"]
    end

    AppRoot --> Features
    AppRoot --> AppLayer
    AppRoot --> DataPkg
    AppRoot --> DomainPkg
    Features --> Design
    Features --> AppLayer
    Features --> DModel
    Features --> Common
    AppLayer --> DModel
    AppLayer --> Common
    DRepo --> DRoom
    DataPkg -.->|"implementa contratos"| DModel
    DataPkg --> Common
    DModel --> Common
```

> **Isolamento entre Features (`ARQ-005`):** não há arestas entre `F1..F10`. Qualquer comunicação entre ferramentas (ex.: `Compiler → Magic ToDo`, `Chef → Magic ToDo`, `Estimator ↔ Magic ToDo`, `Taskmaster ↔ Magic ToDo`) passa pelos casos de uso em `application/usecase/` + modelos/contratos em `domain/` e pela navegação coordenada por `app/` (`NavHost` + `Routes`).

### 5.4. Diagrama de casos de uso

```mermaid
flowchart LR
    U(("Usuário"))

    subgraph MagicToDo["Magic ToDo & Recorrência"]
        UC1(["Gerenciar listas/abas"])
        UC2(["CRUD tarefas e subtarefas"])
        UC3(["Decompor com IA (Spiciness)"])
        UC4(["Categorizar, filtrar e reordenar"])
        UC5(["Estimar e priorizar com IA"])
        UC6(["Desfazer/Refazer e ações em lote"])
        UC7(["Usar templates e exportar/importar"])
        UC8(["Configurar tarefa recorrente\ncom subtarefas"])
        UC9(["Editar/excluir ocorrência ou série"])
        UC10(["Consultar histórico concluído"])
    end

    subgraph Execution["Taskmaster"]
        UC11(["Selecionar lista e tarefa"])
        UC12(["Receber sugestão de próxima tarefa"])
        UC13(["Executar com timer pausável"])
        UC14(["Decompor tarefa em dificuldade"])
        UC15(["Concluir tarefa/ocorrência"])
    end

    subgraph AiTools["Ferramentas de IA e Voz"]
        UC16(["Formalizer: transformar e comparar tons"])
        UC17(["Judge: analisar emoção e sugerir resposta"])
        UC18(["Professor: explicar com profundidade"])
        UC19(["Consultant: prós/contras e recomendação"])
        UC20(["Estimator: estimar e aplicar no Magic ToDo"])
        UC21(["Compiler: transcrever voz pt-BR"])
        UC22(["Compiler: compilar, revisar e enviar"])
        UC23(["Chef: gerar receita e enviar"])
    end

    subgraph DataOps["Dados e Segurança"]
        UC24(["Fazer backup e restaurar"])
        UC25(["Gerenciar provedor de IA e histórico"])
    end

    U --> UC1 & UC2 & UC3 & UC4 & UC5 & UC6 & UC7 & UC8 & UC9 & UC10
    U --> UC11 & UC12 & UC13 & UC14 & UC15
    U --> UC16 & UC17 & UC18 & UC19 & UC20 & UC21 & UC22 & UC23
    U --> UC24 & UC25

    UC15 -.->|"atualiza"| UC2
    UC21 -.->|"preenche texto revisável"| UC22
    UC22 -.->|"cria tarefas"| UC2
    UC23 -.->|"cria tarefa/etapas"| UC2
    UC20 -.->|"atualiza estimativa"| UC5
    UC8 -.->|"materializa ocorrências"| UC2
```

### 5.5. Diagrama de classes (núcleo de domínio e contratos)

```mermaid
classDiagram
    class TaskList {
        +String id
        +String name
        +Int sortOrder
        +Boolean isArchived
        +Long createdAtEpochMs
        +Long updatedAtEpochMs
    }

    class TaskItem {
        +String id
        +String taskListId
        +String title
        +String? notes
        +String? categoryEmoji
        +String? categoryLabel
        +Int? estimateMinutes
        +Priority priority
        +LocalDate? dueDate
        +LocalTime? dueTime
        +TaskStatus status
        +Int sortOrder
        +String? recurrenceRuleId
        +LocalDate? occurrenceDate
        +Int? occurrenceIndex
        +Int? sourceRuleRevision
        +Boolean isDetachedOverride
        +List~Subtask~ subtasks
        +Boolean isOverdue(LocalDate today)
    }

    class Subtask {
        +String id
        +String taskId
        +String? parentSubtaskId
        +String title
        +Int? estimateMinutes
        +Boolean isCompleted
        +Int sortOrder
    }

    class RecurrenceRule {
        +String id
        +String taskListId
        +String templateTitle
        +String? templateNotes
        +String? templateCategoryEmoji
        +String? templateCategoryLabel
        +Priority templatePriority
        +Int? templateEstimateMinutes
        +RecurrenceFrequency frequency
        +Int intervalValue
        +Int daysOfWeekMask
        +Int? dayOfMonth
        +LocalDate startDate
        +LocalDate? endDate
        +Int? maxOccurrences
        +String timezoneId
        +LocalTime? dueTimeLocal
        +Int revision
        +Boolean isActive
        +Int generatedCount
        +LocalDate? scheduledCursorDate
        +LocalDate? lastGeneratedDate
        +LocalDate? catchupSkippedThroughDate
        +String? previousRuleId
        +String? replacedByRuleId
        +List~TemplateSubtask~ templateSubtasks
    }

    class TemplateSubtask {
        +String id
        +String ruleId
        +String? parentTemplateSubtaskId
        +String title
        +Int? estimateMinutes
        +Int sortOrder
    }

    class ExecutionSession {
        +String id
        +String? taskId
        +String? subtaskId
        +String taskTitleSnapshot
        +String taskListNameSnapshot
        +String? subtaskTitleSnapshot
        +LocalDate? occurrenceDateSnapshot
        +SessionState state
        +Int? estimatedMinutesSnapshot
        +Int plannedDurationSeconds
        +Int accumulatedElapsedSeconds
        +Long startedAtEpochMs
        +Long? lastResumedAtEpochMs
        +Long? pausedAtEpochMs
        +Long? endedAtEpochMs
        +Int currentElapsedSeconds(Long nowMs)
    }

    class TaskTemplate {
        +String id
        +String name
        +TemplateType templateType
        +Boolean isBuiltin
        +List~TaskTemplateItem~ items
    }

    class CustomTone {
        +String id
        +String name
        +String styleInstruction
        +Boolean isBuiltin
        +Boolean isFavorite
    }

    class ToolHistoryEntry {
        +String id
        +ToolType toolType
        +String? parentEntryId
        +String inputPayloadJson
        +String outputPayloadJson
        +String? providerId
        +String? modelId
        +Long createdAtEpochMs
    }

    class RecurrenceScheduleCalculator {
        +computeScheduledOccurrences(rule, fromInclusive, toInclusive) List~ScheduledOccurrence~
        +nextDateAfter(rule, fromDate) LocalDate?
    }

    class TaskSuggestionScorer {
        +rank(tasks, nowDateTime, context) List~ScoredTask~
    }

    class UndoRedoStack {
        -ArrayDeque~ReversibleCommand~ undoStack
        -ArrayDeque~ReversibleCommand~ redoStack
        +execute(command)
        +undo()
        +redo()
    }

    class AiGateway {
        <<interface>>
        +breakdownTask(title, spiciness) AppResult~List~String~~
        +estimateDuration(title, spiciness) AppResult~Int~
        +categorizeTask(title) AppResult~CategorySuggestion~
        +prioritizeTasks(tasks) AppResult~List~PrioritySuggestion~~
        +formalize(text, tone, spiciness) AppResult~String~
        +judge(message, history) AppResult~JudgeAnalysis~
        +explain(topic, depth) AppResult~ProfessorExplanation~
        +consult(situation, context) AppResult~ConsultantAdvice~
        +compile(brainDump) AppResult~List~CompiledTaskDraft~~
        +generateRecipe(input) AppResult~RecipeDraft~
    }

    class AiProvider {
        <<interface>>
        +String providerId
        +completeStructured(request) AppResult~RawJsonResponse~
    }

    class SpeechTranscriber {
        <<interface>>
        +Flow~TranscriptionEvent~ events
        +startListening(localeTag, preferOffline)
        +stopListening()
        +cancel()
    }

    class ExportWriter {
        <<interface>>
        +export(lists, format) AppResult~ExportPayload~
    }

    class BackupStorage {
        <<interface>>
        +writeBackup(envelope) AppResult~Unit~
        +readBackup(uri) AppResult~BackupEnvelope~
    }

    TaskList "1" --> "*" TaskItem : contém
    TaskItem "1" *-- "*" Subtask : possui
    TaskItem "0..1" --> "*" ExecutionSession : executada em
    RecurrenceRule "1" *-- "*" TemplateSubtask : define
    RecurrenceRule "0..1" --> "*" TaskItem : origina ocorrências
    RecurrenceScheduleCalculator ..> RecurrenceRule : calcula datas/índices
    TaskSuggestionScorer ..> TaskItem : avalia
    AiGateway <|.. AiGatewayImpl
    AiGatewayImpl --> AiProvider : delega
    UndoRedoStack ..> TaskItem : reverte comandos
```

### 5.6. Diagrama entidade-relacionamento (DER)

```mermaid
erDiagram
    TASK_LISTS ||--o{ TASKS : "contém (RESTRICT)"
    TASK_LISTS ||--o{ RECURRENCE_RULES : "hospeda definição (RESTRICT)"
    TASKS ||--o{ SUBTASKS : "possui árvore"
    SUBTASKS ||--o{ SUBTASKS : "FK composta (parent_subtask_id, task_id)"
    RECURRENCE_RULES ||--o{ RECURRENCE_TEMPLATE_SUBTASKS : "define molde"
    RECURRENCE_RULES |o--o| RECURRENCE_RULES : "substituída por agendamento (SET NULL)"
    RECURRENCE_TEMPLATE_SUBTASKS ||--o{ RECURRENCE_TEMPLATE_SUBTASKS : "FK composta (parent, rule_id)"
    RECURRENCE_RULES ||--o{ TASKS : "origina ocorrências (SET NULL)"
    TASKS |o--o{ EXECUTION_SESSIONS : "registra sessões (SET NULL)"
    SUBTASKS |o--o{ EXECUTION_SESSIONS : "foco opcional (SET NULL)"
    TASK_TEMPLATES ||--o{ TASK_TEMPLATE_ITEMS : "contém itens"
    TASK_TEMPLATE_ITEMS ||--o{ TASK_TEMPLATE_ITEMS : "FK composta (parent, template_id)"
    TOOL_HISTORY ||--o{ TOOL_HISTORY : "encadeia Judge (SET NULL)"

    TASK_LISTS {
        text id PK
        text name
        int sort_order
        int is_archived
        int created_at_ms
        int updated_at_ms
    }

    TASKS {
        text id PK
        text task_list_id FK
        text title
        text notes
        text category_emoji
        text category_label
        int estimate_minutes
        text priority
        text due_date "prazo civil editável"
        text due_time
        text status "ACTIVE/COMPLETED/SKIPPED/DELETED"
        int sort_order
        text recurrence_rule_id FK "NULL se avulsa"
        text rule_snapshot_title "preservado após SET NULL"
        text occurrence_date "identidade imutável na série"
        int occurrence_index "ordinal lógico 1..N"
        int source_rule_revision
        int is_detached_override
        int completed_at_ms
        int skipped_at_ms
        int deleted_at_ms
        int created_at_ms
        int updated_at_ms
    }

    SUBTASKS {
        text id PK
        text task_id FK
        text parent_subtask_id FK "NULL se raiz"
        text title
        int estimate_minutes
        int is_completed
        int completed_at_ms
        int sort_order
        int created_at_ms
        int updated_at_ms
    }

    RECURRENCE_RULES {
        text id PK
        text task_list_id FK
        text template_title
        text template_notes
        text template_category_emoji
        text template_category_label
        text template_priority
        int template_estimate_minutes
        text frequency
        int interval_value
        int days_of_week_mask
        int day_of_month
        text start_date
        text end_date
        int max_occurrences "comparado com occurrence_index"
        text timezone_id
        text due_time_local
        int revision
        int is_active
        int generated_count "linhas materializadas nesta regra"
        text scheduled_cursor_date "última data avaliada nesta regra"
        text last_generated_date "última data materializada nesta regra"
        text catchup_skipped_through_date "lacuna de catch-up se houver"
        text previous_rule_id FK "série anterior se houve troca de agendamento"
        text replaced_by_rule_id FK "nova série substituta (SET NULL)"
        int ended_at_ms
        int created_at_ms
        int updated_at_ms
    }

    RECURRENCE_TEMPLATE_SUBTASKS {
        text id PK
        text rule_id FK
        text parent_template_subtask_id FK "NULL se raiz"
        text title
        int estimate_minutes
        int sort_order
        int created_at_ms
        int updated_at_ms
    }

    EXECUTION_SESSIONS {
        text id PK
        text task_id FK "SET NULL preserva histórico"
        text subtask_id FK "SET NULL preserva histórico"
        text task_title_snapshot
        text task_list_name_snapshot
        text subtask_title_snapshot
        text occurrence_date_snapshot
        text state "RUNNING/PAUSED/COMPLETED/INTERRUPTED/ABANDONED"
        int estimated_minutes_snapshot
        int planned_duration_seconds
        int accumulated_elapsed_seconds
        int started_at_ms
        int last_resumed_at_ms
        int paused_at_ms
        int ended_at_ms
    }

    TASK_TEMPLATES {
        text id PK
        text name
        text template_type "TASK ou LIST"
        int is_builtin
        text category_emoji
        text default_priority
        int default_estimate_minutes
        int created_at_ms
        int updated_at_ms
    }

    TASK_TEMPLATE_ITEMS {
        text id PK
        text template_id FK
        text parent_item_id FK
        text title
        int estimate_minutes
        int sort_order
    }

    CUSTOM_TONES {
        text id PK
        text name
        text style_instruction
        text examples_json
        int is_builtin
        int is_favorite
        int sort_order
        int created_at_ms
        int updated_at_ms
    }

    TOOL_HISTORY {
        text id PK
        text tool_type
        text parent_entry_id FK "usado no Judge multi-turno"
        text input_payload_json
        text output_payload_json
        text settings_json
        text provider_id
        text model_id
        int is_pinned
        int created_at_ms
    }

    APP_METADATA {
        text key PK
        text value
        int updated_at_ms
    }
```

### 5.7. Diagramas de sequência

#### 5.7.1. Criação, consulta, alteração e decomposição de tarefas (Magic ToDo)

```mermaid
sequenceDiagram
    actor User as Usuário
    participant UI as MagicToDoScreen
    participant VM as MagicToDoViewModel
    participant ObsUC as ObserveMagicToDoUseCase (Application)
    participant CreateUC as CreateTaskUseCase (Application)
    participant UpdateUC as UpdateTaskUseCase (Application)
    participant DecompUC as DecomposeTaskUseCase (Application)
    participant AI as AiGateway (Domain Port)
    participant TRepo as TaskRepository (Domain)
    participant Data as TaskRepositoryImpl / Room (Data)

    VM->>ObsUC: invoke(listId)
    ObsUC->>TRepo: observeListsAndTasks(listId)
    TRepo->>Data: delega implementação concreta
    Data-->>TRepo: Flow<MagicToDoData>
    TRepo-->>ObsUC: Flow<MagicToDoData>
    ObsUC-->>VM: Flow<MagicToDoData>
    VM-->>UI: StateFlow<MagicToDoUiState>

    User->>UI: Cria tarefa "Organizar mudança" e ajusta Spiciness = 4
    UI->>VM: onCreateTask(listId, title)
    VM->>CreateUC: invoke(listId, title)
    CreateUC->>TRepo: insertTask(task)
    TRepo->>Data: insertTask(task) [Dispatchers.IO]
    Data-->>TRepo: Flow emite lista atualizada
    TRepo-->>ObsUC: Flow atualizado
    ObsUC-->>VM: Flow atualizado
    VM-->>UI: UiState atualizado
    UI-->>User: Exibe tarefa imediatamente (funciona offline)

    User->>UI: Edita título, notas, categoria ou prazo da tarefa
    UI->>VM: onUpdateTask(taskUpdate)
    VM->>UpdateUC: invoke(taskUpdate)
    UpdateUC->>TRepo: updateTask(taskUpdate)
    TRepo->>Data: updateTask(taskUpdate) [Dispatchers.IO]
    Data-->>TRepo: Flow emite tarefa atualizada
    TRepo-->>ObsUC: Flow atualizado
    ObsUC-->>VM: Flow atualizado
    VM-->>UI: UiState atualizado

    User->>UI: Toca em "Decompor com IA" (varinha)
    UI->>VM: onDecomposeTask(taskId, spiciness = 4)
    VM->>DecompUC: invoke(taskId, spiciness = 4)
    DecompUC->>AI: breakdownTask(title, existingSubtasks, spiciness = 4)
    alt Resposta válida da IA
        AI-->>DecompUC: AppResult.Success(List<SubtaskDraft>)
        DecompUC->>DecompUC: Valida não-vazio, limites e sanitiza strings
        DecompUC->>TRepo: insertSubtasks(taskId, drafts)
        TRepo->>Data: @Transaction Room (subtasks)
        Data-->>TRepo: Flow atualiza hierarquia
        TRepo-->>ObsUC: Flow atualizado
        ObsUC-->>VM: Flow atualizado
        VM-->>UI: UiState atualizado
        UI-->>User: Exibe subtarefas (com Undo disponível)
    else Falha de rede / JSON inválido / timeout
        AI-->>DecompUC: AppResult.Failure(AppError)
        DecompUC-->>VM: AppResult.Failure(AppError)
        VM-->>UI: Error state preservando tarefa original
        UI-->>User: Exibe Snackbar/banner amigável sem perder dados
    end
```

#### 5.7.2. Transcrição de voz e processamento do Compiler

```mermaid
sequenceDiagram
    actor User as Usuário
    participant UI as CompilerScreen
    participant Perm as ActivityResultLauncher
    participant VM as CompilerViewModel
    participant VoiceUC as TranscribeVoiceUseCase (Application)
    participant CompileUC as CompileBrainDumpUseCase (Application)
    participant SendUC as SendCompiledTasksUseCase (Application)
    participant STT as SpeechTranscriber (Domain Port)
    participant STTImpl as AndroidSpeechTranscriber (Data)
    participant AI as AiGateway (Domain Port)
    participant TRepo as TaskRepository (Domain)
    participant Data as TaskRepositoryImpl / Room (Data)

    User->>UI: Digita texto inicial "Comprar leite." e toca no Microfone
    UI->>Perm: Verifica/solicita RECORD_AUDIO
    alt Permissão concedida
        Perm-->>UI: Granted
        UI->>VM: onStartVoiceCapture(currentText = "Comprar leite.")
        VM->>VM: Salva baseTextSnapshot = "Comprar leite."
        VM->>VoiceUC: startListening(locale = "pt-BR")
        VoiceUC->>STT: startListening(locale = "pt-BR")
        STT->>STTImpl: delega ao SpeechRecognizer Android
        STTImpl-->>STT: TranscriptionEvent.Partial("preciso pagar")
        STT-->>VoiceUC: Partial
        VoiceUC-->>VM: Flow<TranscriptionEvent>
        VM-->>UI: Preview parcial sem sobrescrever baseTextSnapshot
        alt Usuário cancela
            User->>UI: Toca em "Cancelar"
            UI->>VM: onCancelVoiceCapture()
            VM->>VoiceUC: cancel()
            VoiceUC->>STT: cancel()
            STT->>STTImpl: cancel()
            VM-->>UI: Restaura exatamente "Comprar leite."
        else Usuário finaliza fala
            STTImpl-->>STT: TranscriptionEvent.Final("preciso pagar a conta de luz e ligar pro dentista")
            STT-->>VoiceUC: Final
            VoiceUC-->>VM: Final
            VM->>VM: Concatena com espaço seguro ao baseTextSnapshot
            VM-->>UI: Campo editável exibe texto combinado
            User->>UI: Revisa/edita e toca em "Compilar"
            UI->>VM: onCompile(text)
            VM->>CompileUC: invoke(text)
            CompileUC->>AI: compile(text)
            AI-->>CompileUC: AppResult.Success(List<CompiledTaskDraft>)
            CompileUC-->>VM: AppResult.Success(drafts)
            VM-->>UI: Tela de revisão obrigatória (RN-008)
            User->>UI: Marca/edita itens e confirma "Enviar ao Magic ToDo"
            UI->>VM: onConfirmSendToMagicToDo(targetListId, selectedDrafts)
            VM->>SendUC: invoke(targetListId, selectedDrafts)
            SendUC->>TRepo: insertCompiledTasks(targetListId, selectedDrafts)
            TRepo->>Data: @Transaction Room (tasks + subtasks)
            Data-->>TRepo: AppResult.Success
            TRepo-->>SendUC: AppResult.Success
            SendUC-->>VM: Confirmação
            VM-->>UI: Confirmação + link para lista
        end
    else Permissão negada
        Perm-->>UI: Denied
        UI-->>User: Orienta uso manual / Configurações (texto preservado)
    end
```

#### 5.7.3. Geração de ocorrência recorrente (sob demanda e idempotente)

```mermaid
sequenceDiagram
    participant Trigger as AppLifecycle / MagicToDoVM / TaskmasterVM
    participant UC as MaterializeRecurrencesUseCase (Application)
    participant Calc as RecurrenceScheduleCalculator (Domain Service)
    participant RRepo as RecurrenceRepository (Domain)
    participant Data as RecurrenceRepositoryImpl (Data)
    participant DB as Room Database (Data)

    Trigger->>UC: invoke(todayLocalDate, lookaheadDays = 0)
    UC->>RRepo: loadActiveRulesWithTemplates()
    RRepo->>Data: delega implementação concreta
    Data->>DB: Consulta regras ativas e templates [Dispatchers.IO]
    DB-->>Data: Entidades
    Data-->>RRepo: List<RecurrenceRuleWithSubtasks>
    RRepo-->>UC: List<RecurrenceRuleWithSubtasks>
    loop Para cada regra ativa
        UC->>UC: cursorExclusive = rule.scheduledCursorDate
        alt cursorExclusive != null && todayLocalDate <= cursorExclusive
            UC->>UC: No-op para esta regra (não reavalia nem duplica T0)
        else Avaliar datas > cursorExclusive até todayLocalDate
            UC->>RRepo: loadExistingOccurrenceDates(rule.id)
            RRepo->>Data: delega consulta
            Data->>DB: SELECT occurrence_date (ACTIVE, COMPLETED, SKIPPED e DELETED)
            DB-->>Data: Datas existentes
            Data-->>RRepo: Set<LocalDate>
            RRepo-->>UC: Set<LocalDate>
            UC->>Calc: computeScheduledOccurrences(rule, cursorExclusive, todayLocalDate)
            Calc-->>UC: Lista ordenada de (occurrenceDate, occurrenceIndex) até end_date/max_occurrences
            UC->>UC: Aplica teto MAX_CATCHUP_OCCURRENCES = 30 (mantém as 30 mais recentes <= hoje)
            opt Existem datas faltantes
                UC->>RRepo: materializeOccurrences(rule.id, missingOccurrences, cursorDate = todayLocalDate, catchupSkippedThroughDate)
                RRepo->>Data: delega operação atômica
                Data->>DB: @Transaction / beginTransaction()
                loop Para cada (missingDate, ordinalIndex)
                    Data->>DB: INSERT OR IGNORE INTO tasks (..., occurrence_date, due_date=missingDate, occurrence_index=ordinalIndex, status='ACTIVE')
                    alt Linha inserida (changes == 1)
                        Data->>DB: Clona RECURRENCE_TEMPLATE_SUBTASKS -> SUBTASKS (is_completed=0)
                        Data->>DB: Incrementa generated_count e atualiza last_generated_date
                    else Já existia (UNIQUE constraint)
                        Data->>DB: Ignora silenciosamente (idempotência)
                    end
                end
                Data->>DB: Atualiza scheduled_cursor_date = todayLocalDate e catchup_skipped_through_date (se houve corte)
                Data->>DB: commitTransaction()
                DB-->>Data: Commit concluído
                Data-->>RRepo: Resultado da regra
                RRepo-->>UC: Resultado da regra
            end
        end
    end
    UC-->>Trigger: MaterializationSummary(createdCount, overdueCount, skippedGapCount)
```

#### 5.7.4. Reprodução das subtarefas na nova ocorrência

```mermaid
sequenceDiagram
    participant UC as MaterializeRecurrencesUseCase (Application)
    participant RRepo as RecurrenceRepository (Domain)
    participant Data as RecurrenceRepositoryImpl (Data)
    participant DB as Room Database (Data)

    Note over UC,RRepo: Regra possui árvore de template (ex.: T1 pai -> T2, T3 filhos; T4 raiz)
    UC->>UC: Cria idMap: MutableMap<templateSubtaskId, newSubtaskId>
    UC->>UC: Ordena templateSubtasks por profundidade (raízes antes de filhos)
    loop Para cada templateSubtask em ordem topológica
        UC->>UC: newSubtaskId = IdGenerator.newId()
        UC->>UC: mappedParentId = idMap.get(parentTemplateSubtaskId)
        UC->>UC: idMap[templateSubtask.id] = newSubtaskId
        UC->>UC: Monta modelo de domínio Subtask(id=newSubtaskId, taskId=newTaskId, parentSubtaskId=mappedParentId, isCompleted=false)
    end
    UC->>RRepo: insertOccurrenceWithSubtasks(occurrenceTask, clonedSubtasks)
    RRepo->>Data: delega operação atômica
    Data->>Data: Mapeia modelos de domínio para TaskEntity e SubtaskEntity
    Data->>DB: @Transaction / insertOccurrenceTask + insertAllSubtasks
    DB-->>Data: Commit concluído
    Data-->>RRepo: AppResult.Success
    RRepo-->>UC: AppResult.Success
    Note over Data,DB: Transação executada exclusivamente em Data.<br/>FK composta (parent_subtask_id, task_id) garante<br/>fisicamente que nenhum pai aponte para outra tarefa.<br/>Ocorrência nova é 100% independente.
```

#### 5.7.5. Execução de tarefas pelo Taskmaster

```mermaid
sequenceDiagram
    actor User as Usuário
    participant UI as TaskmasterScreen
    participant VM as TaskmasterViewModel
    participant MatUC as MaterializeRecurrencesUseCase
    participant ObsUC as ObserveAvailableTasksUseCase
    participant SugUC as SuggestNextTaskUseCase
    participant EstUC as EstimateTaskUseCase
    participant SessUC as TaskmasterSessionUseCases
    participant DecompUC as DecomposeTaskUseCase
    participant CompUC as CompleteTaskUseCase
    participant Scorer as TaskSuggestionScorer (Domain Service)
    participant AI as AiGateway (Domain Port)
    participant TRepo as TaskRepository (Domain)
    participant SRepo as SessionRepository (Domain)
    participant Data as Repositórios Impl / Room (Data)

    User->>UI: Abre Taskmaster e seleciona lista
    UI->>VM: onSelectList(listId)
    VM->>MatUC: invoke(today) [garante ocorrências recorrentes atualizadas]
    VM->>ObsUC: invoke(listId)
    ObsUC->>TRepo: observeAvailableTasks(listId) [inclui atrasadas e avulsas]
    TRepo->>Data: delega consulta reativa
    Data-->>TRepo: Flow<List<TaskItem>>
    TRepo-->>ObsUC: Flow<List<TaskItem>>
    ObsUC-->>VM: Flow<List<TaskItem>> (sem duplicar registros)

    User->>UI: Toca em "Sugerir próxima tarefa"
    UI->>VM: onSuggestNext()
    VM->>SugUC: invoke(availableTasks, nowLocalDateTime)
    SugUC->>Scorer: rank(availableTasks, nowLocalDateTime)
    Scorer-->>SugUC: Top tarefa (prazo/atraso, prioridade, categoria, hora do dia)
    SugUC-->>VM: Tarefa sugerida
    UI-->>User: Apresenta tarefa escolhida

    User->>UI: Toca em "Iniciar"
    UI->>VM: onStartTask(task)
    alt Tarefa sem estimativa
        VM->>EstUC: invoke(task.id, spiciness)
        EstUC->>AI: estimateDuration(task.title, spiciness)
        AI-->>EstUC: estimateMinutes (fallback manual se offline)
        EstUC->>TRepo: updateEstimate(task.id, estimateMinutes)
        TRepo->>Data: UPDATE tasks
        EstUC-->>VM: Estimativa atualizada
    end
    VM->>SessUC: startSession(taskSnapshot, plannedSeconds)
    SessUC->>SRepo: startSession(taskSnapshot, plannedSeconds, state='RUNNING')
    SRepo->>Data: INSERT execution_sessions

    opt Usuário pausa e retoma
        User->>UI: Toca em "Pausar"
        UI->>VM: onPauseSession()
        VM->>SessUC: pauseSession(sessionId, accumulatedElapsedSeconds, pausedAtMs)
        SessUC->>SRepo: pauseSession(sessionId, accumulatedElapsedSeconds, pausedAtMs, state='PAUSED')
        SRepo->>Data: UPDATE execution_sessions
        User->>UI: Toca em "Retomar"
        UI->>VM: onResumeSession()
        VM->>SessUC: resumeSession(sessionId, lastResumedAtMs)
        SessUC->>SRepo: resumeSession(sessionId, lastResumedAtMs, state='RUNNING')
        SRepo->>Data: UPDATE execution_sessions
    end

    opt Usuário sente dificuldade
        User->>UI: Toca em "Quebrar em passos"
        UI->>VM: onDecomposeCurrent()
        VM->>DecompUC: invoke(task.id, spiciness)
        DecompUC->>AI: breakdownTask(task.title, spiciness)
        AI-->>DecompUC: Subtarefas
        DecompUC->>TRepo: insertSubtasks(task.id, drafts)
        TRepo->>Data: @Transaction Room na mesma task.id
    end

    User->>UI: Toca em "Concluir"
    UI->>VM: onCompleteTask()
    VM->>CompUC: invoke(task.id)
    CompUC->>TRepo: markCompleted(task.id, now) [sob TransactionRunner — ver 5.7.6]
    CompUC->>SRepo: findOpenSessionByTaskId / markCompleted (se aberta)
    TRepo->>Data: delega escrita na mesma transação Room
    SRepo->>Data: delega consulta/escrita na mesma transação Room
    Note over TRepo,Data: Transação atômica única coordenada por TransactionRunner<br/>e executada em Data (fluxo completo em 5.7.6).
    Data-->>TRepo: Flow atualiza Taskmaster e Magic ToDo simultaneamente
    TRepo-->>ObsUC: Flow atualizado
    ObsUC-->>VM: Flow atualizado
    VM-->>UI: Estado atualizado
```

#### 5.7.6. Conclusão de uma ocorrência recorrente

```mermaid
sequenceDiagram
    actor User as Usuário
    participant UI as MagicToDo ou Taskmaster
    participant VM as ViewModel
    participant UC as CompleteTaskUseCase (Application)
    participant Tx as TransactionRunner (Domain Port)
    participant TRepo as TaskRepository (Domain)
    participant SRepo as SessionRepository (Domain)
    participant Data as Room Repositories + TxRunner (Data)
    participant DB as Room Database (Data)

    User->>UI: Marca ocorrência Occ#1 como concluída
    UI->>VM: onCompleteTask(taskId = Occ#1)
    VM->>UC: invoke(taskId = Occ#1)
    UC->>Tx: inTransaction()
    Tx->>Data: Room withTransaction
    Data->>DB: beginTransaction()
    UC->>TRepo: markCompleted(taskId = Occ#1, completedAtMs = now)
    TRepo->>Data: delega implementação concreta
    Data->>DB: UPDATE tasks SET status='COMPLETED', completed_at_ms=now, updated_at_ms=now WHERE id = Occ#1
    UC->>SRepo: findOpenSessionByTaskId(taskId = Occ#1)
    SRepo->>Data: delega consulta
    Data->>DB: SELECT ... FROM execution_sessions WHERE task_id = Occ#1 AND state IN ('RUNNING','PAUSED')
    DB-->>Data: openSession?
    Data-->>SRepo: openSession?
    SRepo-->>UC: openSession?
    opt Existe sessão aberta iniciada pelo Taskmaster para Occ#1
        UC->>SRepo: markCompleted(sessionId = openSession.id, endedAtMs = now, finalElapsed)
        SRepo->>Data: delega implementação concreta
        Data->>DB: UPDATE execution_sessions SET state='COMPLETED', ended_at_ms=now, last_resumed_at_ms=NULL, paused_at_ms=NULL, accumulated_elapsed_seconds=final WHERE id = openSession.id
    end
    Data->>DB: commitTransaction()
    DB-->>Data: Commit concluído / invalidação reativa do Room
    Data-->>TRepo: Resultado + Flow reativo atualizado
    TRepo-->>UC: AppResult.Success
    UC-->>VM: Conclusão confirmada
    VM-->>UI: Estado atualizado nas duas ferramentas (via Observe*UseCase)
    Note over UC,SRepo: Conclusão direta pelo Magic ToDo SEM sessão aberta<br/>atualiza apenas tasks — NÃO cria registro artificial<br/>em execution_sessions.
    Note over Data,DB: A transação atômica e todo SQL residem exclusivamente em Data.<br/>Occ#2, Occ#N e RECURRENCE_RULES permanecem INALTERADAS.<br/>Subtarefas de Occ#1 ficam congeladas como histórico.<br/>Se Occ#1 for excluída depois, eventual sessão já registrada mantém snapshots via SET NULL.
```

---

## 6. Modelo de dados

### 6.1. Convenções globais de modelagem

1. **Identificadores estáveis (`TEXT` UUID v4):** permitem exportação/importação, backup/restauração e clonagem sem colisão de chaves autoincrementadas entre bancos ou dispositivos (`RNF-016`).
2. **Representação dual de datas (essencial contra bugs de fuso/DST):**
   - Instantes exatos (`created_at_ms`, `updated_at_ms`, `completed_at_ms`, `deleted_at_ms`, `started_at_ms`, `ended_at_ms`): `INTEGER` (epoch milissegundos UTC) — ordenação rápida e comparação confiável.
   - Datas civis (`due_date`, `occurrence_date`, `start_date`, `end_date`, `last_generated_date`): `TEXT` em formato ISO-8601 `YYYY-MM-DD` — imune a deslocamentos de fuso horário ou horário de verão.
   - Horários civis opcionais (`due_time`, `due_time_local`): `TEXT` `HH:mm`.
   - Fuso de referência na regra (`timezone_id`): `TEXT` IANA (ex.: `"America/Sao_Paulo"`).
3. **Booleanos:** `INTEGER` (`0`/`1`) com `CHECK (col IN (0,1))` para compatibilidade nativa SQLite.
4. **Integridade referencial:** `PRAGMA foreign_keys = ON` obrigatório na abertura do Room.
5. **Concorrência:** SQLite em modo **WAL** (*Write-Ahead Logging*), padrão do Room, permitindo leituras simultâneas sem travar durante escritas curtas.

### 6.2. Especificação detalhada das tabelas

#### `task_lists` (abas do Magic ToDo)
| Coluna | Tipo | Nulo | Restrições / Descrição |
|---|---|---|---|
| `id` | TEXT | NÃO | PK (UUID v4) |
| `name` | TEXT | NÃO | Nome exibido na aba (ex.: "Pessoal", "Trabalho") |
| `sort_order` | INTEGER | NÃO | Ordem das abas |
| `is_archived` | INTEGER | NÃO | `0` ativa, `1` arquivada (`CHECK IN (0,1)`) |
| `created_at_ms` | INTEGER | NÃO | Epoch UTC |
| `updated_at_ms` | INTEGER | NÃO | Epoch UTC |

#### `recurrence_rules` (definição recorrente — **não executável**, `RN-004`)
| Coluna | Tipo | Nulo | Restrições / Descrição |
|---|---|---|---|
| `id` | TEXT | NÃO | PK (UUID v4) |
| `task_list_id` | TEXT | NÃO | FK → `task_lists(id)` `ON DELETE RESTRICT` |
| `template_title` | TEXT | NÃO | Título base reproduzido nas ocorrências |
| `template_notes` | TEXT | SIM | Observações base |
| `template_category_emoji` | TEXT | SIM | Emoji de categoria |
| `template_category_label` | TEXT | SIM | Rótulo opcional da categoria |
| `template_priority` | TEXT | NÃO | `NONE`, `LOW`, `MEDIUM`, `HIGH`, `URGENT` |
| `template_estimate_minutes` | INTEGER | SIM | Estimativa em minutos (`CHECK > 0`) |
| `frequency` | TEXT | NÃO | `DAILY`, `WEEKLY`, `SPECIFIC_WEEKDAYS`, `MONTHLY`, `CUSTOM_DAYS`, `CUSTOM_WEEKS`, `CUSTOM_MONTHS` |
| `interval_value` | INTEGER | NÃO | Padrão `1` (`CHECK >= 1`) |
| `days_of_week_mask` | INTEGER | NÃO | Bitmask (`SEG=1, TER=2, QUA=4, QUI=8, SEX=16, SAB=32, DOM=64`); `0` se não aplicável |
| `day_of_month` | INTEGER | SIM | `1..31` para regras mensais |
| `start_date` | TEXT | NÃO | `YYYY-MM-DD` |
| `end_date` | TEXT | SIM | `YYYY-MM-DD` (opcional) |
| `max_occurrences` | INTEGER | SIM | Limite opcional de ocorrências **lógicas** (`CHECK >= 1`), comparado contra `occurrence_index` (nunca contra `generated_count`) |
| `timezone_id` | TEXT | NÃO | ID IANA (ex.: `America/Sao_Paulo`) |
| `due_time_local` | TEXT | SIM | `HH:mm` opcional para priorização no Taskmaster |
| `revision` | INTEGER | NÃO | Incrementado a cada alteração da definição/subtarefas template (começa em `1`) |
| `is_active` | INTEGER | NÃO | `1` ativa, `0` encerrada (`CHECK IN (0,1)`) |
| `generated_count` | INTEGER | NÃO | Contagem **informativa** de linhas fisicamente materializadas em `tasks` **exclusivamente para esta regra** (inclui `T0` na conversão e ocorrências `ACTIVE`, `COMPLETED`, `SKIPPED` e `DELETED`) |
| `scheduled_cursor_date` | TEXT | SIM | Última data civil agendada do calendário **desta regra** já avaliada (na conversão de `T0`, inicializa com `start_date`; em novas séries substitutas, inicia `NULL`) |
| `last_generated_date` | TEXT | SIM | Última `occurrence_date` fisicamente inserida/associada em `tasks` **para esta regra** (na conversão de `T0`, inicializa com `start_date`) |
| `catchup_skipped_through_date` | TEXT | SIM | Preenchida quando o teto `MAX_CATCHUP_OCCURRENCES` omite datas antigas; permite ao usuário pedir materialização posterior |
| `previous_rule_id` | TEXT | SIM | FK → `recurrence_rules(id)` `ON DELETE SET NULL` — aponta para a série encerrada quando esta regra foi criada por alteração de agendamento |
| `replaced_by_rule_id` | TEXT | SIM | FK → `recurrence_rules(id)` `ON DELETE SET NULL` — aponta para a nova série substituta quando esta regra foi encerrada por alteração de agendamento |
| `ended_at_ms` | INTEGER | SIM | Quando encerrada explicitamente ou substituída por alteração de agendamento |
| `created_at_ms` | INTEGER | NÃO | Epoch UTC |
| `updated_at_ms` | INTEGER | NÃO | Epoch UTC |

#### `recurrence_template_subtasks` (árvore canônica de subtarefas da definição)
| Coluna | Tipo | Nulo | Restrições / Descrição |
|---|---|---|---|
| `id` | TEXT | NÃO | PK (UUID v4) |
| `rule_id` | TEXT | NÃO | FK → `recurrence_rules(id)` `ON DELETE CASCADE` |
| `parent_template_subtask_id` | TEXT | SIM | **FK composta `(parent_template_subtask_id, rule_id)` → `recurrence_template_subtasks(id, rule_id)`** `ON DELETE CASCADE` |
| `title` | TEXT | NÃO | Título da subtarefa modelo |
| `estimate_minutes` | INTEGER | SIM | Estimativa individual (`CHECK > 0`) |
| `sort_order` | INTEGER | NÃO | Ordem dentro do nível |
| `created_at_ms` | INTEGER | NÃO | Epoch UTC |
| `updated_at_ms` | INTEGER | NÃO | Epoch UTC |

> **Integridade da árvore:** `UNIQUE (id, rule_id)` é obrigatório para suportar a FK composta, impedindo no nível do SQLite que um item de molde aponte para um pai pertencente a outra regra recorrente. Ciclos (`A → B → A`) são bloqueados na camada de domínio antes da persistência.

#### `tasks` (tarefas avulsas **e** ocorrências recorrentes executáveis)
| Coluna | Tipo | Nulo | Restrições / Descrição |
|---|---|---|---|
| `id` | TEXT | NÃO | PK (UUID v4) |
| `task_list_id` | TEXT | NÃO | FK → `task_lists(id)` `ON DELETE RESTRICT` (impede perda acidental de histórico/séries ao excluir uma aba; abas com histórico são arquivadas ou têm suas pendências movidas/confirmadas explicitamente) |
| `title` | TEXT | NÃO | Título da tarefa/ocorrência |
| `notes` | TEXT | SIM | Notas opcionais |
| `category_emoji` | TEXT | SIM | Emoji atribuído pela IA ou usuário (`RF-001.8`) |
| `category_label` | TEXT | SIM | Texto curto complementar |
| `estimate_minutes` | INTEGER | SIM | Duração prevista em minutos (`CHECK > 0`) |
| `priority` | TEXT | NÃO | `NONE` (padrão invisível), `LOW`, `MEDIUM`, `HIGH`, `URGENT` (adaptação técnica; ver Seção 3.3.1) |
| `due_date` | TEXT | SIM | `YYYY-MM-DD` — **prazo civil editável** da tarefa/ocorrência (usado para atraso e ranking do Taskmaster; ver ADR-003) |
| `due_time` | TEXT | SIM | `HH:mm` opcional |
| `status` | TEXT | NÃO | `ACTIVE`, `COMPLETED`, `SKIPPED`, `DELETED` (tombstone lógico para ocorrências) |
| `sort_order` | INTEGER | NÃO | Ordem manual por drag-and-drop |
| `recurrence_rule_id` | TEXT | SIM | FK → `recurrence_rules(id)` `ON DELETE SET NULL` (preserva histórico concluído/ignorado se a regra for excluída) |
| `rule_snapshot_title` | TEXT | SIM | Nome original da série (mantém contexto no histórico após `ON DELETE SET NULL`) |
| `occurrence_date` | TEXT | SIM | `YYYY-MM-DD` — **identidade imutável da ocorrência na série** (nunca muda ao reagendar `due_date`) |
| `occurrence_index` | INTEGER | SIM | Ordinal **lógico** da ocorrência na série (`1, 2, 3…`), calculado a partir de `start_date` — usado na checagem de `max_occurrences` |
| `source_rule_revision` | INTEGER | SIM | Revisão de `recurrence_rules` usada ao materializar |
| `is_detached_override` | INTEGER | NÃO | `1` se usuário editou somente esta ocorrência (`CHECK IN (0,1)`) |
| `completed_at_ms` | INTEGER | SIM | Preenchido quando `status = 'COMPLETED'` |
| `skipped_at_ms` | INTEGER | SIM | Preenchido quando `status = 'SKIPPED'` |
| `deleted_at_ms` | INTEGER | SIM | Preenchido quando `status = 'DELETED'` (tombstone) |
| `created_at_ms` | INTEGER | NÃO | Epoch UTC |
| `updated_at_ms` | INTEGER | NÃO | Epoch UTC |

> **Restrições críticas de integridade e idempotência:**
> - `UNIQUE (recurrence_rule_id, occurrence_date)`: impede duplicação física de ocorrências (múltiplos `NULL` em `recurrence_rule_id` não conflitam, então tarefas avulsas permanecem livres).
> - `CHECK (recurrence_rule_id IS NULL OR (occurrence_date IS NOT NULL AND occurrence_index IS NOT NULL AND due_date IS NOT NULL))`: garante no SQLite que toda ocorrência ligada a uma regra ativa possua identidade temporal completa (`occurrence_date`, `occurrence_index`) e prazo (`due_date`), preservando os campos históricos se a regra for excluída (`ON DELETE SET NULL`). A invariante inversa para tarefas avulsas (`recurrence_rule_id IS NULL` e `occurrence_date IS NULL` quando nunca recorrente) é garantida pelo repositório/domínio.

#### `subtasks` (hierarquia independente por tarefa/ocorrência)
| Coluna | Tipo | Nulo | Restrições / Descrição |
|---|---|---|---|
| `id` | TEXT | NÃO | PK (UUID v4) |
| `task_id` | TEXT | NÃO | FK → `tasks(id)` `ON DELETE CASCADE` |
| `parent_subtask_id` | TEXT | SIM | **FK composta `(parent_subtask_id, task_id)` → `subtasks(id, task_id)`** `ON DELETE CASCADE` |
| `title` | TEXT | NÃO | Título da subtarefa |
| `estimate_minutes` | INTEGER | SIM | Estimativa individual (`CHECK > 0`) |
| `is_completed` | INTEGER | NÃO | `0` ou `1` (`CHECK IN (0,1)`) |
| `completed_at_ms` | INTEGER | SIM | Instante de conclusão |
| `sort_order` | INTEGER | NÃO | Ordem no mesmo nível |
| `created_at_ms` | INTEGER | NÃO | Epoch UTC |
| `updated_at_ms` | INTEGER | NÃO | Epoch UTC |

> **Integridade da árvore:** `UNIQUE (id, task_id)` suporta a FK composta, garantindo no SQLite que uma subtarefa **nunca** tenha como pai um registro de outra tarefa ou ocorrência. Ciclos dentro da mesma tarefa são bloqueados no domínio.

#### `execution_sessions` (sessões de execução do Taskmaster + histórico imutável)
Substitui a tabela anterior `execution_history`, unificando persistência confiável do temporizador (sobrevive a pausa e *process death*) com histórico imutável de execuções. **Somente execuções iniciadas pelo Taskmaster criam registros nesta tabela** — conclusões diretas pelo Magic ToDo sem sessão ativa apenas atualizam `tasks` e **não** criam sessão artificial com duração zero.

| Coluna | Tipo | Nulo | Restrições / Descrição |
|---|---|---|---|
| `id` | TEXT | NÃO | PK (UUID v4) |
| `task_id` | TEXT | SIM | FK → `tasks(id)` **`ON DELETE SET NULL`** (impede perda acidental de histórico se a tarefa for removida fisicamente após encerramento da sessão) |
| `subtask_id` | TEXT | SIM | FK → `subtasks(id)` `ON DELETE SET NULL` |
| `task_title_snapshot` | TEXT | NÃO | Título da tarefa no momento da sessão |
| `task_list_name_snapshot` | TEXT | NÃO | Nome da lista no momento da sessão |
| `subtask_title_snapshot` | TEXT | SIM | Título da subtarefa focada (quando aplicável) |
| `occurrence_date_snapshot` | TEXT | SIM | `occurrence_date` se era ocorrência recorrente |
| `state` | TEXT | NÃO | `RUNNING`, `PAUSED`, `COMPLETED`, `INTERRUPTED`, `ABANDONED` |
| `estimated_minutes_snapshot` | INTEGER | SIM | Estimativa vigente no início da sessão |
| `planned_duration_seconds` | INTEGER | NÃO | Duração planejada do temporizador iniciada no Taskmaster (`>= 0`) |
| `accumulated_elapsed_seconds` | INTEGER | NÃO | Segundos acumulados até a última pausa/término (`>= 0`) |
| `started_at_ms` | INTEGER | NÃO | Início da sessão |
| `last_resumed_at_ms` | INTEGER | SIM | Última retomada (preenchido enquanto `RUNNING`, `NULL` se `PAUSED` ou finalizada) |
| `paused_at_ms` | INTEGER | SIM | Preenchido enquanto `PAUSED` |
| `ended_at_ms` | INTEGER | SIM | `NULL` enquanto aberta; preenchido ao finalizar (`COMPLETED`/`INTERRUPTED`/`ABANDONED`) |

**Diferenciação explícita dos 4 estados/conceitos de execução:**
1. **Sessão em andamento (`state = 'RUNNING'`):** única sessão aberta com `last_resumed_at_ms != NULL` e `ended_at_ms = NULL`. Tempo atual = `accumulated_elapsed_seconds + ((now - last_resumed_at_ms) / 1000)`.
2. **Sessão pausada (`state = 'PAUSED'`):** única sessão aberta com `paused_at_ms != NULL`, `last_resumed_at_ms = NULL` e `ended_at_ms = NULL`. Tempo exibido permanece congelado em `accumulated_elapsed_seconds`.
3. **Sessão finalizada (`state IN ('COMPLETED', 'INTERRUPTED', 'ABANDONED')`):** imutável, com `ended_at_ms != NULL`, `last_resumed_at_ms = NULL` e `paused_at_ms = NULL`.
4. **Histórico de execuções anteriores:** consulta somente-leitura filtrando `state IN ('COMPLETED', 'INTERRUPTED', 'ABANDONED')`, ordenada por `ended_at_ms DESC` e paginada (`LIMIT 50`).

> **Invariante de integridade (proibição de sessão aberta órfã):**
> - **Nenhuma operação** (exclusão física de tarefa avulsa, tombstone `DELETED`/`SKIPPED` de ocorrência, encerramento de regra ou exclusão definitiva de regra recorrente) pode remover ou invalidar uma tarefa que possua sessão `RUNNING` ou `PAUSED` sem **resolver essa sessão primeiro na mesma `@Transaction`**:
>   1. Consulta `execution_sessions` onde `task_id = :taskId AND state IN ('RUNNING', 'PAUSED')`.
>   2. Em **conclusão** (inclusive se o usuário concluir no Magic ToDo uma tarefa que estava aberta no Taskmaster): calcula `accumulated_elapsed_seconds` final, grava `state = 'COMPLETED'`, `last_resumed_at_ms = NULL`, `paused_at_ms = NULL`, `ended_at_ms = now`, e atualiza `tasks.status = 'COMPLETED'`.
>   3. Em **exclusão / ignorar / cancelamento** (após confirmação explícita na UI informando que há execução ativa): garante snapshots preenchidos, calcula `accumulated_elapsed_seconds` final, grava `state = 'INTERRUPTED'` (ou `'ABANDONED'` quando cancelada explicitamente pelo usuário), limpa `last_resumed_at_ms = NULL` e `paused_at_ms = NULL`, define `ended_at_ms = now`, e **somente então** remove fisicamente a tarefa ou aplica tombstone `DELETED`/`SKIPPED`.
>   4. Ao sair de `RUNNING`/`PAUSED`, o índice único libera imediatamente o slot para uma nova sessão no Taskmaster sem deixar registros órfãos.
> - **Restrição parcial:** índice único baseado em expressão no SQLite, criado em `RoomDatabase.Callback.onCreate` / migração versionada (`CREATE UNIQUE INDEX idx_execution_sessions_single_open ON execution_sessions((CASE WHEN state IN ('RUNNING', 'PAUSED') THEN 1 ELSE NULL END))`), garantindo no máximo **uma sessão aberta** por vez no Taskmaster (valores `NULL` de sessões finalizadas não conflitam). As transições de estado também executam dentro de `@Transaction` no repositório.

#### `task_templates` e `task_template_items` (`RF-001.21`)
- `task_templates`: `id` (PK), `name`, `template_type` (`TASK` | `LIST`), `is_builtin` (`INTEGER 0/1`), `category_emoji`, `default_priority`, `default_estimate_minutes`, `created_at_ms`, `updated_at_ms`.
- `task_template_items`: `id` (PK), `template_id` (FK → `task_templates` `CASCADE`), `parent_item_id` (**FK composta `(parent_item_id, template_id)` → `task_template_items(id, template_id)` `CASCADE`**, com `UNIQUE (id, template_id)`), `title`, `estimate_minutes`, `sort_order`.

#### `custom_tones` (`RF-002` — favoritos e tons personalizados do Formalizer)
- `id` (PK), `name`, `style_instruction`, `examples_json`, `is_builtin`, `is_favorite`, `sort_order`, `created_at_ms`, `updated_at_ms`.

#### `tool_history` (histórico local das ferramentas de IA + encadeamento multi-turno do Judge)
- `id` (PK), `tool_type` (`FORMALIZER`, `JUDGE`, `PROFESSOR`, `CONSULTANT`, `ESTIMATOR`, `COMPILER`, `CHEF`, `MAGIC_TODO_AI`), `parent_entry_id` (FK opcional → `tool_history` `SET NULL`, permite threads contínuas no Judge), `input_payload_json`, `output_payload_json`, `settings_json`, `provider_id`, `model_id`, `is_pinned`, `created_at_ms`.

#### `app_metadata`
- `key` (PK), `value`, `updated_at_ms` — guarda metadados internos consistentes com o arquivo de backup (ex.: `backup_schema_version`, `last_recurrence_sweep_date`).

### 6.3. Demonstração concreta: reprodução de subtarefas sem comprometer o histórico (Teste C)

| Momento | `recurrence_rules` | `recurrence_template_subtasks` | Ocorrência `2026-01-01` (`tasks` + `subtasks`) | Ocorrência `2026-01-02` (`tasks` + `subtasks`) |
|---|---|---|---|---|
| **Dia 1 (criação)** | `id=R1`, `revision=1`, `"Limpeza diária"` | `S1..S4` (4 itens) | `id=T1`, `source_rule_revision=1`, `subtasks`: `T1_S1..T1_S4` (`is_completed=0`) | *(ainda não materializada)* |
| **Fim do Dia 1** | `R1`, `revision=1` | `S1..S4` | `T1` marcada `COMPLETED`; `T1_S1..T1_S4` marcadas `1` | *(ainda não materializada)* |
| **Dia 2 (edição: +5ª subtarefa)** | `R1`, **`revision=2`** | `S1..S4` + **`S5`** (5 itens) | **Inalterada** (`T1` continua `COMPLETED` com **4** subtarefas!) | **Materializada:** `id=T2`, `source_rule_revision=2`, `subtasks`: `T2_S1..T2_S5` (todas `is_completed=0`) |

### 6.4. Índices planejados

| Tabela | Índice | Consulta otimizada |
|---|---|---|
| `tasks` | `UNIQUE(recurrence_rule_id, occurrence_date)` | Idempotência na geração de ocorrências (`RF-010.7`) |
| `tasks` | `IDX(task_list_id, status, sort_order)` | Lista ativa do Magic ToDo ordenada (`RF-001.7`, `RF-001.10`) |
| `tasks` | `IDX(task_list_id, category_emoji, status)` | Filtro por categoria na lista ativa (`RF-001.9`) |
| `tasks` | `IDX(status, due_date)` | Consulta de atrasadas e ranking do Taskmaster (`RF-004.8`, `RF-010.5`) |
| `tasks` | `IDX(recurrence_rule_id, status, completed_at_ms)` | Histórico paginado por série recorrente (`RF-010.6`) |
| `subtasks` | `UNIQUE(id, task_id)` + `IDX(task_id, parent_subtask_id, sort_order)` | Integridade da FK composta e carregamento da árvore |
| `recurrence_rules` | `IDX(is_active, task_list_id)` + `IDX(previous_rule_id)` + `IDX(replaced_by_rule_id)` | Varredura somente nas regras ativas e linhagem entre séries substituídas |
| `recurrence_template_subtasks` | `UNIQUE(id, rule_id)` + `IDX(rule_id, parent_template_subtask_id, sort_order)` | Integridade da FK composta e clonagem rápida do molde |
| `task_template_items` | `UNIQUE(id, template_id)` | Integridade da FK composta de templates |
| `execution_sessions` | `IDX(task_id, ended_at_ms)` | Histórico de execução por tarefa/ocorrência |
| `execution_sessions` | `IDX(state, ended_at_ms)` | Busca instantânea da sessão aberta e paginação do histórico |
| `tool_history` | `IDX(tool_type, created_at_ms)` | Consulta paginada de histórico por ferramenta |
| `tool_history` | `IDX(parent_entry_id)` | Reconstrução de thread do Judge |

### 6.5. Estratégia de histórico e migrações

- **Exclusão lógica vs física:**
  - Tarefa avulsa excluída pelo usuário: removida fisicamente após confirmação/expiração do Undo; se houver sessão `RUNNING`/`PAUSED`, ela é **obrigatoriamente finalizada como `INTERRUPTED` na mesma transação** antes do `DELETE`; registros históricos em `execution_sessions` são **preservados** via `ON DELETE SET NULL` e snapshots.
  - Ocorrência recorrente excluída individualmente: eventual sessão `RUNNING`/`PAUSED` é finalizada como `INTERRUPTED` na mesma transação; a tarefa é marcada com **`status = 'DELETED'` e `deleted_at_ms`** (tombstone), e suas `subtasks` são removidas na mesma transação para economizar espaço, mantendo a linha mínima que impede recriação na mesma `occurrence_date`.
  - Ocorrência concluída (`COMPLETED`) ou ignorada (`SKIPPED`): preservada indefinidamente; nunca carregada na consulta padrão da lista ativa (apenas em filtros/aba de histórico com paginação `LIMIT 50`).
  - Lista (`task_lists`) com histórico/regras: devido ao `ON DELETE RESTRICT`, **não** sofre `CASCADE` silencioso; o usuário arquiva (`is_archived = 1`) ou move/confirma a exclusão apenas de itens elegíveis (resolvendo antes qualquer sessão aberta).
- **Migrações Room:**
  - `exportSchema = true` configurado no Gradle para gerar JSONs versionados (`app/schemas/`) em repositório.
  - Cada alteração futura de schema recebe `Migration(N, N+1)` explícita e aditiva sempre que possível.
  - **Proibido** `fallbackToDestructiveMigration()` em builds de produção (`RNF-004`, `RNF-005`, `CA-016`).

---

## 7. Estratégia de recorrência

### 7.1. Representação das regras de repetição

| Frequência | Parâmetros utilizados | Comportamento |
|---|---|---|
| `DAILY` | `interval_value = 1` | Todos os dias a partir de `start_date` |
| `SPECIFIC_WEEKDAYS` | `days_of_week_mask` (bitmask Seg..Dom), `interval_value = 1` | Ex.: Seg/Qua/Sex = `1 | 4 | 16 = 21` |
| `WEEKLY` | `interval_value` (ex.: 1 ou 2 semanas), `days_of_week_mask` = dia de `start_date` | Mesmo dia da semana a cada `interval_value` semanas |
| `MONTHLY` | `interval_value`, `day_of_month` (`1..31`) | Em meses curtos (ex.: dia 31 em fevereiro), **clamp para o último dia do mês** (`min(day_of_month, lengthOfMonth)`), preservando `day_of_month = 31` para março! |
| `CUSTOM_DAYS` / `CUSTOM_WEEKS` / `CUSTOM_MONTHS` | `interval_value >= 1` | Intervalos personalizados (ex.: a cada 3 dias, a cada 10 dias, a cada 2 meses) |

Condição de término: opcional via `end_date` (inclusiva) **ou** `max_occurrences` (comparado contra o **ordinal lógico** `occurrence_index`), valendo o que ocorrer primeiro.

### 7.2. Ciclo de vida da tarefa original ao tornar-se recorrente

Quando o usuário configura recorrência em uma tarefa avulsa existente `T0` (com subtarefas `S1..Sn`):
1. Em uma única `@Transaction`, cria-se `recurrence_rules` (`R1`) copiando título, notas, categoria, prioridade e estimativa de `T0`, com estado inicial coerente para `T0`:
   - `revision = 1`, `is_active = 1`, `previous_rule_id = NULL`, `replaced_by_rule_id = NULL`.
   - **`generated_count = 1`** (contabiliza `T0`, já materializada fisicamente em `tasks`).
   - **`last_generated_date = start_date`** (data de materialização de `T0`).
   - **`scheduled_cursor_date = start_date`** (marca `start_date` como já avaliada; assim, a primeira execução de `MaterializeRecurrencesUseCase` avalia apenas datas **estritamente posteriores** a `start_date`, nunca duplicando `T0` — inclusive se `start_date` for hoje ou futura).
   - `catchup_skipped_through_date = NULL`.
2. Todas as subtarefas `S1..Sn` de `T0` são copiadas em ordem topológica para `recurrence_template_subtasks` ligadas a `R1` (sem alterar as `subtasks` existentes de `T0`).
3. A própria tarefa `T0` **torna-se a ocorrência #1 (`occurrence_index = 1`)**: recebe `recurrence_rule_id = R1`, `rule_snapshot_title = template_title`, `occurrence_date = start_date`, `due_date = T0.due_date ?: start_date`, `source_rule_revision = 1` e `is_detached_override = 0`.
4. Seu `id`, estado (`ACTIVE` ou já `COMPLETED`), sessões em `execution_sessions` e progresso das subtarefas são **integralmente preservados**. Se `T0` já estava `COMPLETED`, as próximas ocorrências nascem normalmente a partir da data seguinte da série.
5. `recurrence_rules` **nunca** é listada como tarefa executável (`RN-004`). Se uma série ativa não possuir nenhuma ocorrência `ACTIVE` no momento, o usuário ainda pode gerenciá-la pelo painel contextual *"Séries recorrentes"* dentro do próprio Magic ToDo (não cria ferramenta separada).
6. **Defesa em profundidade contra duplicação de `T0`:** (i) `scheduled_cursor_date = start_date` impede reavaliar a data 1; (ii) `existingOccurrenceDates` inclui `start_date`; (iii) `UNIQUE(recurrence_rule_id, occurrence_date)` + `INSERT OR IGNORE` bloqueiam no SQLite.

### 7.3. Geração sob demanda, `occurrence_index`, `generated_count` e recuperação limitada

- **Decisão padrão consolidada (`lookaheadDays = 0`):** materializa ocorrências até `hoje` no `timezone_id` da regra, evitando poluir o Magic ToDo com o futuro. O banco **não** é preenchido com anos de ocorrências futuras (`RF-010.7`).
- **Distinção entre `occurrence_date` e `due_date`:**
  - `occurrence_date` é a **identidade lógica imutável** da ocorrência na série (usada na chave `UNIQUE` e em tombstones `DELETED`).
  - `due_date` é o **prazo civil efetivo** (inicialmente igual a `occurrence_date`), editável individualmente sem permitir que a rotina idempotente recrie a data original.
- **Integridade de `generated_count`, `occurrence_index`, `max_occurrences` e `scheduled_cursor_date` (sempre por `rule_id`):**
  - `occurrence_index` (`1..N`) é calculado **matematicamente** a partir de `rule.start_date` por `RecurrenceScheduleCalculator` (função pura determinística) e pertence **exclusivamente à série (`rule_id`)** — uma nova série criada por alteração de agendamento reinicia seu próprio `occurrence_index` em `1`.
  - `max_occurrences` **sempre** compara contra `occurrence_index` daquela regra. Mesmo com tombstones `DELETED`, ocorrências `SKIPPED` ou datas omitidas por teto de recuperação, a série encerra exatamente no enésimo evento agendado.
  - `generated_count` é apenas um contador informativo de linhas fisicamente inseridas/associadas em `tasks` **para aquela regra** (inclui `T0` na conversão; nunca controla o encerramento; reinicia em `0` em nova série de agendamento).
  - `scheduled_cursor_date` registra a última data civil **daquela regra** já avaliada; datas futuras são buscadas **estritamente após** `scheduled_cursor_date` (`>` cursor e `<= hoje`), evitando reavaliar `T0` ou datas já processadas.
- **Recuperação limitada de períodos atrasados (`MAX_CATCHUP_OCCURRENCES = 30`):**
  - Se o dispositivo ficar meses sem abrir o app e houver mais de 30 ocorrências vencidas ainda não avaliadas entre `scheduled_cursor_date` (exclusiva) e `hoje`, o sistema materializa **exatamente as 30 mais recentes (`<= hoje`)**, avança `scheduled_cursor_date` até `hoje` e grava em `catchup_skipped_through_date` a última data omitida.
  - Um banner discreto no Magic ToDo informa a lacuna e oferece ação explícita *"Materializar período anterior"* (em lotes de 30) se o usuário quiser recuperá-lo; essas datas **não** são tratadas como concluídas nem excluídas.
- **Gatilhos de execução de `MaterializeRecurrencesUseCase`:**
  1. Ao abrir ou retomar o app (`Lifecycle.ON_START`).
  2. Ao entrar no Magic ToDo ou Taskmaster.
  3. Ao converter tarefa em recorrente, editar conteúdo ou criar nova série por alteração de agendamento.
  4. Ao detectar mudança de data/fuso horário do dispositivo (`ACTION_DATE_CHANGED` / verificação em `ON_START`).

### 7.4. Idempotência e atomicidade

1. Se `rule.scheduled_cursor_date != null` e `hoje <= rule.scheduled_cursor_date`, a regra é pulada imediatamente (no-op; evita reavaliar `T0` e regras com `start_date` futura).
2. Carrega todas as `occurrence_date` já existentes da regra (`ACTIVE`, `COMPLETED`, `SKIPPED` e `DELETED`).
3. `RecurrenceScheduleCalculator` gera pares `(occurrenceDate, occurrenceIndex)` estritamente após `scheduled_cursor_date` (ou a partir de `start_date` quando `scheduled_cursor_date == null`) até `hoje`, respeitando `end_date`, `max_occurrences` e `timezone_id`.
4. Aplica o corte `MAX_CATCHUP_OCCURRENCES = 30` se necessário (preservando os 30 pares mais recentes).
5. Para cada par faltante, dentro de uma `@Transaction` Room, executa `INSERT OR IGNORE` em `tasks` protegido por `UNIQUE(recurrence_rule_id, occurrence_date)`.
6. **Somente se** a inserção confirmar nova linha (`changes == 1`), clona `recurrence_template_subtasks` em ordem topológica para `subtasks` com `is_completed = 0` e novos UUIDs, incrementa `generated_count` e atualiza `last_generated_date`.
7. Atualiza `scheduled_cursor_date = hoje` (e `catchup_skipped_through_date` se houve corte). Um crash no meio da operação faz rollback integral da transação SQLite — nunca cria ocorrência sem subtarefas nem duplicata.

### 7.5. Ocorrências atrasadas, ignoradas, excluídas e não materializadas (`RF-010.5`)

- **Atrasada (`OVERDUE`):** `status == 'ACTIVE' && due_date != null && due_date < hoje`. Chegar à próxima data **não** conclui, substitui nem apaga ocorrências anteriores.
- **Ignorada (`SKIPPED`):** permanece em `tasks` com `skipped_at_ms`; sai da lista ativa e do Taskmaster; permanece consultável no histórico; **nunca** é recriada (`UNIQUE`).
- **Excluída (`DELETED`):** tombstone mínimo em `tasks` com `deleted_at_ms` e **suas `subtasks` removidas**; sai da lista ativa, Taskmaster e histórico padrão; **nunca** é recriada (`UNIQUE`).
- **Não materializada:** data futura `> hoje` (ou data antiga omitida em `catchup_skipped_through_date`); existe apenas no cálculo matemático da regra até ser materializada.

### 7.6. Alterações na definição original vs. alterações individuais (comportamento determinístico)

| Ação do usuário | Efeito em `recurrence_rules` | Efeito em passadas / `T0` / concluídas / ignoradas / excluídas | Efeito em ocorrência `ACTIVE` de `hoje` | Efeito em `ACTIVE` futuras já materializadas (`> hoje`) |
|---|---|---|---|---|
| **Editar somente uma ocorrência** (inclui reagendar `due_date`) | Nenhum | Nenhum | Atualiza somente a linha alvo; define `is_detached_override = 1`; **`occurrence_date` permanece inalterada** | Nenhum |
| **Editar conteúdo da definição** (título, notas, categoria, prioridade, estimativa, `due_time_local`, subtarefas template) | Atualiza a regra **existente**, incrementa `revision` e substitui `recurrence_template_subtasks` na mesma transação; cursores e `occurrence_index` continuam os mesmos | **Nunca modificadas** (`RN-007`) | **Preservada por padrão** (checkbox explícito permite aplicar se não houver subtarefa concluída nem sessão aberta/registrada em `execution_sessions`) | Se `is_detached_override = 0`, **zero** subtarefas concluídas e **zero** sessões: atualiza campos escalares e substitui `subtasks` por clone da nova `revision`. Se editada/iniciada, preservada intacta |
| **Editar regra de agendamento** (frequência, intervalo, dias selecionados, `day_of_month`, `start_date`, `timezone_id`) | **Encerra a série anterior** (`R_old`: `is_active = 0`, `ended_at_ms = now`, `replaced_by_rule_id = R_new`) e **cria nova definição independente** (`R_new`, novo UUID, `previous_rule_id = R_old`, `revision = 1`, `generated_count = 0`, `scheduled_cursor_date = NULL`, `last_generated_date = NULL`, `catchup_skipped_through_date = NULL`, `occurrence_index` próprio reiniciado em `1` a partir da nova `start_date`) | **Preservadas integralmente sob `R_old`** (`T0` e todo histórico ficam inalterados com `recurrence_rule_id = R_old`) | Mantida sob `R_old` como `ACTIVE` até ação explícita do usuário (não é migrada para `R_new`) | Se `is_detached_override = 0` e sem sessão aberta (`RUNNING`/`PAUSED`), são removidas fisicamente (se houver sessão aberta inesperada, interrompe como `INTERRUPTED` antes do `DELETE` na mesma transação); ocorrências editadas/iniciadas permanecem sob `R_old` |
| **Excluir uma ocorrência específica** | Nenhum | Nenhum | Se houver sessão `RUNNING`/`PAUSED`, resolve como `INTERRUPTED` na mesma transação; marca `status = 'DELETED'`, `deleted_at_ms = now` e remove suas `subtasks` | Idem |
| **Marcar todas da lista como não concluídas (`RF-001.17`)** | Nenhum | Ignora tombstones `DELETED`; reabre apenas tarefas/ocorrências da lista atual sem afetar outras ocorrências | Reabre a ocorrência específica e suas subtarefas | — |
| **Encerrar recorrência** | Define `is_active = 0`, `ended_at_ms = now` | Preservadas | Mantidas como `ACTIVE` até ação explícita do usuário (sessão aberta continua válida) | Removidas fisicamente apenas se sem sessão aberta; caso exista sessão `RUNNING`/`PAUSED`, resolve como `INTERRUPTED` na mesma transação antes do `DELETE` |
| **Excluir definitivamente definição e futuras** | Remove registro em `recurrence_rules` | `COMPLETED` e `SKIPPED` **preservadas** (`ON DELETE SET NULL`, mantendo `rule_snapshot_title`); tombstones `DELETED` removidos | Mantidas como tarefas avulsas (`ON DELETE SET NULL`, sessão aberta continua válida e apontando para a tarefa) | Removidas fisicamente apenas após interromper qualquer sessão `RUNNING`/`PAUSED` na mesma transação (`INTERRUPTED` + snapshots) |

### 7.7. Integração com Magic ToDo e Taskmaster

- **Magic ToDo:** lista tarefas avulsas e ocorrências materializadas daquela `task_list_id`, sinalizadas com ícone discreto de recorrência e badge de atraso quando aplicável. O menu da tarefa abre *"Configurar recorrência"* e a lista oferece acesso discreto a *"Séries recorrentes"* e *"Histórico"*.
- **Taskmaster:** consulta **a mesma tabela `tasks`**, sem duplicar registros (`RN-002`). Exibe ocorrências disponíveis e atrasadas junto às tarefas avulsas. Suas sessões usam `execution_sessions` (Seção 6.2). O Taskmaster **não** cria, edita nem exclui regras de recorrência (`RF-010.6`).
- **Sugestão determinística da próxima tarefa (`TaskSuggestionScorer`, `RF-004.7` / `RF-004.8`):**
  - Pontuação explicável e 100% local (funciona offline), combinando:
    1. **Prazo / Atraso:** peso maior para atrasadas (`due_date < hoje`) e vencendo hoje/próximas horas.
    2. **Prioridade:** `URGENT > HIGH > MEDIUM > LOW > NONE`.
    3. **Horário do dia:** adequação heurística (manhã favorece foco/tarefas maiores; tarde/noite favorece rotinas curtas ou `due_time` próximo).
    4. **Categoria:** continuidade contextual opcional (agrupar pelo mesmo emoji quando apropriado).
    5. **Estimativa:** favorece tarefas curtas quando há pouco tempo restante informado.
  - O usuário sempre pode ignorar a sugestão e escolher manualmente (`RF-004.3`).

### 7.8. Cenários extremos avaliados

| Cenário extremo | Comportamento garantido |
|---|---|
| App fechado por 6 meses (regra diária) | Materializa apenas as **30 ocorrências mais recentes (`<= hoje`)**; grava `catchup_skipped_through_date` e `scheduled_cursor_date = hoje`, mantendo `occurrence_index` fiel para `max_occurrences` e exibindo opção manual para materializar datas anteriores em lotes de 30. |
| Reagendamento manual de uma ocorrência (ex.: dia 10 → dia 12) | `occurrence_date` continua `'2026-01-10'`, `due_date` passa para `'2026-01-12'` e `is_detached_override = 1`. O gerador nunca recria o dia 10. |
| Mudança de fuso horário / horário de verão (DST) | `occurrence_date` usa `LocalDate` (`YYYY-MM-DD`) e `timezone_id` da regra — nenhuma ocorrência duplica ou pula de dia por deslocamento UTC. |
| Relógio do dispositivo atrasado manualmente | A restrição `UNIQUE` e o `scheduled_cursor_date` impedem duplicação ou corrupção de `occurrence_index`. |
| Tarefa mensal no dia 31 em fevereiro / ano bissexto | Clamp para dia 28 (ou 29 em bissexto); março retorna automaticamente ao dia 31 usando `rule.day_of_month`. |
| Exclusão de ocorrência seguida de reinício | Tombstone `status = 'DELETED'` permanece na tabela; a `UNIQUE` impede recriação na mesma data. |
| Edição da regra enquanto usuário executa uma ocorrência no Taskmaster | A ocorrência em execução possui `execution_sessions` aberta e suas próprias linhas em `tasks`/`subtasks`; a edição só incrementa `revision` e não toca ocorrências em execução. |
| Reativação de série encerrada ou mudança de agendamento | Encerra/mantém a série antiga intacta (`is_active = 0`, histórico e cursores congelados) e **cria nova `recurrence_rules`** ligada por `previous_rule_id` com `generated_count = 0`, `scheduled_cursor_date = NULL` e `occurrence_index` reiniciado em `1`. |
| Crash no meio da clonagem de subtarefas | Rollback total da `@Transaction` Room; próxima abertura reexecuta de forma limpa. |
| Subtarefa tentando apontar para pai de outra tarefa ou regra | Bloqueado fisicamente no SQLite pelas FKs compostas `(parent_subtask_id, task_id)` e `(parent_template_subtask_id, rule_id)`. |

---

## 8. Inteligência artificial e transcrição de voz

### 8.1. Arquitetura de integração com IA (agnóstica ao provedor)

```text
Tool ViewModel
   └── Use Case (ex.: DecomposeTaskUseCase)
          └── AiGateway (operações semânticas tipadas + prompts + validação)
                 └── AiProvider (interface plugável)
                        ├── FirebaseAiLogicProvider   [opção já pré-configurada no template]
                        ├── OpenAiCompatibleProvider  [opcional: OpenAI/Groq/Ollama/proxy pessoal]
                        └── DisabledOfflineProvider   [modo degradado controlado]
```

- Nenhuma das 9 ferramentas conhece SDKs de IA, URLs, cabeçalhos ou nomes de modelos (`RNF-014`).
- Trocar o provedor exige apenas registrar uma nova implementação de `AiProvider` no `AppContainer` (e opcionalmente no seletor de Configurações).

### 8.2. Avaliação técnica de Firebase AI Logic, App Check e proteção de credenciais

> **Achado crítico na inspeção do template:** `app/build.gradle.kts` declara **`firebase-ai`**, **`firebase-appcheck-recaptcha`** e **`firebase-appcheck-debug`**. A documentação oficial atual do Firebase destaca diferenças importantes entre provedores de atestação no Android:

| Componente / Opção | Estado oficial atual (verificado) | Implicação para este app pessoal |
|---|---|---|
| **Firebase AI Logic (`firebase-ai`)** | SDK oficial cliente para chamar modelos Gemini a partir do Android, exigindo **App Check enforced** em produção para evitar abuso/faturamento indevido. A chave em `google-services.json` **não** é um segredo privado — a segurança depende de App Check + restrições/cotas no Google Cloud. | Reduz infraestrutura (sem servidor próprio), mas **não funciona offline** e vincula o provedor padrão a Gemini/Firebase. |
| **App Check — Play Integrity API** | **Provedor padrão e recomendado** pelo Firebase para Android (estável, sem atrito ao usuário, verifica integridade do app e dispositivo). | Ideal para distribuição pela Google Play; em **uso pessoal fora da loja (*sideload*)**, exige configuração cuidadosa (SHA-256 vinculado no Firebase/Cloud) e pode ter suporte limitado de veredicto fora da Play Store. |
| **App Check — reCAPTCHA Enterprise (`firebase-appcheck-recaptcha`)** | **Em *Preview* no Android** segundo a documentação oficial do Firebase: sem SLA nem política formal de depreciação Firebase, acoplado ao ciclo mais agressivo do *reCAPTCHA Mobile SDK* / Google Cloud Fraud Defense (sujeito a mudanças incompatíveis). | Apesar de já estar no template, **não deve ser assumido como provedor definitivo estável** sem ciência do risco de manutenção. Se Firebase AI Logic for escolhido, preferir **Play Integrity** (+ **Debug provider** apenas em builds debug locais com token registrado no Console). |
| **App Check — Debug provider (`firebase-appcheck-debug`)** | Destinado **somente a desenvolvimento local/emulador/CI**, gerando token de debug registrado manualmente no Firebase Console. | **Nunca** usar em release/uso cotidiano fora de ambiente controlado. |

| Estratégia de provedor (`AiProvider`) | Proteção de credenciais (`RNF-017`) | Flexibilidade de modelo | Custo / Complexidade | Status recomendado |
|---|---|---|---|---|
| **A. Firebase AI Logic + App Check (Play Integrity em prod / Debug em dev)** | **Alta** (desde que App Check esteja *enforced* e cotas configuradas) | Baixa/Média (modelos Gemini via Firebase) | Baixa (sem backend próprio) | **Opção principal** se o usuário quiser evitar servidor/chave manual |
| **B. Proxy/Backend pessoal leve** | **Alta** (chave privada fica exclusivamente fora do APK) | **Alta** (qualquer modelo atrás da própria API) | Média (hospedar/manter endpoint) | Opcional futuro |
| **C. BYOK (chave pessoal inserida em runtime) em `Android Keystore` ou Ollama na LAN** | **Aceitável somente em uso pessoal** (chave nunca fica hardcoded no código-fonte nem no APK!) | **Alta** (Gemini REST, OpenAI-compat, Ollama local) | Baixa | **Alternativa válida** especialmente se o proprietário quiser usar modelo local ou evitar dependência Firebase |
| **D. API key hardcoded ou empacotada via `.env`/`BuildConfig`** | **Inaceitável** (facilmente extraível por engenharia reversa do APK) | — | — | **Descartada** (viola `RNF-017`) |

### 8.3. Contratos estruturados de entrada e saída (resumo por ferramenta)

| Ferramenta | Entrada principal | Saída estruturada esperada | Validação antes de exibir/salvar |
|---|---|---|---|
| Magic ToDo — Decomposição | `title`, `existingSubtasks`, `spiciness (1..5)`, `locale="pt-BR"` | `{ steps: [{ title, estimateMinutes? }] }` | Lista não vazia, remover duplicatas exatas, truncar strings absurdas, `estimateMinutes in 1..1440` |
| Magic ToDo — Categoria | `title` | `{ emoji, label }` | Validar que `emoji` é um grapheme válido; fallback sem emoji se inválido |
| Magic ToDo — Priorização | `tasks[{id, title, dueDate, estimate}]` | `{ orderedIds: [], reasons: {} }` | Garantir que apenas `id`s enviados sejam aceitos; nunca criar/excluir tarefas |
| Estimator | `activityTitle`, `spiciness (1..5)` | `{ minMinutes, maxMinutes, recommendedMinutes, confidence, note }` | `recommendedMinutes > 0`, coerência `min <= rec <= max`; só salva se usuário aplicar |
| Formalizer | `text`, `toneInstruction`, `examples`, `spiciness (1..5)` | `{ transformedText }` | Texto não vazio; nunca sobrescreve texto original automaticamente |
| Judge | `message`, `conversationHistory` | `{ emotions[], toneSummary, probableIntent, certaintyDisclaimer, suggestedReplies[] }` | Exigir aviso explícito de que é interpretação provável, nunca certeza (`RF-003`) |
| Professor | `topic`, `depth (1..5)` | `{ summary, explanation, examples[], keyTakeaways[] }` | Preservar histórico para nova explicação |
| Consultant | `situation`, `additionalContext` | `{ options[{ name, pros[], cons[] }], recommendation, rationale }` | Ao menos 2 opções ou aviso de contexto insuficiente |
| Compiler | `brainDumpText` | `{ tasks[{ title, categoryEmoji?, estimateMinutes?, subtasks[] }] }` | **Obrigatório passar por tela de revisão** antes de inserir no Magic ToDo (`RN-008`) |
| Chef | `ingredients`, `equipment`, `skillLevel`, `extraNotes` | `{ title, prepMinutes, cookMinutes, servings, missingIngredients[], steps[] }` | Conversão opcional para tarefa/subtarefas no Magic ToDo |

### 8.4. Tratamento de indisponibilidade

- Timeouts configuráveis (ex.: 15s conexão, 30s leitura) com cancelamento limpo via Coroutines.
- Retry controlado (ex.: 1 retry com backoff em erro transitório HTTP 502/503, nunca retry infinito em 401/400/429).
- JSON malformado: tentativa única de extração de bloco JSON delimitado; falhando, retorna `AppError.AiInvalidResponse` sem alterar dados.
- **Modo offline (`RN-012`, `CA-017`):** Magic ToDo, Taskmaster (com timer e sugestão local), recorrência, histórico, templates e exportações operam 100% sem rede. Apenas botões de IA informam claramente a indisponibilidade.

### 8.5. Privacidade

- Nenhum texto do usuário é enviado automaticamente para IA em segundo plano — todo envio exige ação explícita.
- Em builds `release`, logs HTTP (`logging-interceptor`) devem ficar desabilitados (`NONE`) para não vazar mensagens pessoais do Judge/Compiler no logcat.
- Nenhum SDK de analytics, telemetria ou publicidade será incluído.

### 8.6. Estratégia de transcrição de voz em português brasileiro (`RF-008`, `RNF-018`)

| Estratégia | Desempenho e tamanho do APK | Precisão / Pontuação `pt-BR` | Disponibilidade offline | Privacidade | Complexidade |
|---|---|---|---|---|---|
| **1. `SpeechRecognizer` nativo Android (`pt-BR`)** | Zero peso extra no APK | **Variável:** depende do `RecognitionService` instalado (ex.: Google App/OEM) e do pacote `pt-BR`; pontuação automática **não é garantida** | **Não garantida:** `EXTRA_PREFER_OFFLINE` é apenas preferência; checagem dedicada (`isOnDeviceRecognitionAvailable`) exige **API 31+** | Alta apenas quando roda on-device; senão sujeito ao serviço do SO | **Baixa** |
| **2. Captura `AudioRecord` + STT remoto (ex.: Whisper / Gemini áudio)** | Zero peso no APK; latência de upload + inferência | Tipicamente alta (melhor pontuação em fala natural `pt-BR`), dependente do provedor escolhido | Não (exige rede) | Envia áudio a provedor externo configurado pelo usuário (cache temporário apagado após uso) | Média |
| **3. Motor local embarcado (`whisper.cpp` / Vosk)** | APK muito maior (+40 a +150 MB); maior RAM/bateria | Variável conforme tamanho do modelo | **100% offline** (após bundle/download do modelo) | **Máxima** (nada sai do aparelho) | **Alta** (NDK/C++) |

**Capacidades garantidas pelo app × dependentes do dispositivo/provedor (`SpeechRecognizer`):**

| Aspecto | Garantido pelo aplicativo? | Comportamento real segundo documentação oficial Android |
|---|---|---|
| Preservar texto anterior ao iniciar/cancelar | **Sim** | Controlado integralmente via `baseTextSnapshot` no `CompilerViewModel`. |
| Revisão e edição antes de compilar | **Sim** | Transcrição sempre cai no campo editável do Compiler (`RN-008`). |
| Fluxo de permissão `RECORD_AUDIO` e fallback manual | **Sim** | Solicitação em runtime; negação mantém digitação normal no Compiler. |
| Existência de `RecognitionService` no aparelho | **Não** | Requer checar `SpeechRecognizer.isRecognitionAvailable(context)` e declarar `<queries>` para `android.speech.RecognitionService` (Android 11+ / API 30+). |
| Reconhecimento offline (`EXTRA_PREFER_OFFLINE`) | **Não** | A doc oficial informa que implementações podem ignorar o extra. Em **API 31+**, `SpeechRecognizer.isOnDeviceRecognitionAvailable(context)` verifica disponibilidade real; se `false`, `createOnDeviceSpeechRecognizer()` falha. Em **API 24–30** (dentro do `minSdk = 24`), não existe API oficial equivalente de verificação prévia. |
| Resultados parciais (`EXTRA_PARTIAL_RESULTS`) | **Não** | A doc oficial explicita que o serviço pode ignorar o pedido de resultados parciais em alguns ou todos os casos; a UI deve exibir apenas indicador *"Ouvindo..."* quando não receber `onPartialResults`. |
| Pontuação automática e precisão em `pt-BR` | **Não** | Variam conforme fabricante, versão do SO e motor/pacote de idioma instalado. |

**Recomendação arquitetural:**
- Definir a porta `SpeechTranscriber` no domínio.
- **Implementação inicial sugerida (`AndroidSpeechTranscriber`):** usa `SpeechRecognizer` com `RecognizerIntent.EXTRA_LANGUAGE = "pt-BR"`, solicita `EXTRA_PARTIAL_RESULTS = true` (sem depender dele para a UX funcionar) e `EXTRA_PREFER_OFFLINE` apenas como preferência configurável; em API 31+, consulta `isOnDeviceRecognitionAvailable(context)` antes de tentar `createOnDeviceSpeechRecognizer()`.
- **Evolução modular opcional:** caso a precisão/pontuação do aparelho em `pt-BR` seja insatisfatória nos testes reais, plugar `RemoteAudioTranscriber` atrás da mesma interface `SpeechTranscriber` sem tocar na tela do Compiler.

**Permissões Android estritamente necessárias (`play-policy` / menor privilégio):**
- `android.permission.RECORD_AUDIO` — **permissão perigosa** solicitada em runtime via `ActivityResultContracts.RequestPermission()` somente quando o usuário toca no microfone dentro do Compiler. Tratar estado negado e negado permanentemente (`shouldShowRequestPermissionRationale` + atalho para ajustes do app).
- `android.permission.INTERNET` — **permissão normal** (sem prompt em runtime), necessária para chamadas de IA remotas e eventual fallback STT online.
- **Explicitamente proibidas:** `SYSTEM_ALERT_WINDOW`, `BIND_ACCESSIBILITY_SERVICE`, `BIND_INPUT_METHOD`, `READ_MEDIA_*` / `READ_EXTERNAL_STORAGE` (exportação/importação usa SAF sem permissões amplas).

**Invariantes de UX do microfone no Compiler:**
1. Ao tocar em gravar, o texto já presente no campo é salvo em `baseTextSnapshot`.
2. Resultados parciais (quando fornecidos pelo serviço do SO) são renderizados apenas como *preview* visual sem corromper `baseTextSnapshot`.
3. Ao **cancelar**, o áudio/buffer é descartado e o campo volta exatamente a `baseTextSnapshot`.
4. Ao **concluir**, o texto transcrito é concatenado ao `baseTextSnapshot` (com espaço/quebra limpa), permanecendo 100% editável antes de tocar em *"Compilar"*.

---

## 9. Desempenho e longevidade

### 9.1. Dimensionamento para uso de vários anos

Estimativa de referência (cenário intenso pessoal, **não** é resultado medido):
- 5 anos × (10 ocorrências recorrentes + 5 tarefas avulsas)/dia ≈ **27.375 registros em `tasks`**.
- Média de 4 subtarefas por tarefa ≈ **109.500 registros em `subtasks`**.
- 10 usos/dia das ferramentas IA ≈ **18.250 registros em `tool_history`**.
- Tamanho SQLite estimado dessa base textual: na faixa de dezenas de megabytes (facilmente gerenciável pelo SQLite no Android moderno com índices adequados).

### 9.2. Estratégias técnicas concretas

| Dimensão | Estratégia |
|---|---|
| **Consultas e índices** | Listas ativas filtram sempre por `task_list_id` + `status = 'ACTIVE'` usando índice composto; zero `SELECT *` irrestrito na tela principal. |
| **Carregamento de histórico** | Ocorrências `COMPLETED`/`SKIPPED` e `tool_history` são carregados somente ao abrir a tela de histórico, paginados (`LIMIT 50` / Paging 3 se necessário). |
| **Assincronia** | Todas as consultas/escritas Room, exportações, backup e chamadas IA fora da Main thread (`Dispatchers.IO` / `Dispatchers.Default`). |
| **Cold start** | Renderizar primeiro a estrutura da tela e a lista ativa; materialização de recorrências roda imediatamente em background e atualiza a tela via `Flow` sem bloquear o primeiro frame. |
| **Memória** | `LazyColumn` sempre com `key = { it.id }`; `UndoRedoStack` limitada a 30 comandos leves; nenhum histórico completo mantido em `StateFlow`. |
| **Backup e restauração** | Via SAF (`CreateDocument` / `OpenDocument`), gerando JSON versionado com `{ schemaVersion, appVersion, exportedAt, checksumSha256, counts, data }`. Na restauração: (1) valida JSON, versão e checksum antes de tocar no banco; (2) exibe resumo ao usuário; (3) executa restauração atômica em `@Transaction` com rollback automático se houver erro. Também configurar explicitamente `backup_rules.xml` e `data_extraction_rules.xml` na implementação. |
| **Migrações futuras** | `exportSchema = true`, testes automatizados `MigrationTestHelper` para toda transição de versão e política aditiva. |

### 9.3. Métricas e métodos de validação (sem benchmarks inventados)

> **Declaração explícita:** nenhum benchmark, medição de memória ou teste de desempenho foi executado nesta etapa documental. Os indicadores abaixo definem **como** validar quando o app for implementado.

| Métrica | Meta proposta | Método de verificação |
|---|---|---|
| Tempo de abertura até tela interativa (*cold start*) | Referência < 1.5s em aparelho intermediário | Android Studio App Startup / `adb shell am start -W` / Macrobenchmark |
| Fluidez de scroll no Magic ToDo (1.000 tarefas sintéticas) | Frames dentro do orçamento de 16.6ms (60 Hz) | Macrobenchmark `FrameTimingMetric` + Compose Layout Inspector |
| Tempo de materialização de recorrência (50 regras ativas, catch-up de 7 dias até hoje) | Meta < 150ms em `Dispatchers.Default/IO` | Teste instrumentado / Robolectric com relógio controlado e dataset sintético |
| Plano de execução das queries críticas | Sem `SCAN` completo nas tabelas grandes | `EXPLAIN QUERY PLAN` no SQLite sobre dataset sintético de 30k tarefas |
| Violações na Main thread | 0 leituras/escritas de disco ou rede | `StrictMode` habilitado em builds `debug` |
| Integridade de backup/restore | 100% de paridade de contagens e IDs após ciclo export → wipe → restore | Teste automatizado de integração com dataset completo |

---

## 10. Estratégia de testes

### 10.1. Pirâmide de testes e associação aos critérios de aceitação

| Tipo de teste | Ferramenta prevista | O que valida | Critérios / Testes associados |
|---|---|---|---|
| **Unitários de domínio** | JUnit 4 + `kotlinx-coroutines-test` | `RecurrenceScheduleCalculator` (diária, dias específicos, mensal dia 31, bissexto, DST, `occurrence_index` vs `max_occurrences`, cursor exclusivo, corte `MAX_CATCHUP_OCCURRENCES`), `TaskSuggestionScorer`, `UndoRedoStack`, validadores de JSON da IA | `CA-003`, `CA-009`, `CA-010`, `CA-011`, `CA-012`, **Testes A, C, D, I** |
| **Banco de dados (Room)** | Robolectric + Room em arquivo/in-memory (`androidx.test`) | Constraints `UNIQUE(recurrence_rule_id, occurrence_date)`, **FKs compostas de árvores de subtarefas** (rejeitar pai de outra tarefa/regra/template), autorrelacionamento `previous_rule_id`/`replaced_by_rule_id`, `ON DELETE RESTRICT` em `task_lists`, `ON DELETE SET NULL` em `execution_sessions` e `tasks.recurrence_rule_id`, tombstone `DELETED` (sem subtarefas) e índice único de sessão aberta | `CA-001`, `CA-009`, `CA-010`, `CA-011`, `CA-012`, `CA-014`, **Testes A–E, G, I, L** |
| **Migrações** | `MigrationTestHelper` (`room-testing`) | Migração `v1 → v2 → ...` preservando tarefas, subtarefas, recorrências, sessões e histórico sem perda | `CA-016`, `RNF-005` |
| **Integração de casos de uso** | JUnit + Room Robolectric + `FakeAiProvider` + `MockWebServer` | Conversão de `T0` (`occurrence_index = 1`, `generated_count = 1`, `last_generated_date` e `scheduled_cursor_date = start_date`); conclusão direta no Magic ToDo sem criar sessão artificial; edição conteúdo (`revision+1`) × agendamento (nova série `R_new`); resolução transacional de sessão `RUNNING`/`PAUSED` antes de exclusão/regra; reagendamento `due_date`; ciclo Taskmaster ↔ Magic ToDo; falhas HTTP 429/500/timeout/JSON inválido | `CA-002`, `CA-004`, `CA-005`, `CA-007`, `CA-013`, `CA-017`, **Testes A, F, H, J, K, L** |
| **Backup e restauração** | JUnit + Room Robolectric | Exportação JSON → validação SHA-256 → restauração limpa → paridade total; rejeição segura de backup corrompido sem destruir dados atuais | `CA-014`, `CA-015`, `RNF-010` |
| **Transcrição (`pt-BR`)** | JUnit + `FakeSpeechTranscriber` | Máquina de estados (idle/listening/partial-opcional/final/cancel/error), preservação de `baseTextSnapshot`, fallback sem `onPartialResults`, API `< 31` vs `31+` offline e permissão negada | `CA-008`, `RNF-013`, `RNF-018` |
| **Interface (UI)** | Compose UI Test (`compose-ui-test-junit4`) em Robolectric | Criação/edição/conclusão de tarefa, filtros, drag-and-drop, comparação lado a lado no Formalizer, telas de todas as 9 ferramentas, `48.dp` touch targets e `contentDescription` | `CA-001`..`CA-008`, `CA-017` |
| **Arquitetura (fronteiras)** | **Konsist** (JUnit 4; fallback `ArchUnit` `1.5.1`) em `app/src/test/java/com/example/architecture/ArchitectureTest.kt` (`./gradlew :app:testDebugUnitTest`) | Pureza de `domain/` e `core/common/`, **allowlist + denylist** explícitas de `Presentation` (`ARQ-003`: apenas `application/`, `domain/model/`, `core/*`, Compose/Material 3 e Android UI; bloqueia `data/*`, `domain/{repository,port,service}/*`, Room/DAOs e impls de IA/STT), allowlist de dependências de `*ViewModel` (`ARQ-008`), ausência de `data/`/DAO em `application/`, isolamento entre Features, localização de `*UseCase`/`*Dao`/`*RepositoryImpl`/`*ViewModel`, UDF (`StateFlow` imutável), DAG sem ciclos e `app/` como único Composition Root | `RNF-011`, **`ARQ-001`..`ARQ-012`** (obrigatório da Etapa 1 à 6) |
| **Desempenho** | Dataset sintético (30k tarefas / 100k subtarefas) + `EXPLAIN QUERY PLAN` + `StrictMode` | Ausência de full scans críticos, paginação do histórico, fluidez e cold start | `RNF-006`, `RNF-007`, `RNF-008`, `RNF-016` |

### 10.2. Cobertura explícita dos Testes Especiais de Recorrência

- **Teste A (repetição normal e conversão de `T0`):** converter tarefa `T0` com 4 subtarefas em regra diária com `start_date = hoje` → verificar atomicamente `T0` com `occurrence_index == 1`, `occurrence_date == start_date`, `R1.generated_count == 1`, `R1.last_generated_date == start_date`, `R1.scheduled_cursor_date == start_date` → executar `MaterializeRecurrencesUseCase` no mesmo dia e verificar **zero duplicação** de `T0` → avançar `Clock` para o dia 2 → executar materialização → verificar que ocorrência 2 nasce com `occurrence_index == 2`, 4 subtarefas com `isCompleted == false`, IDs distintos, `R1.generated_count == 2`, `R1.last_generated_date == dia 2` e `R1.scheduled_cursor_date == dia 2`.
- **Teste B (independência):** concluir ocorrência 1 e suas subtarefas → verificar que ocorrência 2 e suas subtarefas continuam `ACTIVE` / `isCompleted == false`.
- **Teste C (modificação de conteúdo):** adicionar 5ª subtarefa à definição (`revision = 2`, mesmo agendamento) → avançar `Clock` para o dia 3 → verificar que ocorrência 1 permanece com 4 subtarefas concluídas e ocorrência 3 nasce com 5 subtarefas não concluídas sob a **mesma** `R1`.
- **Teste D (atraso):** deixar ocorrência 1 `ACTIVE` ao avançar `Clock` para o dia 2 → verificar que ambas existem, ocorrência 1 está marcada como atrasada (`isOverdue == true`) e não foi excluída nem concluída.
- **Teste E (persistência):** fechar instância do Room, reabrir banco em arquivo real, executar materialização múltiplas vezes no mesmo dia → verificar contagem exata sem duplicatas e histórico preservado.
- **Teste F (integração Taskmaster):** iniciar ocorrência pelo Taskmaster (cria `execution_sessions` `RUNNING`), pausar (`PAUSED`), retomar (`RUNNING`), marcar subtarefas, concluir tarefa → verificar que a mesma linha em `tasks` atualiza para `COMPLETED` no Magic ToDo e `execution_sessions` transiciona para `COMPLETED` com `ended_at_ms != null`, `last_resumed_at_ms == null` e `paused_at_ms == null`.
- **Testes complementares críticos de integridade:**
  - **(G) FK composta:** tentar inserir subtarefa com `parent_subtask_id` de outra tarefa/regra/template → SQLite rejeita via FK composta.
  - **(H) Reagendamento individual:** reagendar `due_date` de ocorrência do dia 10 para dia 12 e reexecutar materialização → `occurrence_date` permanece dia 10 e dia 10 **não** é recriado.
  - **(I) Catch-up e `max_occurrences`:** app offline por 90 dias com `max_occurrences = 50` → materializa 30 mais recentes, registra `catchup_skipped_through_date` e encerra exatamente em `occurrence_index = 50`.
  - **(J) Conclusão direta pelo Magic ToDo:** concluir tarefa/ocorrência avulsa diretamente pelo Magic ToDo (sem sessão aberta no Taskmaster) → `tasks.status` vira `COMPLETED` e **nenhuma** linha é inserida em `execution_sessions`.
  - **(K) Alteração de regra de agendamento:** alterar frequência/intervalo/dias/`start_date` de `R1` (já com histórico `T0`) → `R1` é encerrada (`is_active = 0`, `replaced_by_rule_id = R2`, `T0` e histórico preservados sob `R1`); `R2` nasce com novo UUID, `previous_rule_id = R1`, `revision = 1`, `generated_count = 0`, `scheduled_cursor_date = NULL`, `last_generated_date = NULL` e `occurrence_index` independente reiniciado em `1`.
  - **(L) Integridade de sessão aberta:** tentar excluir tarefa avulsa, excluir ocorrência (tombstone `DELETED`), ou remover ocorrência/regra enquanto existe sessão `RUNNING` ou `PAUSED` → operação resolve a sessão na mesma transação como `INTERRUPTED` (snapshots preservados, `ended_at_ms != null`, `last_resumed_at_ms == null`, `paused_at_ms == null`), permite abrir nova sessão no Taskmaster (índice único liberado) e nunca deixa sessão aberta órfã.

---

## 11. Plano de implementação

O desenvolvimento está dividido em **6 etapas sequenciais** respeitando dependências arquiteturais e funcionais reais. **Nenhuma etapa deve ser iniciada antes da revisão e aprovação expressa desta especificação.**

### Etapa 1 — Fundação, arquitetura base, proteção de fronteiras e persistência Room
- **Objetivo:** estabelecer o esqueleto limpo e executável do projeto sob **Clean Architecture pragmática + MVVM + UDF**, proteger as fronteiras com testes automatizados, montar navegação principal e criar o banco Room v1.
- **Responsabilidades arquiteturais:** definir e validar todas as fronteiras em módulo único `:app` (`app/` como Composition Root, `core/common/` e `domain/` puros, `application/usecase/`, `data/` isolado e `feature/*` desacopladas), contratos entre camadas, gestão de dependências (`AppContainer` + Gradle) e suíte inicial `ArchitectureTest`.
- **Escopo:** ajustar `applicationId`, `app_name` e `metadata.json`; criar estrutura de pacotes `app/`, `core/common/`, `core/designsystem/`, `core/ui/`, `domain/`, `application/usecase/`, `data/` e stubs de `feature/*` (não apenas pastas vazias, mas contratos e fluxo UDF base compilando); definir contratos de repositório/portas em `domain/`; implementar `AppContainer` (Composition Root manual por construtor), `AdaptiveScaffold` com rotas string (`ADR-009`) e `UserPreferencesDataStore`; criar `AppDatabase` com todas as entidades da Seção 6 (FKs compostas, `execution_sessions`, `previous_rule_id`/`replaced_by_rule_id` e índices); configurar *core library desugaring* (`java.time`), `exportSchema = true`, `navigation-compose`, `datastore-preferences`, `room-testing` e **Konsist** (validando JDK/compatibilidade; fallback `archunit-junit4` conforme `ADR-012`); criar `app/src/test/java/com/example/architecture/ArchitectureTest.kt` cobrindo **`ARQ-001`..`ARQ-012`** e verificar dependências permitidas e proibidas desde o primeiro build.
- **Dependências:** aprovação expressa deste `README.md` v1.3 e definição apenas das decisões mínimas de identidade necessárias para estruturar o projeto (`app_name` e confirmação de `applicationId`, Pendência 4a da Seção 13.4). **Não depende** da escolha do provedor de IA, STT ou exportações extras.
- **Requisitos envolvidos:** `RNF-001`..`RNF-008`, `RNF-011`, `RNF-015`, `RNF-016`, `RN-001`, `RN-012`, **`ARQ-001`..`ARQ-012`**.
- **Entregáveis:** app compilando com navegação das 9 ferramentas, schema Room `1.json` exportado, `AppContainer`, contratos entre camadas documentados em código, dependências permitidas/proibidas protegidas por `ArchitectureTest` verde e testes de schema/constraints.
- **Critério arquitetural e critérios de conclusão:** banco abre com `foreign_keys = ON`, `UNIQUE`, FKs compostas e índices criados; cold start sem bloqueio; navegação adaptativa funcional; **100% dos testes arquiteturais (`ARQ-001`..`ARQ-012`) passando em `./gradlew :app:testDebugUnitTest` sem violações nem ciclos**.
- **Status atual:** **Concluída e verificada (`2026-12-31`).**
  - **Identidade e Gradle:** `app_name = "Goblin's Brain"`, `applicationId = "com.symon0750.goblinsbrain"`, `namespace = "com.example"` mantido, `metadata.json` sincronizado, `rootProject.name = "Goblin's Brain"`, `coreLibraryDesugaring` (`desugar_jdk_libs:2.1.5`), KSP `room.schemaLocation = "$projectDir/schemas"`, `navigation-compose:2.8.9`, `datastore-preferences:1.1.7`, `room-testing:2.7.0` e **`konsist:0.18.1`** (compatível nativamente com Kotlin `2.4.21` e OpenJDK `21` — fallback ArchUnit não foi necessário).
  - **Estrutura implementada:** `app/` (`GoblinsBrainApplication`, `AppContainer`, `Routes`, `AppNavHost`, `MainActivity`), `core/common/` (Kotlin puro), `core/designsystem/` (tokens M3 e componentes base), `core/ui/` (`AdaptiveScaffold`), `domain/{model,port,repository,service}/` (Kotlin puro), `application/usecase/{todo,recurrence,taskmaster,tools,backup}/`, `data/{local/{db,entity,dao,prefs},repository,ai,speech,export}/` e os 10 stubs isolados em `feature/*` com `*ViewModel.kt` e `*Screen.kt` separados.
  - **Banco Room v1:** `AppDatabase` com `exportSchema = true` (`app/schemas/com.example.data.local.db.AppDatabase/1.json`, **11 tabelas**), WAL, `PRAGMA foreign_keys = ON`, sem `fallbackToDestructiveMigration()`, `DatabaseConstraints` (índice parcial `idx_execution_sessions_single_open` e triggers equivalentes a `CHECK`).
  - **Validação executada (`./gradlew :app:testDebugUnitTest` + `compile_applet`):** **29/29 testes aprovados, 0 falhas, 0 erros** — `ArchitectureTest` (`12/12`, `ARQ-001`..`ARQ-012`), `AppDatabaseConstraintsTest` (`14/14`), `NavigationSmokeTest` (`1/1`), `ExampleRobolectricTest` (`1/1`) e `ExampleUnitTest` (`1/1`).
  - **Critérios atendidos / observações:** todos os critérios da Etapa 1 atendidos. Observação: ícone adaptativo personalizado e `StrictMode` em debug não faziam parte do escopo funcional estrito da Etapa 1 e permanecem para etapas posteriores; o aviso de depreciação de `createComposeRule()` (v2) em `NavigationSmokeTest.kt` não afeta a execução.
- **Testes necessários:** `ArchitectureTest` (`Konsist`/fallback `ArchUnit`, `ARQ-001`..`ARQ-012`), testes Room de inserção/FK composta/UNIQUE/`ON DELETE RESTRICT`/`ON DELETE SET NULL` e teste de fumaça Robolectric da navegação.

### Etapa 2 — Núcleo do Magic ToDo (sem IA e sem recorrência)
- **Objetivo:** entregar gerenciamento local completo de listas e tarefas offline.
- **Responsabilidades arquiteturais:** manter regras de Undo/Redo em `domain/service/`, orquestração CRUD/bulk/templates/exportação em `application/usecase/todo/`, implementações `*RepositoryImpl`/`ExportWriter` em `data/` e estado reativo UDF em `feature/magictodo/`.
- **Escopo:** abas independentes (criar/renomear/excluir/remover vazias), CRUD de tarefas e subtarefas multinível, `due_date`/`due_time` opcionais, conclusão, drag-and-drop, filtro por categoria, ocultar concluídas, marcar todas como não concluídas, limpar concluídas/estimativas/lista, operações em lote, `UndoRedoStack` (`domain/service/`), templates locais (`task_templates`) e exportação/importação (`JSON`, `Markdown`, `iCal VTODO/VEVENT`, `CSV Todoist`) via casos de uso em `application/usecase/todo/` e `ExportWriter` em `data/export/`.
- **Dependências:** Etapa 1 concluída com `ArchitectureTest` verde.
- **Requisitos envolvidos:** `RF-001.1`..`RF-001.4`, `RF-001.7`..`RF-001.10`, `RF-001.14`..`RF-001.22`, `RN-001`, `RN-012`, `CA-001`, `CA-003`, `CA-014`, `CA-017`, **`ARQ-001`..`ARQ-012`**.
- **Entregáveis:** Magic ToDo plenamente utilizável offline, com compartilhamento nativo via Android Sharesheet.
- **Critério arquitetural e critérios de conclusão:** todas as operações manuais funcionam sem rede, com undo/redo e persistência após reinício; **zero violações em `ArchitectureTest` (`ARQ-001`..`ARQ-012`)** e zero lógica de negócio no `MagicToDoViewModel`.
- **Testes necessários:** unitários do `UndoRedoStack`, testes Room de reordenação/bulk/templates, round-trip de export/import, testes UI de CRUD/filtros e `ArchitectureTest` verde (`ARQ-001`..`ARQ-012`).

### Etapa 3 — Camada de IA desacoplada + recursos IA do Magic ToDo + Estimator
- **Objetivo:** conectar a camada `AiGateway` / `AiProvider` plugável e habilitar recursos inteligentes de tarefas.
- **Responsabilidades arquiteturais:** manter contratos `AiGateway`/`AiProvider` em `domain/port/`, adaptadores concretos/validadores em `data/ai/`, orquestração em `application/usecase/` e comunicação `Estimator ↔ Magic ToDo` exclusivamente por casos de uso e rotas de `app/` (sem import cruzado entre features).
- **Escopo:** implementar `AiGatewayImpl`, `PromptTemplates`, validadores JSON e provedor aprovado (`data/ai/`), tratamento de erro/offline, tela de configuração de IA; decomposição com *Spiciness*, categoria automática por emoji, estimativa individual e em conjunto, priorização IA no Magic ToDo; tela **Estimator** integrada ao Magic ToDo exclusivamente por casos de uso e navegação de `app/`; gravação em `tool_history`.
- **Dependências:** Etapa 2 concluída com `ArchitectureTest` verde e definição definitiva do provedor de IA/credenciais (`ADR-005`, Pendência 1 da Seção 13.4).
- **Requisitos envolvidos:** `RF-001.5`, `RF-001.6`, `RF-001.8`, `RF-001.11`..`RF-001.13`, `RF-007`, `RNF-009`, `RNF-014`, `RNF-017`, `RN-009`, `RN-010`, `RN-011`, `CA-002`, `CA-004`, `CA-017`, **`ARQ-001`..`ARQ-012`**.
- **Entregáveis:** Magic ToDo completo com IA + Estimator funcional + modo degradado seguro.
- **Critério arquitetural e critérios de conclusão:** falhas de rede/JSON inválido nunca perdem dados; estimativa do Estimator só grava no Magic ToDo mediante ação do usuário; **zero violações em `ArchitectureTest` (`ARQ-001`..`ARQ-012`)** e nenhum SDK de rede/IA vazado para `domain/`, `application/` ou `feature/`.
- **Testes necessários:** testes com `MockWebServer` / `FakeAiProvider` para respostas válidas, 429, 500, timeout e JSON truncado; testes de integração Estimator ↔ Magic ToDo; `ArchitectureTest` verde (`ARQ-001`..`ARQ-012`).

### Etapa 4 — Taskmaster e integração bidirecional com Magic ToDo
- **Objetivo:** permitir execução focada de uma tarefa por vez consumindo diretamente as tarefas do Magic ToDo.
- **Responsabilidades arquiteturais:** manter cálculo de priorização (`TaskSuggestionScorer`) em `domain/service/`, ciclo de sessão em `application/usecase/taskmaster/`, persistência transacional em `data/repository/` e isolamento estrito entre `feature/taskmaster/` e `feature/magictodo/`.
- **Escopo:** seleção de lista, visualização de tarefas disponíveis, `TaskSuggestionScorer` (`domain/service/`), escolha manual, **ciclo de sessão persistido em `execution_sessions` (`RUNNING`/`PAUSED`/`COMPLETED`/`INTERRUPTED`/`ABANDONED`)**, estimativa automática quando ausente, decomposição na dificuldade, conclusão sincronizada com Magic ToDo via `application/usecase/taskmaster/` e tela de histórico de execuções anteriores — sem imports diretos entre `feature/taskmaster` e `feature/magictodo`.
- **Dependências:** Etapa 3 concluída com `ArchitectureTest` verde.
- **Requisitos envolvidos:** `RF-004.1`..`RF-004.9`, `RN-002`, `RN-009`, `CA-005`, **`ARQ-001`..`ARQ-012`**.
- **Entregáveis:** Taskmaster completo sem duplicação de tarefas e com retomada pós-*process death*.
- **Critério arquitetural e critérios de conclusão:** concluir ou decompor no Taskmaster atualiza instantaneamente a mesma linha no Magic ToDo; timer persiste após pausa, troca de app e encerramento do processo; **zero violações em `ArchitectureTest` (`ARQ-001`..`ARQ-012`)** e zero imports cruzados entre `feature/taskmaster` e `feature/magictodo`.
- **Testes necessários:** unitários do `TaskSuggestionScorer`, integração Taskmaster ↔ Magic ToDo, validação de `execution_sessions` (única aberta + transição de estados + `ON DELETE SET NULL`) com relógio falso e `ArchitectureTest` verde (`ARQ-001`..`ARQ-012`).

### Etapa 5 — Tarefas recorrentes com reprodução de subtarefas
- **Objetivo:** implementar integralmente a extensão de recorrência no Magic ToDo e sua execução no Taskmaster.
- **Responsabilidades arquiteturais:** manter `RecurrenceScheduleCalculator` 100% puro em `domain/service/`, orquestração idempotente e troca de série em `application/usecase/recurrence/`, FKs compostas/constraints em `data/local/` + `data/repository/` e UIs/modais apenas emitindo intenções UDF em `feature/magictodo/`.
- **Escopo:** `RecurrenceScheduleCalculator` puro (`domain/service/`), `MaterializeRecurrencesUseCase` idempotente (`application/usecase/recurrence/`), clonagem topológica de subtarefas, UI de configuração/edição conteúdo × agendamento/encerramento/exclusão, tratamento visual de atrasadas e ação *Ignorar*, aba/filtro de histórico concluído paginado, consideração de ocorrências atrasadas/disponíveis no Taskmaster.
- **Dependências:** Etapa 4 concluída com `ArchitectureTest` verde.
- **Requisitos envolvidos:** `RF-010.1`..`RF-010.7`, `RN-003`..`RN-007`, `CA-009`..`CA-013`, **Testes A–L** (sendo A–E, G, H, I e K de recorrência/integridade, J de conclusão direta sem sessão e F/L de Taskmaster/sessão aberta), **`ARQ-001`..`ARQ-012`**.
- **Entregáveis:** sistema completo de tarefas recorrentes integrado ao Magic ToDo e ao Taskmaster.
- **Critério arquitetural e critérios de conclusão:** todos os **Testes Especiais A–L** passando sem exceção; **zero violações em `ArchitectureTest` (`ARQ-001`..`ARQ-012`)** e nenhum cálculo de recorrência fora de `domain/service/`.
- **Testes necessários:** unitários cobrindo todas as frequências e cenários extremos (dia 31, bissexto, DST, 6 meses offline), Room constraints/FK composta/tombstone, testes de integração A–L e `ArchitectureTest` verde (`ARQ-001`..`ARQ-012`).

### Etapa 6 — Ferramentas restantes, voz no Compiler, backup completo e validação final
- **Objetivo:** concluir as 9 ferramentas, entregar a transcrição de voz interna em `pt-BR` e fechar longevidade/backup/validação.
- **Responsabilidades arquiteturais:** manter cada nova ferramenta em sua própria `feature/*` isolada, porta `SpeechTranscriber` em `domain/port/`, `AndroidSpeechTranscriber` em `data/speech/`, backup/restauração em `application/usecase/backup/` + `data/export/` e composição final apenas em `app/AppContainer`.
- **Escopo:** **Formalizer**, **Judge**, **Professor**, **Consultant**, **Chef** e **Compiler** (+ `AndroidSpeechTranscriber` `pt-BR` em `data/speech/` sob porta `SpeechTranscriber` em `domain/port/`); tela de histórico geral paginado; **backup/restauração SAF completo com SHA-256**; regras `backup_rules.xml` / `data_extraction_rules.xml`; testes de migração e dataset sintético de desempenho.
- **Dependências:** Etapa 5 concluída com `ArchitectureTest` verde e definição definitiva da estratégia de transcrição `pt-BR` (`ADR-006`, Pendência 2 da Seção 13.4).
- **Requisitos envolvidos:** `RF-002`, `RF-003`, `RF-005`, `RF-006`, `RF-008` (+ voz), `RF-009`, `RNF-010`, `RNF-012`, `RNF-013`, `RNF-018`, `RN-008`, `CA-006`, `CA-007`, `CA-008`, `CA-015`, `CA-016`, **`ARQ-001`..`ARQ-012`**.
- **Entregáveis:** aplicativo completo com todas as 9 ferramentas e as 2 extensões, backup restaurável e suíte de testes verde.
- **Critério arquitetural e critérios de conclusão:** 100% dos critérios `CA-001`..`CA-017` validados, **zero violações em `ArchitectureTest` (`ARQ-001`..`ARQ-012`)** em todo o projeto final, checklist de segurança/permissões verificado e `EXPLAIN QUERY PLAN` / `StrictMode` sem alertas críticos.
- **Testes necessários:** integração das ferramentas restantes, ciclo completo de backup/restore, `FakeSpeechTranscriber`, `MigrationTestHelper`, smoke test sintético de volume e `ArchitectureTest` verde (`ARQ-001`..`ARQ-012`).

> **Regra transversal de encerramento de etapa:** nenhuma etapa (1 a 6) poderá ser marcada como concluída se introduzir violações às regras `ARQ-001`..`ARQ-012` ou se `ArchitectureTest` falhar em `./gradlew :app:testDebugUnitTest`.

---

## 12. Matriz de rastreabilidade

> Estado de implementação de todos os itens nesta execução documental: **`Não iniciado (pré-implementação)`**. Os grupos pai da especificação são desdobrados nas linhas abaixo: `RF-001` (`RF-001.1`..`RF-001.22`), `RF-004` (`RF-004.1`..`RF-004.9`) e `RF-010` (`RF-010.1`..`RF-010.7`).

| ID | Descrição | Módulo / Pacote | Componente ou tela | Entidade(s) de dados | Teste correspondente | Estado |
|---|---|---|---|---|---|---|
| RF-001.1 | Criar tarefas manualmente | `feature/magictodo`, `application/usecase/todo` | `MagicToDoScreen`, `TaskEditor`, `CreateTaskUseCase` | `tasks`, `task_lists` | Unit/UI + Room CRUD | Não iniciado |
| RF-001.2 | Editar e excluir tarefas | `feature/magictodo`, `application/usecase/todo` | `MagicToDoScreen`, `TaskItemRow` | `tasks` (`execution_sessions` finalizada se aberta) | Unit/UI + Room CRUD + **Teste L** | Não iniciado |
| RF-001.3 | Concluir / reabrir tarefas | `feature/magictodo`, `application/usecase/todo` | `MagicToDoScreen`, `TaskItemRow` | `tasks` (`execution_sessions` só se já aberta) | Unit/UI + Room + **Testes J e L** | Não iniciado |
| RF-001.4 | Adicionar, editar e remover subtarefas | `feature/magictodo`, `application/usecase/todo`, `data/local` | `SubtaskListSection` | `subtasks` (FK composta) | Room hierarquia + Teste G | Não iniciado |
| RF-001.5 | Decompor tarefas com IA | `application/usecase/todo`, `data/ai` | `DecomposeTaskUseCase` | `subtasks`, `tool_history` | `MockWebServer` + Integração | Não iniciado |
| RF-001.6 | Ajustar *Spiciness* da decomposição | `feature/magictodo`, `application/usecase/todo` | `SpicinessSlider` (preferência via caso de uso) | `tool_history`, `DataStore` | Unit prompt + UI | Não iniciado |
| RF-001.7 | Reordenar tarefas (drag-and-drop) | `feature/magictodo`, `application/usecase/todo` | `TaskLazyList` | `tasks.sort_order` | Room ordenação + UI | Não iniciado |
| RF-001.8 | Categorias automáticas com emojis | `application/usecase/todo`, `data/ai` | `CategorizeTaskUseCase` | `tasks.category_*` | Unit validador + Integração | Não iniciado |
| RF-001.9 | Filtrar tarefas por categoria | `feature/magictodo`, `application/usecase/todo` | `CategoryFilterBar` | `tasks` (índice categoria) | Unit filtro + UI | Não iniciado |
| RF-001.10 | Ocultar tarefas concluídas | `feature/magictodo`, `application/usecase/todo` | `MagicToDoTopBar` | `tasks.status` | Unit filtro + UI | Não iniciado |
| RF-001.11 | Estimar duração individual | `application/usecase/todo`, `data/ai` | `EstimateTaskUseCase` | `tasks.estimate_minutes` | Integração + `FakeAi` | Não iniciado |
| RF-001.12 | Estimar tarefas em conjunto | `application/usecase/todo`, `data/ai` | `EstimateBatchUseCase` | `tasks.estimate_minutes` | Integração + `FakeAi` | Não iniciado |
| RF-001.13 | Priorizar tarefas com IA | `application/usecase/todo`, `data/ai` | `PrioritizeTasksUseCase` | `tasks.priority`, `sort_order` | Integração + validador IDs | Não iniciado |
| RF-001.14 | Listas independentes (abas) | `feature/magictodo`, `application/usecase/todo` | `ListTabRow`, `ObserveMagicToDoUseCase` | `task_lists` | Room + UI | Não iniciado |
| RF-001.15 | Renomear e excluir abas | `feature/magictodo`, `application/usecase/todo` | `TabOptionsSheet` | `task_lists` (`ON DELETE RESTRICT`) | Room + UI | Não iniciado |
| RF-001.16 | Remover abas vazias | `application/usecase/todo` | `RemoveEmptyTabsUseCase` | `task_lists`, `tasks` | Room + Unit | Não iniciado |
| RF-001.17 | Marcar todas como não concluídas | `application/usecase/todo` | `BulkActionsMenu` | `tasks` (ignora `DELETED`), `subtasks` | Room + Undo | Não iniciado |
| RF-001.18 | Limpar estimativas / concluídas / lista | `feature/magictodo`, `application/usecase/todo` | `BulkActionsMenu` | `tasks` | Room + Undo + Dialog | Não iniciado |
| RF-001.19 | Desfazer e refazer | `domain/service`, `application/usecase/todo`, `feature/magictodo` | `UndoRedoStack` (orquestrado por casos de uso) | `tasks`, `subtasks` | Unit `UndoRedoStack` | Não iniciado |
| RF-001.20 | Operações em lote | `feature/magictodo`, `application/usecase/todo` | `SelectionToolbar` | `tasks`, `subtasks` | Room `@Transaction` + UI | Não iniciado |
| RF-001.21 | Templates de tarefas e listas | `feature/magictodo`, `application/usecase/todo` | `TemplatesSheet` | `task_templates`, `task_template_items` (FK composta) | Room + Integração | Não iniciado |
| RF-001.22 | Exportar e importar listas | `data/export`, `application/usecase/todo` | `ExportImportSheet` (SAF) | `task_lists`, `tasks`, `subtasks`, `recurrence_rules` | Round-trip JSON/MD/ICS/CSV | Não iniciado |
| RF-002 | Formalizer (tons, Spiciness, favoritos, comparação) | `feature/formalizer`, `application/usecase/tools` | `FormalizerScreen`, `FormalizeTextUseCase` | `custom_tones`, `tool_history` | `FakeAi` + UI comparação | Não iniciado |
| RF-003 | Judge (emoção/intenção, resposta, multi-turno) | `feature/judge`, `application/usecase/tools` | `JudgeScreen`, `JudgeMessageUseCase` | `tool_history` (`parent_entry_id`) | `FakeAi` + validação disclaimer | Não iniciado |
| RF-004.1 | Selecionar lista no Taskmaster | `feature/taskmaster`, `application/usecase/taskmaster` | `TaskmasterScreen`, `ObserveAvailableTasksUseCase` | `task_lists` | UI + Room | Não iniciado |
| RF-004.2 | Exibir tarefas disponíveis | `feature/taskmaster`, `application/usecase/taskmaster` | `TaskPickerList`, `ObserveAvailableTasksUseCase` | `tasks` | Room + UI | Não iniciado |
| RF-004.3 | Escolher próxima tarefa | `feature/taskmaster`, `application/usecase/taskmaster` | `TaskmasterScreen`, `ObserveAvailableTasksUseCase` | `tasks` | UI | Não iniciado |
| RF-004.4 | Timer baseado na estimativa (pausar/retomar) | `feature/taskmaster`, `application/usecase/taskmaster` | `FocusTimerCard`, `TaskmasterSessionUseCases` | `execution_sessions` (`RUNNING`/`PAUSED`) | Unit timer + relógio falso + process death | Não iniciado |
| RF-004.5 | Gerar estimativa automática se ausente | `application/usecase/taskmaster`, `data/ai` | `EstimateTaskUseCase` | `tasks.estimate_minutes` | Integração `FakeAi`/offline | Não iniciado |
| RF-004.6 | Concluir tarefa durante execução | `application/usecase/taskmaster` | `CompleteTaskUseCase` | `tasks`, `execution_sessions` (`COMPLETED`) | Integração Taskmaster ↔ ToDo + **Teste F** | Não iniciado |
| RF-004.7 | Sugerir próxima tarefa | `feature/taskmaster`, `application/usecase/taskmaster`, `domain/service` | `SuggestNextTaskUseCase`, `TaskSuggestionScorer` (via caso de uso) | `tasks` | Unit scorer | Não iniciado |
| RF-004.8 | Considerar prazos, categorias e horário | `application/usecase/taskmaster`, `domain/service` | `SuggestNextTaskUseCase`, `TaskSuggestionScorer` | `tasks.due_date`, `due_time`, `category_emoji` | Unit scorer cenários hora/prazo | Não iniciado |
| RF-004.9 | Decompor tarefa atual em dificuldade | `application/usecase/todo`, `data/ai` | `DecomposeTaskUseCase` | `subtasks` | Integração + Room | Não iniciado |
| RF-005 | Professor (explicação, exemplos, profundidade) | `feature/professor`, `application/usecase/tools` | `ProfessorScreen`, `ExplainTopicUseCase` | `tool_history` | `FakeAi` + UI | Não iniciado |
| RF-006 | Consultant (contexto, opções, prós/contras) | `feature/consultant`, `application/usecase/tools` | `ConsultantScreen`, `ConsultAdviceUseCase` | `tool_history` | `FakeAi` + UI | Não iniciado |
| RF-007 | Estimator (intensidade, regerar, aplicar) | `feature/estimator`, `application/usecase/tools`, `application/usecase/todo` | `EstimatorScreen` (aplica via caso de uso) | `tasks.estimate_minutes`, `tool_history` | Integração Estimator ↔ ToDo | Não iniciado |
| RF-008 | Compiler (brain dump, revisão, envio ao ToDo) | `feature/compiler`, `application/usecase/tools` | `CompilerScreen`, `CompileBrainDumpUseCase`, `SendCompiledTasksUseCase` | `tasks`, `subtasks`, `tool_history` | Integração + bloqueio RN-008 | Não iniciado |
| RF-008 (Voz) | Transcrição interna pt-BR, cancelar, preservar texto | `feature/compiler`, `application/usecase/tools`, `domain/port`, `data/speech` | `TranscribeVoiceUseCase`, `SpeechTranscriber`, `AndroidSpeechTranscriber`, `MicButton` | Estado efêmero do `CompilerVM` | `FakeSpeechTranscriber` + permissão + API `<31`/`31+` | Não iniciado |
| RF-009 | Chef (ingredientes, equip., habilidade, envio) | `feature/chef`, `application/usecase/tools` | `ChefScreen` | `tasks`, `subtasks`, `tool_history` | `FakeAi` + envio ao ToDo | Não iniciado |
| RF-010.1 | Configuração de recorrência e conversão de `T0` | `feature/magictodo`, `application/usecase/recurrence` | `RecurrenceConfigSheet`, `ConvertToRecurringUseCase` | `recurrence_rules`, `tasks` | Unit `RecurrenceScheduleCalculator` + **Teste A** | Não iniciado |
| RF-010.2 | Reprodução completa de campos e subtarefas | `application/usecase/recurrence`, `data/repository` | `MaterializeRecurrencesUseCase` | `recurrence_template_subtasks` (FK composta) → `subtasks` | **Testes A e G** + Room | Não iniciado |
| RF-010.3 | Subtarefas iniciais não concluídas e independentes | `application/usecase/recurrence` | `MaterializeRecurrencesUseCase` | `subtasks` (FK composta) | **Testes A, B, C** | Não iniciado |
| RF-010.4 | Edição conteúdo × agendamento, exclusão e histórico | `feature/magictodo`, `application/usecase/recurrence` | `EditRecurrenceScopeDialog` | `recurrence_rules` (`previous_rule_id`/`replaced_by_rule_id`), `tasks`, `execution_sessions` | Room tombstone + `SET NULL` + **Testes C, H, K, L** | Não iniciado |
| RF-010.5 | Atrasos, ignoradas, excluídas e catch-up limitado | `feature/magictodo`, `application/usecase/recurrence`, `domain/model` | `TaskItem.isOverdue`, `TaskItemRow` | `tasks.due_date`, `skipped_at_ms`, `deleted_at_ms`, `catchup_skipped_through_date` | **Testes D e I** | Não iniciado |
| RF-010.6 | Integração recorrente Magic ToDo ↔ Taskmaster | `feature/magictodo`, `feature/taskmaster`, `application/usecase/recurrence`, `application/usecase/taskmaster` | `TaskmasterScreen`, `MagicToDoScreen` (integração via `Application`) | `tasks`, `recurrence_rules`, `execution_sessions` | **Testes F, J e L** | Não iniciado |
| RF-010.7 | Idempotência, `occurrence_index` e geração sob demanda | `application/usecase/recurrence`, `data/local` | `MaterializeRecurrencesUseCase` | `UNIQUE(recurrence_rule_id, occurrence_date)`, `scheduled_cursor_date` | **Testes A, E, I e K** + stress loop | Não iniciado |
| RNF-001 | Exclusivamente Android | `:app` | Projeto Gradle | — | Build APK | Não iniciado |
| RNF-002 | Kotlin + Jetpack Compose | `:app` | UI Compose | — | Build/Review | Não iniciado |
| RNF-003 | Room + SQLite | `data/local` | `AppDatabase` | Todas as tabelas | Room tests | Não iniciado |
| RNF-004 | Preservação entre reinícios/updates | `data/local` | `AppDatabase`, `backup_rules.xml` | SQLite em arquivo | **Teste E** + restart | Não iniciado |
| RNF-005 | Migrações versionadas e seguras | `data/local/db` | `Migrations`, `app/schemas/` | Schema versionado | `MigrationTestHelper` | Não iniciado |
| RNF-006 | Evitar carga histórica desnecessária | `data/local/dao` | Consultas com `status` e `LIMIT` | `tasks`, `execution_sessions`, `tool_history` | Dataset sintético | Não iniciado |
| RNF-007 | Consultas otimizadas e índices | `data/local/entity` | Índices compostos (Seção 6.4) | `tasks`, `subtasks`, `execution_sessions`, `tool_history` | `EXPLAIN QUERY PLAN` | Não iniciado |
| RNF-008 | Sem operações pesadas na Main thread | `data/`, `application/` | `Dispatchers.IO/Default` | — | `StrictMode` (debug) | Não iniciado |
| RNF-009 | Sem perda em falhas de IA/rede | `feature/`, `application/usecase/`, `domain/model/` | `UiState` selado | — | Testes de erro IA | Não iniciado |
| RNF-010 | Backup e restauração | `data/export`, `application/usecase/backup`, `feature/settings` | `BackupJsonCodec`, `RestoreBackupUseCase` | Todas as tabelas | Ciclo export → wipe → restore | Não iniciado |
| RNF-011 | Separação domínio × aplicação × infraestrutura | `domain/`, `application/`, `data/`, `feature/`, `app/` | Clean Architecture + MVVM + UDF (`ADR-001`) | — | `ArchitectureTest` (`ARQ-001`..`ARQ-012`) | Não iniciado |
| RNF-012 | Testes automatizados para regras críticas | `app/src/test` | Suítes JUnit/Robolectric | — | `./gradlew testDebugUnitTest` | Não iniciado |
| RNF-013 | Tratar permissões e erros de transcrição | `feature/compiler`, `application/usecase/tools`, `domain/port`, `data/speech` | `TranscribeVoiceUseCase`, `SpeechTranscriber`, `AndroidSpeechTranscriber` | — | Testes permissão/erro/API | Não iniciado |
| RNF-014 | Provedor IA substituível | `domain/port`, `data/ai` | `AiProvider` | — | Teste troca de `FakeAiProvider` | Não iniciado |
| RNF-015 | Integridade diante de falhas/crashes | `data/local` | `@Transaction`, WAL, `foreign_keys=ON`, FKs compostas | Todas as tabelas | Testes rollback + Teste G | Não iniciado |
| RNF-016 | Persistência e longevidade multi-ano | `data/local`, `data/export` | UUID, dual-date, `ON DELETE SET NULL`/`RESTRICT`, backup | Todas as tabelas | Dataset 30k + migração | Não iniciado |
| RNF-017 | IA segura, validada e sem chave hardcoded | `data/ai` | `SchemaValidators`, Play Integrity / Keystore | `tool_history` | Audit código + testes JSON | Não iniciado |
| RNF-018 | Transcrição `pt-BR` revisável | `feature/compiler`, `application/usecase/tools`, `domain/port`, `data/speech` | `TranscribeVoiceUseCase`, `SpeechTranscriber`, `AndroidSpeechTranscriber` | — | Testes máquina de estados | Não iniciado |
| RN-001 | Magic ToDo é fonte principal | `data/repository` | `TaskRepository` | `tasks` | Integração | Não iniciado |
| RN-002 | Taskmaster não duplica tarefas | `feature/taskmaster`, `application/usecase/taskmaster` | `TaskmasterViewModel`, `ObserveAvailableTasksUseCase` | `tasks` | Integração **Teste F** | Não iniciado |
| RN-003 | Ocorrência recorrente independente | `application/usecase/recurrence` | `MaterializeRecurrencesUseCase` | `tasks`, `subtasks` | **Teste B** | Não iniciado |
| RN-004 | Definição não é executável | `data/local` | `recurrence_rules` ≠ `tasks` | `recurrence_rules`, `tasks` | Room query Taskmaster | Não iniciado |
| RN-005 | Conclusão não afeta outras ocorrências | `application/usecase/taskmaster` | `CompleteTaskUseCase` | `tasks` | **Teste B** | Não iniciado |
| RN-006 | Subtarefas reproduzidas a cada ocorrência | `application/usecase/recurrence` | Clonagem topológica | `recurrence_template_subtasks` → `subtasks` | **Teste A** | Não iniciado |
| RN-007 | Edição futura não reescreve histórico | `data/repository` | `revision` + snapshot | `recurrence_rules`, `tasks`, `subtasks` | **Teste C** | Não iniciado |
| RN-008 | Revisão obrigatória no Compiler | `feature/compiler` | `ReviewDraftsSheet` | `tasks` | UI/Integração | Não iniciado |
| RN-009 | Estimativa é previsão, não prazo rígido | `feature/taskmaster` | `FocusTimerCard` | `tasks.estimate_minutes` | Unit/UI | Não iniciado |
| RN-010 | IA não substitui dados automaticamente | `feature/*`, `application/usecase/`, `domain/port`, `data/ai` | Confirmação/preview explícito | Todas | Testes de fluxo | Não iniciado |
| RN-011 | Compartilhamento só por integrações definidas | `feature/*` | Rotas string estruturadas | — | Review de navegação | Não iniciado |
| RN-012 | Independência de IA para tarefas locais | `feature/magictodo`, `feature/taskmaster`, `application/usecase/`, `data/local` | Offline-first Room | `tasks`, `subtasks` | Teste `DisabledOfflineProvider` | Não iniciado |
| CA-001 | Criar, editar e excluir tarefas | `feature/magictodo`, `application/usecase/todo` | `MagicToDoScreen`, `CreateTaskUseCase`, `UpdateTaskUseCase` | `tasks` | Room + UI | Não iniciado |
| CA-002 | Decompor tarefas e editar subtarefas | `feature/magictodo`, `application/usecase/todo` | `DecomposeTaskUseCase` | `subtasks` | Integração + UI | Não iniciado |
| CA-003 | Reordenar tarefas e filtros | `feature/magictodo`, `application/usecase/todo` | `TaskLazyList`, `CategoryFilterBar` | `tasks` | Room + UI | Não iniciado |
| CA-004 | Estimar individualmente e em conjunto | `feature/magictodo`, `feature/estimator`, `application/usecase/todo` | `EstimateTask/BatchUseCase` | `tasks` | Integração | Não iniciado |
| CA-005 | Executar no Taskmaster e atualizar ToDo | `feature/taskmaster`, `application/usecase/taskmaster` | `CompleteTaskUseCase` | `tasks`, `execution_sessions` | Integração + **Testes F, J e L** | Não iniciado |
| CA-006 | Utilizar as 9 ferramentas | `feature/*`, `application/usecase/` | 9 telas + casos de uso | Todas | Suíte UI/Integração | Não iniciado |
| CA-007 | Enviar do Compiler ao Magic ToDo | `feature/compiler`, `application/usecase/tools` | `ReviewDraftsSheet`, `SendCompiledTasksUseCase` | `tasks`, `subtasks` | Integração | Não iniciado |
| CA-008 | Transcrever fala no Compiler | `feature/compiler`, `application/usecase/tools`, `domain/port`, `data/speech` | `TranscribeVoiceUseCase`, `SpeechTranscriber`, `AndroidSpeechTranscriber` | Efêmero | `FakeSpeechTranscriber` + device | Não iniciado |
| CA-009 | Criar recorrentes com subtarefas | `feature/magictodo`, `application/usecase/recurrence` | `RecurrenceConfigSheet`, `ConvertToRecurringUseCase` | `recurrence_rules`, `recurrence_template_subtasks` | **Teste A** | Não iniciado |
| CA-010 | Ocorrências sem duplicação | `application/usecase/recurrence` | `UNIQUE` + `INSERT OR IGNORE` + cursor exclusivo | `tasks` | **Testes A, E e H** | Não iniciado |
| CA-011 | Independência das ocorrências | `application/usecase/recurrence` | Snapshot de subtarefas | `tasks`, `subtasks` | **Teste B** | Não iniciado |
| CA-012 | Atualizar futuras sem alterar histórico | `application/usecase/recurrence`, `data/repository` | `revision` (conteúdo) × nova série (agendamento) | `recurrence_rules`, `tasks`, `subtasks` | **Testes C e K** | Não iniciado |
| CA-013 | Executar recorrentes no Taskmaster | `feature/taskmaster`, `application/usecase/taskmaster` | `TaskmasterScreen`, `TaskmasterSessionUseCases` | `tasks`, `execution_sessions` | **Testes F e L** | Não iniciado |
| CA-014 | Preservar dados após reinício | `data/local` | `AppDatabase` em arquivo | Todas | **Teste E** | Não iniciado |
| CA-015 | Restaurar backup corretamente | `application/usecase/backup`, `data/export` | `RestoreBackupUseCase` | Todas | Ciclo export → wipe → restore | Não iniciado |
| CA-016 | Migrações sem perda | `data/local/db` | `Migrations` | Todas | `MigrationTestHelper` | Não iniciado |
| CA-017 | Funções básicas sem IA | `feature/magictodo`, `feature/taskmaster`, `application/usecase/`, `domain/port` | `DisabledOfflineProvider` | `tasks`, `subtasks` | Teste modo offline | Não iniciado |
| Testes A–L | Recorrência (A–F), FK composta (G), reagendamento (H), catch-up/`max_occurrences` (I), conclusão direta sem sessão (J), troca de agendamento (K) e sessão aberta em exclusão/regras (L) | `application/usecase/recurrence`, `data/local`, `feature/taskmaster` | `MaterializeRecurrencesUseCase`, `CompleteTaskUseCase` | `recurrence_rules`, `tasks`, `subtasks`, `execution_sessions` | `RecurrenceSpecTest` | Não iniciado |

### 12.2. Matriz de rastreabilidade arquitetural (`ARQ-001`..`ARQ-012`)

> Regras arquiteturais possuem identificadores próprios (`ARQ-*`), separados dos requisitos funcionais (`RF-*`), não funcionais (`RNF-*`), regras de negócio (`RN-*`) e critérios de aceitação (`CA-*`).

| ID | Camadas envolvidas | Regra de dependência | Violação impedida | Teste arquitetural (`ArchitectureTest`) | Etapas | Critério de aceitação |
|---|---|---|---|---|---|---|
| **ARQ-001** | `domain/` | Depende apenas de Kotlin stdlib, `kotlinx.coroutines`, `java.time` e `core/common/` | Acoplar regras de negócio a Android SDK, Compose, Room, Retrofit, OkHttp, Moshi, Firebase ou camadas externas | `domainMustRemainPure` | 1–6 | Zero imports externos/de camada em `domain/` |
| **ARQ-002** | `application/` | Depende apenas de `domain/`, `core/common/` e `kotlinx.coroutines` | Casos de uso dependerem de Compose, Android UI/`Context`/`View`, Room, `data/`, `feature/` ou `app/` | `applicationMustNotDependOnUiOrData` | 1–6 | Casos de uso sem dependência de UI ou infraestrutura |
| **ARQ-003** | `feature/`, `core/designsystem/`, `core/ui/` | **Allowlist explícita:** `application/`, `domain/model/`, `core/common/`, `core/designsystem/`, `core/ui/`, Kotlin stdlib, `kotlinx.coroutines`, Compose/Material 3 e Android UI | Telas ou `ViewModel`s importarem qualquer pacote fora da allowlist — incluindo `data/*`, `domain/repository/*`, `domain/port/*`, `domain/service/*`, Room, DAOs, DataStore, Retrofit, OkHttp, Firebase, `android.speech.*` ou impls concretas de IA/transcrição | `presentationMustNotAccessData` (allowlist + denylist) | 1–6 | 100% dos imports de `Presentation` dentro da allowlist e zero imports proibidos |
| **ARQ-004** | `data/` | Depende de `domain/`, `core/common/` e frameworks de infraestrutura | Camada de dados importar Compose, `ViewModel`, `feature/`, `application/` ou `app/` | `dataMustOnlyDependOnDomain` | 1–6 | Implementações isoladas cumprindo contratos de `domain/` |
| **ARQ-005** | `feature/<X>` × `feature/<Y>` | Comunica-se via `application/`, `domain/model/` e navegação em `app/` | Imports diretos e acoplamento horizontal entre features distintas | `featuresMustBeIsolated` | 1–6 | Zero arestas de código entre pacotes `feature/*` distintos |
| **ARQ-006** | `data/local/dao/` | DAOs acessados somente por `data/local/db/` e `data/repository/` | Vazamento de `@Dao`/`*Dao` para `domain/`, `application/`, `feature/` ou `app/` | `daosRestrictedToDataLayer` | 1–6 | Zero referências a DAOs fora da camada `data/` |
| **ARQ-007** | `application/usecase/` | `*UseCase` depende apenas de `domain/` e `core/common/` | Casos de uso criados fora de `application/usecase/` ou acoplados a UI/`data/` | `useCasesRestrictedToApplication` | 1–6 | Orquestração centralizada e testável exclusivamente em `application/usecase/` |
| **ARQ-008** | `feature/*` (`*ViewModel`) | **Allowlist interna:** `application/usecase/`, `domain/model/`, `core/common/`, `ViewModel`, `StateFlow` imutável e `kotlinx.coroutines` | `*ViewModel` fora de `feature/`, qualquer dependência fora da allowlist (incl. `data/`, `domain/repository/`, `domain/port/`, `domain/service/`, DAOs), `MutableStateFlow` público ou regras/casos de uso no ViewModel | `viewModelsFollowMvvmUdf` (allowlist + revisão) | 1–6 | UDF garantido (`StateFlow` imutável) e dependências restritas a `Application` + `domain/model` |
| **ARQ-009** | `core/common/` | Depende apenas de Kotlin stdlib, `kotlinx.coroutines` e `java.time` | Utilitários base dependerem de Android/AndroidX ou de qualquer camada do app | `coreCommonMustRemainPure` | 1–6 | Núcleo utilitário 100% puro e reutilizável |
| **ARQ-010** | `app/` (Composition Root) | Único pacote autorizado a conectar `feature/`, `application/`, `domain/`, `data/` e `core/` | Outros pacotes combinarem `feature/` + `data/`, instanciarem infraestrutura fora de `AppContainer` ou abrigarem regras de negócio em `app/` | `onlyAppIsCompositionRoot` + revisão | 1–6 | Somente `app/` compõe implementações concretas e inicializa o app |
| **ARQ-011** | `data/repository/` e adaptadores em `data/` | Implementações de `domain/repository/*` residem em `data/repository/`; adaptadores de `domain/port/*` em `data/{ai,speech,export}/` | Implementações concretas de repositório ou porta criadas em `domain/`, `application/`, `feature/` ou `app/` | `repositoryAndPortImplementationsInData` | 1–6 | 100% das implementações concretas confinadas à camada `data/` |
| **ARQ-012** | Todas as camadas e `feature/*` | Grafo direcionado acíclico (DAG) entre pacotes de camada e entre subpacotes de `feature/` | Ciclos de dependência bidirecionais entre camadas ou entre features | `architectureMustBeAcyclic` | 1–6 | Zero ciclos detectados no grafo de dependências |

---

## 13. Riscos, decisões arquiteturais (ADRs) e pendências

### 13.1. Decisões arquiteturais propostas (ADRs)

| ADR | Decisão proposta | Alternativas consideradas | Justificativa | Impacto |
|---|---|---|---|---|
| **ADR-001** | **Consolidada:** **Clean Architecture pragmática + MVVM + UDF** em **módulo único `:app`**, com `app/` como único Composition Root, `domain/` e `core/common/` puros e isolamento entre `feature/*` (sem MVC nem padrões concorrentes) | Multi-módulo Gradle desde o dia 1; MVC simples sem domínio; Clean MVVM genérico com `app/` dentro de Presentation | Preserva princípios de engenharia do AppFlowy (isolamento, testabilidade, local-first) sem overhead prematuro de Gradle multi-módulo para app pessoal | Builds rápidos; contrato único e verificável; fatiamento futuro viável se crescer |
| **ADR-002** | Separar `recurrence_rules` + `recurrence_template_subtasks` de `tasks`, convertendo `T0` em `occurrence_index = 1`, distinguindo `occurrence_date` (imutável) × `due_date` (editável) e usando tombstone `DELETED` | Clonar última concluída; manter regra virtual sem materializar subtarefas | Garante independência, histórico imutável, idempotência no SQLite e edição futura determinística | Duas colunas de data distintas e tombstone sem subtarefas |
| **ADR-003** | `due_date`/`due_time` opcionais em tarefas avulsas (obrigatórios em ocorrências recorrentes) e `priority` com padrão `NONE` invisível | Omitir datas como no Magic ToDo web | Resolve a divergência Magic ToDo web × Taskmaster Android (`RF-004.8`, `RF-010`) sem poluir visualmente tarefas simples | Fidelidade visual ao Goblin Tools preservada quando sem prazo/prioridade |
| **ADR-004** | UUID v4 (`TEXT`) como PK + datas duais (`epoch_ms` UTC + `local_date` `YYYY-MM-DD` + `timezone_id`) | `Long` autoincremento; apenas `epoch_ms` | Evita colisões em backup/restore e bugs de DST na virada do dia | Negligenciável em escala pessoal |
| **ADR-005** | Porta `AiProvider` multi-provedor; se Firebase AI Logic for adotado, preferir **Play Integrity** (+ Debug local) em vez de `reCAPTCHA Enterprise` (Preview no Android) | Acoplar SDK direto na UI; manter reCAPTCHA Preview como padrão | Atende `RNF-014`/`RNF-017` e reduz risco de quebra por ciclo agressivo do SDK reCAPTCHA Mobile | Exige decisão humana sobre provedor/conta (Seção 13.4) |
| **ADR-006** | Porta `SpeechTranscriber` com `SpeechRecognizer` nativo (`pt-BR`), tratando offline e parciais como **não garantidos** | Prometer offline/pontuação garantidos; embutir `whisper.cpp` na v1 | Zero aumento no APK; arquitetura preparada para plugar STT remoto se necessário | Experiência varia conforme motor do dispositivo |
| **ADR-007** | Exportação/Backup v1 via SAF: **JSON próprio versionado + SHA-256**, **Markdown**, **iCal (`VTODO`/`VEVENT`)**, **CSV Todoist**, Copiar e Imprimir | Escrita direta em `/sdcard`; replicar `.goblin` proprietário sem doc | Respeita políticas Android e cobre casos úteis sem manter integrações sem demanda | Serializadores Notion/Asana/TickTick/Amazing Marvin ficam fora da v1 |
| **ADR-008** | Undo/Redo via `UndoRedoStack` (Command Pattern em memória, limite 30) | Event Sourcing persistido | Resolve `RF-001.19` com simplicidade e sem tabela de eventos crescente | Pilha reseta ao encerrar processo |
| **ADR-009** | **Consolidada:** manter `Moshi` (já ativo com KSP) para JSON e usar **rotas string estruturadas** no `navigation-compose` | Adicionar plugin `kotlinx-serialization` | Evita duas bibliotecas de serialização e mudanças extras no Gradle | Sem plugin extra de compilação |
| **ADR-010** | **Consolidada:** `execution_sessions` criada **somente** pelo Taskmaster (conclusão direta no Magic ToDo não gera sessão artificial); resolução transacional obrigatória de `RUNNING`/`PAUSED` antes de exclusão/tombstone/regra; `ON DELETE SET NULL` + snapshots e `ON DELETE RESTRICT` em `task_lists` | Criar sessões de duração zero no Magic ToDo; manter `execution_history` separada com `ON DELETE CASCADE` | Garante retomada real pós-*process death*, histórico fiel apenas ao que foi executado no Taskmaster e zero sessões órfãs | Um único modelo de execução coerente entre timer e histórico |
| **ADR-011** | **Consolidada:** `lookaheadDays = 0`, `MAX_CATCHUP_OCCURRENCES = 30`, `max_occurrences` comparado a `occurrence_index` lógico por série, **alteração de conteúdo** atualiza a regra (`revision+1`), **alteração de agendamento** encerra a série antiga e cria nova (`previous_rule_id`/`replaced_by_rule_id`) com cursores/contadores próprios, e FKs compostas nas árvores de subtarefas | Reescrever `start_date`/`frequency` na mesma regra misturando históricos; usar `generated_count` para encerrar | Evita poluir listas, impede lacunas/mistura de séries e garante integridade referencial no SQLite | Linhagem clara entre séries substituídas e gestão em *"Séries recorrentes"* |
| **ADR-012** | **Consolidada:** proteger automaticamente `ARQ-001`..`ARQ-012` com **Konsist** em JUnit 4 (`0.18.1` estável em JDK 17+ ou `0.17.3` se Java 11+) desde a Etapa 1; **ArchUnit `1.5.1` (`archunit-junit4`)** como fallback oficial por bytecode JVM | Revisão apenas manual; depender de beta `1.0.0-beta.1` sem validar estabilidade; criar módulos Gradle apenas para barrar imports | Garante que violações arquiteturais quebrem o CI/testes imediatamente sem overhead de multi-módulo | Suite `app/src/test/java/com/example/architecture/ArchitectureTest.kt` executada em `./gradlew :app:testDebugUnitTest` em todas as etapas |

### 13.2. Classificação epistemológica (Fatos × Decisões × Hipóteses)

- **Fatos verificados nesta execução:**
  - Estrutura real do repositório, versões em `gradle/libs.versions.toml` (`Kotlin 2.4.21`, `JUnit 4.13.2`, `AGP 9.1.1`, `Gradle 9.3.1`, `compileOptions = JavaVersion.VERSION_11`), presença de `firebase-ai`, `firebase-appcheck-recaptcha` e `firebase-appcheck-debug` no template, e ausência de `README.md` prévio.
  - Documentação oficial do **Konsist** (`0.17.3` Java 11+; `0.18.1` estável e `1.0.0-beta.1` Java 17+; suporte nativo a JUnit 4 e Kotlin `2.3.x`/`2.4.x` via `kotlin-compiler-embeddable`) e do **ArchUnit** (`1.5.1`, bytecode JVM via ASM, compatível com Java 11 bytecode e JUnit 4).
  - Documentação oficial do **Firebase App Check**: Play Integrity é o provedor padrão/recomendado no Android; **reCAPTCHA Enterprise** está em *Preview* no Android (sem SLA e sujeito ao ciclo do reCAPTCHA Mobile SDK); Debug provider é apenas para dev local.
  - Documentação oficial do **Android `SpeechRecognizer`**: `isOnDeviceRecognitionAvailable` exige API 31+, `EXTRA_PREFER_OFFLINE` é apenas preferência (não garantia) e `EXTRA_PARTIAL_RESULTS` pode ser ignorado pelo serviço.
  - Documentação pública do **Goblin Tools**: 9 ferramentas, botão *Prioritize* na web, ausência de `due_date` no Magic ToDo web, menção a *deadlines* no Taskmaster Android, templates embutidos na web e customizados/histórico (50 itens)/tons personalizados no Pro.
- **Decisões arquiteturais consolidadas (ADR-001 a ADR-012):** prontas para revisão e aprovação técnica.
- **Hipóteses a validar na implementação:**
  - Comportamento interno de datas e níveis de prioridade no app Android pago oficial do Goblin Tools (não inspecionável publicamente).
  - Qualidade e suporte offline real do `SpeechRecognizer` em `pt-BR` no aparelho físico do proprietário.
  - Volume real de dados após anos de uso (Seção 9.1 é apenas dimensionamento estimado, **não** medição).

### 13.3. Riscos técnicos identificados

| Risco | Prob. | Impacto | Mitigação planejada |
|---|---|---|---|
| **R1:** Exposição acidental de API key em APK (`BuildConfig` / código) | Média | Alto | Firebase AI Logic + App Check *enforced* ou BYOK em `Android Keystore`; zero chave hardcoded (`RNF-017`). |
| **R2:** Fragilidade de `firebase-appcheck-recaptcha` (*Preview* no Android) ou limitações de Play Integrity em *sideload* | Média | Médio | Substituir por Play Integrity caso Firebase seja escolhido; validar comportamento em instalação local antes de ativar enforcement. |
| **R3:** Respostas inconsistentes ou malformadas de LLMs em `pt-BR` | Alta | Médio | Prompts restritivos + schema JSON + validadores + revisão obrigatória + botão de regerar. |
| **R4:** Ausência de offline/parciais/pontuação no `SpeechRecognizer` `pt-BR` do aparelho | Média | Médio | UI independente de parciais; checagem API 31+ para on-device; porta `SpeechTranscriber` pronta para STT remoto opcional. |
| **R5:** Duplicação ou perda de ocorrências recorrentes / corrupção de árvore | Baixa | Alto | `UNIQUE(recurrence_rule_id, occurrence_date)` + `INSERT OR IGNORE` + cursor exclusivo (`scheduled_cursor_date`) + tombstone `DELETED` + FKs compostas + Testes A–L. |
| **R6:** Explosão de ocorrências atrasadas após meses sem uso | Baixa | Médio | `MAX_CATCHUP_OCCURRENCES = 30` + `catchup_skipped_through_date` + ação manual de recuperação. |
| **R7:** Migração futura quebrando histórico antigo | Média | Alto | `exportSchema = true`, `MigrationTestHelper`, sem `fallbackToDestructiveMigration()` em release e backup JSON SHA-256. |
| **R8:** Crescimento de `tool_history` / `execution_sessions` | Baixa | Baixo | Consultas paginadas sob demanda e limpeza manual opcional. |
| **R9:** `RECORD_AUDIO` negada permanentemente | Média | Baixo | Fallback manual completo no Compiler + explicação e atalho para ajustes do SO. |
| **R10:** Incompatibilidade de JDK/parser no Konsist ou lógica de negócio disfarçada em stdlib nos ViewModels | Baixa | Médio | Validar Konsist `0.18.1` (JDK 17+) ou `0.17.3` (Java 11+) logo na Etapa 1; fallback oficial `archunit-junit4` (`1.5.1`) + revisão técnica por etapa. |

### 13.4. Pendências humanas restantes (decisões exclusivas do proprietário)

As decisões técnicas resolvidas por engenharia (arquitetura em módulo único, `Moshi` + rotas string, `execution_sessions`, FKs compostas, `lookaheadDays = 0`, `MAX_CATCHUP_OCCURRENCES = 30`, `ON DELETE SET NULL`/`RESTRICT`, formatos v1 e política de App Check) foram **consolidadas nos ADRs acima**. Restam somente decisões que dependem de preferência ou autorização do proprietário:

1. **[Exigida antes da Etapa 3] Provedor de IA inicial e gestão de conta/custo (`ADR-005`):** escolher se a primeira implementação usará **(a) Firebase AI Logic** (vinculando projeto Firebase próprio), **(b) BYOK / modelo local (ex.: Ollama na LAN ou chave pessoal inserida em runtime)** ou **(c) ambos**. *Não bloqueia as Etapas 1 e 2.*
2. **[Exigida antes da Etapa 6] Privacidade e custo da transcrição `pt-BR` no Compiler (`ADR-006`):** confirmar se aceita iniciar com `SpeechRecognizer` nativo (zero custo, sujeito às limitações do aparelho) ou se deseja incluir opção de envio de áudio a um STT remoto. *Não bloqueia as Etapas 1 a 5.*
3. **[Desejável até a Etapa 2] Exportações extras de terceiros (`ADR-007`):** confirmar se precisa adicionar algum formato além de JSON, Markdown, iCal (`VTODO`/`VEVENT`), CSV Todoist, Copiar e Imprimir (ex.: Notion, Asana, TickTick ou Amazing Marvin). *Não bloqueia a Etapa 1.*
4. **Identidade do aplicativo e preferência de prazos (`ADR-003`):**
   - **4a. [Resolvida na Etapa 1]** `app_name = "Goblin's Brain"` e `applicationId = "com.symon0750.goblinsbrain"` definidos e aplicados (`namespace = "com.example"` mantido).
   - **4b. [Não bloqueia a Etapa 1]** caso utilize o Goblin Tools Android oficial, sinalizar antes da Etapa 2 se algum comportamento de prazo/prioridade deve divergir do `ADR-003`.
5. **[Resolvida na Etapa 1]** Especificação `README.md` v1.3 aprovada e **Etapa 1 concluída** (incluindo `ARQ-001`..`ARQ-012` verificados com `Konsist 0.18.1`).

---

## 14. Referências oficiais

- Especificação Funcional original preservada neste repositório: `public/assets/aistudio/especificacao_funcional_goblin_android_v0.1_129db9e6.md`
- Goblin Tools: https://goblin.tools/
- Magic ToDo: https://goblin.tools/ToDo
- Formalizer: https://goblin.tools/Formalizer
- Judge: https://goblin.tools/Judge
- Taskmaster: https://android.goblin.tools/Taskmaster
- Professor: https://goblin.tools/Professor
- Consultant: https://goblin.tools/Consultant
- Estimator: https://goblin.tools/Estimator
- Compiler: https://goblin.tools/Compiler
- Chef: https://goblin.tools/Chef
- Goblin Tools no Google Play: https://play.google.com/store/apps/details?id=com.goblintools
- AppFlowy (referência de engenharia): https://github.com/appflowy-io/appflowy
- Firebase AI Logic & App Check (Android): https://firebase.google.com/docs/ai-logic / https://firebase.google.com/docs/app-check/android/play-integrity-provider
- Android `SpeechRecognizer` & `RecognizerIntent`: https://developer.android.com/reference/android/speech/SpeechRecognizer / https://developer.android.com/reference/android/speech/RecognizerIntent
- Konsist (testes de arquitetura Kotlin): https://github.com/LemonAppDev/konsist / https://docs.konsist.lemonappdev.com/
- ArchUnit (fallback de testes arquiteturais por bytecode JVM): https://www.archunit.org/

---

**Próximo passo:** Etapa 1 concluída e validada (`29/29` testes verdes, schema Room `1.json` exportado, `Konsist 0.18.1` operacional). Aguardando autorização para iniciar a **Etapa 2** (núcleo local do Magic ToDo sem IA e sem recorrência); as decisões de IA (`Pendência 1`) e transcrição (`Pendência 2`) continuam necessárias apenas antes das Etapas 3 e 6, respectivamente.
