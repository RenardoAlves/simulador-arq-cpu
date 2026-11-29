# Desvios e pilha

Instruções adicionadas à arquitetura (opcodes no fim da `commandsList`):

| Opcode | Assembly | Semântica | Palavras na memória |
|---|---|---|---|
| 20 | `jnz <mem>` | se a última operação deu 0, PC ← mem (como está no enunciado) | 2 |
| 21 | `jeq %regA %regB <mem>` | se RegA == RegB, PC ← mem | 4 |
| 22 | `jgt %regA %regB <mem>` | se RegA > RegB, PC ← mem | 4 |
| 23 | `call <mem>` | push(endereço da próxima instrução); PC ← mem | 2 |
| 24 | `ret` | PC ← pop() | 1 |

`jmp` (2) e `jn` (4) já existiam no código do professor e não foram alterados.

## Como os desvios funcionam sem `if`

Todo desvio condicional usa a **memória de status** (2 posições):

1. grava os dois destinos possíveis nas posições 0 e 1;
2. coloca o bit de Flags no extbus1 (ZERO = bit 0, NEGATIVO = bit 1);
3. `statusMemory.read()` devolve a posição escolhida pelo bit, e ela vai para o PC.

- **jeq**: a ULA calcula RegA − RegB. Se der 0, o bit ZERO escolhe o alvo.
- **jgt**: RegA > RegB ⇔ RegB − RegA < 0, então a ULA calcula RegB − RegA e o bit NEGATIVO escolhe o alvo.
  RegA é guardado em ULA(0) enquanto ULA(1) incrementa o PC, e depois é copiado para ULA(1) pelo intbus1.
- jeq e jgt **não alteram os registradores**, mas deixam Flags com o resultado da comparação, como um `cmp`.

## Pilha

- A pilha cresce para baixo. StkBOT = posição imediatamente anterior à da última variável.
  StkTOP começa igual a StkBOT.
- **call**: memória[StkTOP] ← retorno; StkTOP ← StkTOP − 1.
- **ret**: StkTOP ← StkTOP + 1; PC ← memória[StkTOP].
- **ret com pilha vazia** (StkTOP == StkBOT): não desempilha nada e segue para a próxima instrução.
  O teste é feito pela ULA (StkBOT − StkTOP) e o bit ZERO escolhe o caso pela memória de status.
  Efeito colateral: o ret deixa Flags com esse resultado (num ret normal, ZERO = 0 e NEGATIVO = 0).

Detalhes de hardware que explicam a sequência de micro-operações:

- StkTOP e StkBOT só estão ligados ao **intbus2**, e a memória só ao **extbus1**.
  O **PC** é o único componente ligado aos dois, então ele serve de ponte (StkTOP → intbus2 → PC → extbus1 → memória).
  Enquanto isso, os valores que o PC precisa guardar ficam nos registradores internos da ULA.
- A ULA não tem decremento. StkTOP − 1 é feito como `StkTOP − (StkTOP − StkTOP + 1)`:
  ULA(0) = ULA(1) = StkTOP → `sub` (0) → `inc` (1) → `sub` (StkTOP − 1).

## Onde a pilha começa (montador → carregador)

Só o montador sabe quantas variáveis existem. Por isso:

- `Assembler.calculateStackBottom()` = `memorySize − 1 − nº de variáveis`.
- O `.dxf` termina com `-1` e, na linha seguinte, esse endereço.
- `Architecture.readExec()` lê essa última linha e chama `initStack()` (StkBOT = StkTOP = endereço). Essa linha não vai para a memória.
- Um `.dxf` sem essa linha (ex.: `testFile.dxf`) continua funcionando: a pilha fica em 127.

> Se alguém do grupo reservar posições no fim da memória (ex.: área do `imul`),
> é só descontar em `calculateStackBottom()`.

## Programa de exemplo

`programa_desvios_pilha.dsf` usa todos os comandos da assembly do grupo:

- `mult` calcula a×b por somas repetidas;
- `mult` chama `somaa`, então há call aninhado e a pilha chega a 2 níveis;
- o programa principal termina com um `ret` de pilha vazia.

Estado final esperado (conferido em `testProgramaExemploDesviosPilha`):
a=4, b=3, res=−10, REG0=12, REG1=−10, REG2=−7, REG3=−14, StkTOP=StkBOT=124.

Para rodar:

```
java -cp bin assembler.Assembler programa_desvios_pilha
java -cp bin architecture.Architecture programa_desvios_pilha
```

No IntelliJ, coloque `programa_desvios_pilha` em *Program arguments* de cada `main`.
Sem argumento, a Architecture continua abrindo `program`.
