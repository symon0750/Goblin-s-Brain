# Especificação Funcional — Aplicativo Pessoal Android

**Versão:** 0.1  
**Estado:** Pré-implementação  
**Plataforma:** Android nativo  
**Referência de produto:** Goblin Tools  
**Referência de engenharia:** AppFlowy  

## 1. Identidade e objetivo

O aplicativo será uma reprodução funcional do Goblin Tools, destinada exclusivamente ao uso pessoal, com duas extensões:

1. Tarefas recorrentes, incluindo a reprodução das subtarefas em cada ocorrência.
2. Transcrição de voz dentro do Compiler.

O objetivo é disponibilizar as nove ferramentas do Goblin Tools em um único aplicativo Android nativo, mantendo seus comportamentos, fluxos e integração entre ferramentas.

### 1.1. Referências e responsabilidades

| Referência | Responsabilidade |
|---|---|
| Goblin Tools | Referência direta do produto, funcionalidades, interface e experiência. |
| AppFlowy | Referência de engenharia, arquitetura, organização, persistência e manutenção. |
| Atoms | Referência exclusiva para o conceito de tarefas recorrentes e repetição das subtarefas. |
| Wispr Flow | Referência exclusiva para transcrição de voz no Compiler. |

### 1.2. Restrições do projeto

- Aplicativo exclusivamente Android.
- Desenvolvimento nativo com Kotlin e Jetpack Compose.
- Persistência local com Room/SQLite.
- Uso individual.
- Sem autenticação ou colaboração multiusuário.
- Sem versão web, PWA, desktop ou iOS.
- Sem sistema independente de hábitos.
- Sem recursos de ditado global ou teclado flutuante.
- Sem módulos adicionais que não façam parte do escopo definido.

A arquitetura deverá permitir evolução e manutenção por muitos anos, sem introduzir complexidade que não tenha justificativa funcional ou técnica.

## 2. Estrutura funcional

O aplicativo deverá disponibilizar as seguintes nove ferramentas:

1. **Magic ToDo:** gerenciamento, organização e decomposição de tarefas.
2. **Formalizer:** transformação de textos conforme tom e estilo.
3. **Judge:** interpretação do tom e da emoção de mensagens.
4. **Taskmaster:** execução orientada de tarefas, uma por vez.
5. **Professor:** explicações de assuntos com exemplos e nível de profundidade ajustável.
6. **Consultant:** análise de opções, vantagens, desvantagens e recomendações.
7. **Estimator:** estimativa aproximada da duração de atividades.
8. **Compiler:** transformação de pensamentos desorganizados em ações.
9. **Chef:** criação de receitas a partir de ingredientes e contexto informado.

As ferramentas deverão ser acessíveis por navegação simples, seguindo a organização do Goblin Tools.

## 3. Requisitos funcionais detalhados

### RF-001 — Magic ToDo

**Objetivo:** permitir a criação, organização, decomposição e acompanhamento de tarefas.

Funcionalidades:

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

Os recursos de exportação deverão contemplar formatos úteis, especialmente JSON para backup, Markdown e iCalendar. Outros formatos de exportação apresentados pelo Goblin deverão ser avaliados no planejamento técnico.

Detalhes:

- A intensidade do Spiciness deverá influenciar a quantidade de etapas sugeridas pela IA.
- O detalhamento poderá ser ajustado sem precisar reconstruir a lista inteira.
- As tarefas deverão manter sua hierarquia de subtarefas.
- Operações de exclusão e limpeza deverão ter confirmação ou possibilidade de desfazer, conforme o comportamento de referência.

### RF-002 — Formalizer

**Objetivo:** reformular textos conforme o estilo ou tom desejado.

Funcionalidades:

- Campo para inserir texto.
- Seleção do tom desejado.
- Conversão do texto.
- Ajuste da intensidade do estilo (Spiciness).
- Geração de novas versões.
- Favoritar tons.
- Comparar diferentes tons lado a lado.
- Retornar da comparação para o modo individual.
- Copiar o resultado.
- Permitir modificação do texto e nova transformação.

