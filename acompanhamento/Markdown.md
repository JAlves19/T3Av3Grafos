# Roteiro de Acompanhamento — Grupo E
## CSES Distinct Routes (1711)

---

## 1. Resumo do problema em linguagem própria

Temos `n` salas e `m` teletransportadores (arestas direcionadas). Todo dia começamos na sala 1 e precisamos chegar à sala `n`. Cada teletransportador pode ser usado **no máximo uma vez ao longo de todo o jogo** (não por dia). Queremos maximizar o número de dias que conseguimos jogar e, ao final, imprimir cada rota utilizada.

---

## 2. Interpretação da entrada e da saída

**Origem dos Dados:** O programa adota uma abordagem híbrida. Ele tenta ler os dados diretamente do arquivo local `dados/entrada_dados.txt`. Caso o arquivo não exista (como no ambiente de testes do juiz online CSES), o código lê automaticamente da entrada padrão (`System.in`).

**Entrada:**
```
n m
a₁ b₁
a₂ b₂
...
aₘ bₘ
```
- `n`: número de salas (nós)
- `m`: número de teletransportadores (arestas direcionadas)
- Cada linha `a b`: existe teletransportador de `a` para `b`

**Saída:**
```
k
len₁
sala₁ sala₂ ... sala_n
len₂
sala₁ sala₂ ... sala_n
...
```
- `k`: número máximo de dias (= número de rotas disjuntas por aresta)
- Para cada rota: quantidade de salas e a sequência de salas visitadas

---

## 3. Modelagem da rede de fluxo

| Componente | Representação | Justificativa |
|---|---|---|
| **Origem (source)** | Sala 1 | Ponto de partida de cada dia |
| **Sorvedouro (sink)** | Sala n | Destino que completa cada dia |
| **Vértices** | Salas 1 a n | Cada sala é um nó da rede |
| **Arestas** | Teletransportadores a→b | Cada teletransportador é uma aresta dirigida |
| **Capacidade** | 1 para toda aresta | Cada teletransportador usado no máximo 1× |

**Por que capacidade 1?** O enunciado diz que cada teletransportador pode ser usado no máximo uma vez no jogo inteiro. Capacidade 1 representa exatamente essa restrição: uma unidade de fluxo = uma travessia.

**Por que fluxo máximo = número de dias?** Cada unidade de fluxo de 1 para n corresponde a um caminho completo da sala 1 à sala n que não compartilha nenhum teletransportador com outro caminho. O valor do fluxo máximo é exatamente o número máximo de rotas com arestas disjuntas.

**Grafo residual:** Para cada aresta a→b com capacidade 1, criamos também a aresta reversa b→a com capacidade 0. Após usar o teletransportador, a capacidade de a→b vai a 0 e a de b→a vai a 1, permitindo "desfazer" escolhas anteriores.

---

## 4. Justificativa da escolha: Edmonds-Karp

Escolhemos **Edmonds-Karp** (Ford-Fulkerson com BFS para caminhos aumentantes).

| Critério | Análise |
|---|---|
| n ≤ 500, m ≤ 1000 | Grafo pequeno |
| Capacidades unitárias | Cada aumento vale +1 de fluxo |
| Fluxo máximo ≤ m = 1000 | No máximo 1000 iterações de BFS |
| Complexidade Edmonds-Karp | O(V · E²) = O(500 · 1000²) = aceitável |

Ford-Fulkerson com DFS também funcionaria aqui (capacidades unitárias garantem que não há loops infinitos), mas Edmonds-Karp é mais previsível e garante convergência em O(VE) aumentos.

---

## 5. Instância pequena (do enunciado)

```
6 7
1 2
1 3
2 6
3 4
3 5
4 6
5 6
```

Grafo:
```
1 → 2 → 6
1 → 3 → 4 → 6
      3 → 5 → 6
```

---

## 6. Execução manual passo a passo

### Estado inicial do grafo residual
Todas as arestas originais com cap=1, reversas com cap=0.

```
1→2 (1), 1→3 (1)
2→6 (1)
3→4 (1), 3→5 (1)
4→6 (1)
5→6 (1)
```

---

### Iteração 1 — BFS de 1 até 6

BFS visita: 1 → {2, 3} → de 3: {4, 5} → de 5: {6}

**Caminho encontrado:** 1 → 3 → 5 → 6  
**Gargalo:** min(cap(1→3), cap(3→5), cap(5→6)) = min(1, 1, 1) = **1**

**Atualização:**
```
1→3: 1-1=0   |  3→1: 0+1=1
3→5: 1-1=0   |  5→3: 0+1=1
5→6: 1-1=0   |  6→5: 0+1=1
```

Fluxo acumulado: **1**

---

### Iteração 2 — BFS de 1 até 6

- 1→3 cap=0 (bloqueada), 1→2 cap=1 (disponível)
- BFS visita: 1 → {2} → de 2: {6}

**Caminho encontrado:** 1 → 2 → 6  
**Gargalo:** min(1, 1) = **1**

**Atualização:**
```
1→2: 0,  2→1: 1
2→6: 0,  6→2: 1
```

Fluxo acumulado: **2**

---

### Iteração 3 — BFS de 1 até 6

- 1→2 cap=0, 1→3 cap=0 → nenhuma aresta disponível a partir de 1
- Sorvedouro 6 **não alcançado** → **para**

**Fluxo máximo = 2**

---

### Reconstrução das rotas

Percorremos arestas originais que foram usadas (cap passou de 1 para 0, reversa passou de 0 para 1):

**Rota 1:** Partindo de 1  
- 1→2: cap=1 (não usada), 1→3: cap=0, reversa=1 ✓ → vai para 3  
- 3→4: cap=1 (não usada), 3→5: cap=0, reversa=1 ✓ → vai para 5  
- 5→6: cap=0, reversa=1 ✓ → vai para 6  
- Chegou! Caminho: **1 3 5 6** (4 salas)

**Rota 2:** Partindo de 1  
- 1→3: já marcado, 1→2: cap=0, reversa=1 ✓ → vai para 2  
- 2→6: cap=0, reversa=1 ✓ → vai para 6  
- Chegou! Caminho: **1 2 6** (3 salas)

---

## 7. Verificação da resposta final

```
2         ← número de dias = fluxo máximo
4         ← rota 1 tem 4 salas
1 3 5 6     ← sala 1 → sala 3 → sala 5 → sala 6
3         ← rota 2 tem 3 salas
1 2 6   ← sala 1 → sala 2 → sala 6
```

Bate com a saída esperada do enunciado.

**Por que está correto?** O teorema de Menger garante que o número máximo de caminhos aresta-disjuntos de s a t é igual ao corte mínimo de s a t. Cada unidade de fluxo corresponde exatamente a um caminho que não compartilha nenhum teletransportador, que é a restrição do problema.