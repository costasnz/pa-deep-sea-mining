# Deep Sea Mining

Trabalho prático de Programação Avançada (ISEC). É um jogo de mineração submarina em Java e JavaFX. O jogador conduz um navio à superfície e larga drones que descem ao fundo do mar para apanhar minerais e artefactos. Ganha quando traz os 5 artefactos para cima.

## Requisitos e execução

- JDK 22
- Maven

O JavaFX 21 é descarregado pelo Maven.

```bash
mvn javafx:run    # corre o jogo
mvn test          # corre os testes JUnit
```

## Como se joga

O jogo passa por várias fases e cada uma tem o seu ecrã.

| Fase | Teclas | O que acontece |
|---|---|---|
| Superfície | setas ou WASD, `1` `2` `3`, `L`, `O` | navegas o navio, lanças um drone ou abres a oficina |
| Oficina | `1` `2` `3`, `Esc` | escolhes um drone, abasteces, reparas e fazes upgrades de combustível ou casco com minerais |
| Descida | setas ou WASD | levas o drone pelo fosso, desviando-te de obstáculos e correntes |
| Fundo do mar | setas ou WASD, `M`, `F`, `Esc` | exploras às escuras, apanhas minerais (`M`) e artefactos (`F`) e começas a subida (`Esc`) |
| Puzzle | setas ou WASD | resolves um puzzle de peças deslizantes |
| Subida | setas ou WASD | trazes o drone e a carga de volta ao navio |

Mover o navio e os drones gasta combustível, e os monstros e as rochas estragam o casco. Quando um drone se perde, a carga que levava volta a ficar espalhada pelo fundo. O jogo só acaba quando já não há drones. Os valores do jogo estão em `IGameConstants`.

O menu deixa começar um jogo novo, guardar e abrir jogos (por serialização), abrir os jogos recentes e ver ou guardar o registo de eventos.

## Arquitetura

- **MVC.** `model` tem os dados e as regras e `ui` tem os ecrãs JavaFX. O `DeepSeaManager` faz de fachada entre os dois e avisa a interface quando o estado muda.
- **State pattern.** `DeepSeaContext` guarda o estado atual. Cada fase (`SurfaceState`, `WorkshopState`, `DescentState`, `SeaFloorState`, `PuzzleState`, `AscentState`, `GameOverState`) implementa `IDeepSeaState` e decide para que estado se passa a seguir. O `DeepSeaStateAdapter` dá uma implementação por defeito às ações que não se aplicam a uma fase.
- **Singleton.** `DeepSeaLog` guarda o registo de eventos do jogo.
- **Testes.** Há testes JUnit 5 em `src/test` para as grelhas, o navio, os drones, os obstáculos, o puzzle e as transições de estado.

O diagrama de classes está em [`reports/Diagrama_Classes.png`](reports/Diagrama_Classes.png).