### RF-003 — Judge

**Objetivo:** analisar a interpretação emocional de uma mensagem.

Funcionalidades:

- Inserção de uma mensagem.
- Análise de emoção, intenção e tom.
- Apresentação da interpretação.
- Opção de sugerir uma resposta.
- Continuação da análise por meio de interações sucessivas.

A análise deverá diferenciar interpretação provável de certeza sobre a intenção de outra pessoa.

### RF-004 — Taskmaster

**Objetivo:** auxiliar na execução das tarefas do Magic ToDo, conduzindo o usuário por uma tarefa de cada vez.

Funcionalidades:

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

O temporizador deverá apresentar o progresso da execução, sem impedir que o usuário interrompa ou retome uma atividade.

### RF-005 — Professor

**Objetivo:** explicar assuntos de maneira compreensível.

Funcionalidades:

- Campo para inserir assunto, conceito ou pergunta.
- Geração de explicação.
- Exemplos para facilitar o entendimento.
- Controle de profundidade e simplicidade.
- Possibilidade de solicitar novamente uma explicação.

### RF-006 — Consultant

**Objetivo:** auxiliar na tomada de decisões.

Funcionalidades:

- Campo para descrever a situação.
- Informações adicionais sobre o contexto.
- Análise de opções.
- Apresentação de prós e contras.
- Recomendação fundamentada nas informações recebidas.

### RF-007 — Estimator

**Objetivo:** estimar quanto tempo uma tarefa ou atividade poderá exigir.

Funcionalidades:

- Inserção de atividade.
- Ajuste de intensidade.
- Geração de estimativa.
- Nova geração de estimativa.
- Integração com as tarefas do Magic ToDo.

A estimativa deverá ser armazenada quando o usuário solicitar sua aplicação a uma tarefa.

### RF-008 — Compiler

**Objetivo:** transformar pensamentos desorganizados em ações executáveis.

Funcionalidades:

- Campo amplo para inserir pensamentos.
- Processamento do texto pela IA.
- Identificação de ações executáveis.
- Organização das ações em uma lista.
- Revisão dos resultados.
- Envio das tarefas ao Magic ToDo.

**Extensão de transcrição de voz:**

- Disponibilizar botão de microfone dentro do Compiler.
- Capturar a fala do usuário.
- Transcrever a fala para texto.
- Inserir a transcrição no campo do Compiler.
- Permitir revisão e edição antes do processamento.
- Permitir cancelar a gravação.
- Preservar o texto já digitado ao iniciar ou cancelar uma gravação.

A transcrição será exclusivamente uma funcionalidade interna do Compiler. Não haverá integração com teclado, outras aplicações ou sistema de sobreposição do Android.

### RF-009 — Chef

**Objetivo:** sugerir receitas utilizando os ingredientes disponíveis.

Funcionalidades:

- Campo para inserir ingredientes.
- Campo para informações complementares.
- Informações sobre equipamentos disponíveis.
- Consideração da habilidade culinária.
- Geração de sugestão de receita.
- Envio do resultado ao Magic ToDo.

### RF-010 — Tarefas recorrentes

**Objetivo:** permitir que qualquer tarefa criada no Magic ToDo seja configurada para se repetir automaticamente, reproduzindo sua estrutura de subtarefas.

A recorrência deverá estar integrada ao Magic ToDo e ao Taskmaster, sem criar uma ferramenta ou lista independente.

#### RF-010.1 — Configuração

Uma tarefa poderá ser configurada para:

- Repetir diariamente.
- Repetir em dias específicos da semana.
- Repetir semanalmente.
- Repetir mensalmente.
- Repetir em um intervalo personalizado.

O usuário poderá estabelecer a data de início e, opcionalmente, a data de término ou quantidade de ocorrências.

#### RF-010.2 — Reprodução das subtarefas

Cada ocorrência deverá receber:

