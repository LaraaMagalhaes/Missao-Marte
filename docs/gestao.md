# Gestão do projeto

## GitHub Project

Crie um Project (modelo *Board*) ligado a este repositório.

| Configuração | Valor |
| --- | --- |
| Colunas (campo Status) | Backlog, Em andamento, Em revisão, Concluído |
| Campo `Sprint` (Iteration) | Sprint 1: 03–08/11 · Sprint 2: 09–15/11 · Sprint 3: 16–22/11 · Sprint 4: 23–29/11 · Sprint 5: 30/11–03/12 |
| Milestones | `Fase 1` a `Fase 7`, com vencimento no fim da sprint de cada fase |
| Rótulos | `tipo:analise`, `tipo:desenvolvimento`, `tipo:teste`, `tipo:documentacao` |

Uma issue só vai para **Concluído** depois de revisada por outro integrante e com os testes passando.

## Backlog

O texto completo das 15 issues (descrição e critérios de aceite) está em `Issues_GitHub_Missao_Marte.md` no repositório da disciplina. O importador `tools/github-issues-importer` do mesmo repositório cadastra as issues no seu repositório: troque `repository.owner` e `repository.name` no `Issues_GitHub_Missao_Marte.json` pelos dados do repositório da equipe, use um token temporário e revogue-o em seguida.

| ID | Fase | Issue | Sprint | Situação |
| --- | --- | --- | --- | --- |
| MM-01 | 1 | Mapear arquitetura e comportamento atual | 1 | Em revisão: `docs/fase-0-comportamento.md`, `docs/arquitetura.md` |
| MM-02 | 1 | Separar domínio, aplicação e interface de console | 1 | Em revisão: `fases/fase-1-refatoracao` |
| MM-03 | 2 | Configurar Gradle Wrapper e build reproduzível | 1 | Em revisão: `fases/fase-2-gradle` |
| MM-04 | 3 | Introduzir módulos core e desktop com libGDX | 2 | Em revisão: `fases/fase-3-libgdx` |
| MM-05 | 3 | Conectar a partida à tela e aos controles desktop | 2 | Em revisão: `fases/fase-3-libgdx` (roteiro validado em 02/12; revalidar menu, pausa e entrega após a revisão) |
| MM-06 | 4 | Sprites, HUD, movimento, colisões e áudio | 2 | Em revisão: `fases/fase-4-interface-grafica` |
| MM-07 | 5 | API Spring Boot com cadastro, login e persistência | 3 | Em revisão: `fases/fase-5-servidor-ranking/servidor` (BCrypt, token opaco, interceptor, ProblemDetail, testes de API) |
| MM-08 | 5 | Histórico e ranking Top 10 | 3 | Em revisão: `fases/fase-5-servidor-ranking/servidor` (`/api/partidas/minhas`, `/api/ranking`) |
| MM-09 | 5 | Integrar autenticação, histórico e ranking no cliente | 3 | Em revisão: `fases/fase-5-servidor-ranking/cliente` (teste manual feito em 06/12, ver tutorial seção 8) |
| MM-10 | 6 | Adicionar launcher Android e gerar APK de depuração | 4 | Em revisão: `fases/fase-6-android/cliente/android` (APK de debug no emulador API 35) |
| MM-11 | 6 | Adaptar interface e controles para telas sensíveis ao toque | 4 | Em revisão: modo toque, ExtendViewport, controles grandes, Voltar, caixa de texto |
| MM-12 | 6 | Validar APK e documentar limitações de dispositivo | 4 | Em revisão: emulador validado; celular real e controle Bluetooth não verificados (tutorial seção 7) |
| MM-13 | 7 | Definir melhoria, arquitetura e critérios de aceite | 4 | Em revisão: `fases/fase-7-evolucao/docs/melhoria.md` (inimigo patrulheiro, escopo básico) |
| MM-14 | 7 | Implementar melhoria com testes de regressão | 4 | Em revisão: `MovimentoPatrulha`, `MissaoFactory`, destaque alaranjado na tela, 9 testes novos (284 no cliente) |
| MM-15 | 7 | Documentar arquitetura, testes e demonstração final | 5 | Em andamento: relatório técnico e apresentação em `docs/` |

Ao criar as issues, troque `MM-xx` pelo número real (`#N`).

### Registro de prazo

As Sprints 1 e 2 começaram com atraso, em 19/11/2026. O quadro registra as datas reais de cada movimentação; não há reconstrução de histórico.

## Fluxo de trabalho

1. Pegue uma issue do Backlog, atribua a si e mova para **Em andamento**.
2. Crie um branch a partir de `main`: `fase-N/descricao-curta` (ex.: `fase-3/tela-partida`).
3. Faça commits pequenos, cada um compilando.
4. Rode `gradlew clean build` antes de abrir o pull request.
5. Abra o PR com `Closes #N` na descrição e mova a issue para **Em revisão**.
6. Outro integrante revisa, roda os testes e aprova. Só então o PR é mesclado e a issue vai para **Concluído**.
7. Ao fechar uma fase, crie a tag: `git tag fase-N` e `git push origin fase-N`.

## Mensagens de commit

Formato: `tipo(escopo): resumo no imperativo`.

| Tipo | Uso |
| --- | --- |
| `feat` | Nova funcionalidade |
| `fix` | Correção de defeito |
| `refactor` | Mudança de estrutura sem mudar comportamento |
| `test` | Testes |
| `docs` | Documentação |
| `build` | Gradle, wrapper, dependências |
| `chore` | Organização do repositório |

Exemplos: `feat(application): adiciona Partida com eventos de turno`, `test(domain): cobre colisão com asteroide`, `build(fase-2): adiciona Gradle Wrapper 8.7`.

## Segurança

- Nunca versione senhas, tokens, `local.properties` ou arquivos `.env`. O `.gitignore` já cobre os casos comuns.
- Se um segredo for commitado, revogue-o imediatamente; apagar o arquivo não o remove do histórico.
- Use dados de teste na demonstração.