- O título da tarefa principal.
- A categoria.
- A estimativa de duração.
- A prioridade.
- A estrutura completa de subtarefas.
- As estimativas individuais das subtarefas, quando existentes.

Cada ocorrência será independente das demais.

#### RF-010.3 — Comportamento das subtarefas

- As subtarefas deverão ser reproduzidas com estado inicial não concluído.
- As alterações realizadas nas subtarefas de uma ocorrência específica não deverão modificar automaticamente as demais ocorrências.
- Quando o usuário modificar a estrutura original da tarefa recorrente, as alterações deverão ser aplicadas às próximas ocorrências, preservando o histórico anterior.

#### RF-010.4 — Edição e exclusão

O usuário deverá poder:

- Editar somente uma ocorrência.
- Editar a definição recorrente para as próximas ocorrências.
- Excluir uma ocorrência específica.
- Encerrar uma recorrência.
- Excluir definitivamente a definição e suas ocorrências futuras.

As ocorrências históricas concluídas deverão ser preservadas.

#### RF-010.5 — Atrasos e ocorrências não executadas

- Uma ocorrência não concluída deverá continuar disponível como atrasada.
- A chegada de uma nova data de repetição não deverá concluir, excluir ou substituir automaticamente uma ocorrência anterior.
- O sistema deverá manter as ocorrências individualizadas e permitir que sejam concluídas, ignoradas ou excluídas explicitamente.

#### RF-010.6 — Integração com Magic ToDo e Taskmaster

**Magic ToDo:**

- A definição recorrente pertence à tarefa original.
- As ocorrências são apresentadas na lista à qual a tarefa pertence.
- O gerenciamento da recorrência acontece nessa ferramenta.
- O histórico das ocorrências concluídas permanece consultável.

**Taskmaster:**

- As ocorrências disponíveis também podem ser executadas no Taskmaster.
- Cada ocorrência constitui uma tarefa independente.
- As subtarefas poderão ser executadas individualmente.
- As estimativas deverão alimentar o temporizador.
- A conclusão deverá atualizar a mesma ocorrência no Magic ToDo.
- As sugestões de próxima tarefa deverão considerar também as ocorrências recorrentes vencidas ou disponíveis.
- O Taskmaster não deverá criar ou administrar regras de recorrência.

#### RF-010.7 — Integridade

- Não gerar ocorrências duplicadas.
- Não perder ocorrências após reiniciar o aplicativo.
- Não modificar o histórico quando a definição recorrente for editada.
- Não permitir que a conclusão de uma ocorrência afete outra.
- Garantir que o processamento de recorrências seja idempotente.
- Não gerar indefinidamente ocorrências futuras sem necessidade.

As ocorrências futuras deverão ser calculadas e disponibilizadas conforme a necessidade, sem carregar todo o futuro no banco de dados.

## 4. Integração entre ferramentas

| Origem | Destino | Comportamento |
|---|---|---|
| Compiler | Magic ToDo | Enviar ações identificadas como tarefas. |
| Chef | Magic ToDo | Enviar o resultado como tarefa ou lista de etapas. |
| Magic ToDo | Estimator | Estimar duração de tarefas. |
| Estimator | Magic ToDo | Aplicar estimativa à tarefa selecionada. |
| Magic ToDo | Taskmaster | Disponibilizar tarefas para execução. |
| Taskmaster | Magic ToDo | Atualizar a conclusão da tarefa executada. |
| Formalizer | Compartilhamento | Copiar ou compartilhar resultado. |
| Judge | Resposta | Gerar sugestões de resposta. |
| Professor | Resultado | Apresentar explicação e exemplos. |
| Consultant | Resultado | Apresentar análise e recomendação. |

O compartilhamento entre ferramentas deverá manter a informação original sempre que possível, evitando que uma transformação por IA substitua dados sem autorização.

## 5. Recursos complementares

A adaptação deverá contemplar:

| Recurso | Implementação |
|---|---|
| Templates de tarefas | Armazenados localmente. |
| Histórico das ferramentas | Histórico local, consultável pelo usuário. |
| Compartilhamento de listas | Compartilhamento pelo mecanismo nativo do Android. |
| Tons personalizados | Configurações e exemplos personalizados locais. |
| Sincronização entre dispositivos | Não implementada nesta versão. |

## 6. Requisitos não funcionais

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

### RNF-016 — Persistência e longevidade

A aplicação deverá suportar anos de utilização e grandes quantidades de registros. Para isso, deverá considerar:

- Identificadores estáveis.
- Datas armazenadas em formato consistente.
- Separação entre definições recorrentes e ocorrências.
- Histórico de execução preservado.
- Migrações compatíveis.
- Índices para pesquisas e consultas frequentes.
- Exportação completa dos dados.
- Backup restaurável.
- Exclusão lógica ou mecanismos equivalentes quando necessários à preservação histórica.

Não é necessário carregar todo o histórico para apresentar uma lista atual. Consultas deverão ser limitadas ao contexto solicitado.

### RNF-017 — Inteligência artificial

As ferramentas que utilizam IA deverão:

- Trabalhar com entradas e saídas estruturadas quando necessário.
- Validar os resultados antes de alterar registros.
- Permitir revisão do usuário.
- Tratar erros de conexão, respostas inválidas e indisponibilidade do modelo.
- Não modificar dados automaticamente sem a ação correspondente.
- Manter suas integrações desacopladas do restante do aplicativo.

As chaves de API não poderão ser incorporadas diretamente ao código-fonte ou distribuídas em texto aberto dentro do APK.

### RNF-018 — Transcrição

A transcrição deverá respeitar o idioma português brasileiro, permitir revisão e manter o texto existente no Compiler.

A escolha entre reconhecimento de fala local e remoto deverá ser estudada na especificação técnica, considerando desempenho, precisão, disponibilidade e privacidade.

## 7. Regras de negócio fundamentais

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

## 8. Critérios de aceitação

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

### 8.1. Testes especiais de recorrência

- **Teste A — repetição normal:** uma tarefa com quatro subtarefas é repetida. A segunda ocorrência apresenta as mesmas quatro subtarefas, todas não concluídas.
- **Teste B — independência:** concluir a primeira ocorrência não conclui a segunda.
- **Teste C — modificação:** adicionar uma quinta subtarefa à definição afeta as próximas ocorrências, sem modificar as anteriores.
- **Teste D — atraso:** deixar uma ocorrência pendente até chegar a próxima data de repetição não apaga a ocorrência anterior.
- **Teste E — persistência:** encerrar e reabrir o aplicativo não gera ocorrências duplicadas nem perde o histórico.
- **Teste F — integração:** uma ocorrência pode ser iniciada e concluída pelo Taskmaster, com o estado atualizado no Magic ToDo.

## 9. Exclusões explícitas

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

A aplicação deverá concentrar-se nas nove ferramentas do Goblin Tools e nas duas extensões aprovadas.

## 10. Questões que precisam de validação técnica

Há uma particularidade na referência: a página oficial do Magic ToDo informa que suas tarefas web não possuem datas de vencimento, enquanto a descrição oficial do Taskmaster menciona sugestões baseadas em prazos.

A especificação exige datas de vencimento para que as sugestões do Taskmaster funcionem adequadamente e para permitir o gerenciamento das tarefas recorrentes.

O planejamento técnico deverá registrar essa diferença, verificar o comportamento da referência Android disponível e propor uma solução fundamentada, sem simplesmente ignorar a funcionalidade.

Também deverá investigar a estratégia de transcrição de português brasileiro e a forma segura de integrar os serviços de IA.

## 11. Referências oficiais consultadas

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
- AppFlowy: https://github.com/appflowy-io/appflowy

---

**Estado da especificação:** proposta funcional inicial. As decisões técnicas, diagramas, modelo de dados, rastreabilidade e plano de implementação serão produzidos após análise do AI Studio e revisão humana. Nenhuma implementação está autorizada nesta etapa.
