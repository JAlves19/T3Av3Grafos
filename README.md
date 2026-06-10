# Distinct Routes — CSES 1711

**Link do problema:** https://cses.fi/problemset/task/1711

---

## Integrantes do Grupo E

- Davi da Silva Carneiro Lima
- Maria Emanuelle Pimentel de Oliveira
- João Victor Araújo Alves

---

## Linguagem Utilizada

Java

---

## Como Executar

```bash
# Compilar
javac src/Main.java

# Executar com entrada padrão (teclado)
java -cp src Main

# Executar com arquivo de entrada
java -cp src Main < dados/entrada_dados.txt
```

O programa também detecta automaticamente o arquivo `dados/entrada_dados.txt` se ele existir, sem necessidade de redirecionamento.

---

## Modelagem como Rede de Fluxo

O problema pede o número máximo de dias que se pode jogar, onde cada dia corresponde a um caminho de sala 1 até sala n, sem repetir nenhum teletransportador ao longo de todos os dias.

Isso equivale a encontrar o número máximo de **caminhos aresta-disjuntos** de 1 a n — exatamente o **fluxo máximo** na rede abaixo.

### Componentes da Rede

| Componente | Definição |
|---|---|
| **Origem (s)** | Sala 1 — ponto de partida de cada rota diária |
| **Sorvedouro (t)** | Sala n — destino final de cada rota |
| **Vértices** | Cada sala do jogo (1 a n) |
| **Arestas** | Para cada teletransportador a → b: aresta direcionada a → b |
| **Capacidade** | 1 por aresta — cada teletransportador pode ser usado no máximo uma vez |

### Justificativa

Cada unidade de fluxo que parte de s=1 e chega a t=n representa um caminho completo de uma sala à outra, usando teletransportadores distintos. Como as capacidades são unitárias, duas unidades de fluxo nunca compartilham a mesma aresta — garantindo a disjunção exigida pelo enunciado. Portanto, o **valor do fluxo máximo = número máximo de dias**.

---

## Algoritmo Utilizado

**Edmonds-Karp** — variante do método Ford-Fulkerson que usa **BFS** para encontrar o caminho aumentante mais curto a cada iteração.

### Por que Edmonds-Karp?

- O grafo é esparso (n ≤ 500, m ≤ 1000), então BFS é eficiente.
- Com capacidades unitárias, o fluxo máximo k ≤ m = 1000, limitando bem o número de iterações.
- BFS garante complexidade O(VE²) no pior caso, sem risco de loops infinitos do Ford-Fulkerson puro com DFS.

---

## Papel do Grafo Residual

O grafo residual mantém, para cada aresta, a **capacidade residual** — quanto fluxo ainda pode ser enviado. É implementado com lista de adjacência encadeada:

- `int[] to` — vértice de destino de cada aresta
- `int[] cap` — capacidade residual atual
- `int[] next` — próxima aresta na lista do vértice
- `int[] head` — cabeça da lista de cada vértice

Para cada aresta original `u → v` (índice par `e`), é criada automaticamente uma **aresta reversa** `v → u` (índice `e ^ 1`, via XOR). Quando fluxo é enviado por `e`, a capacidade de `e` diminui e a de `e ^ 1` aumenta — permitindo "desfazer" escolhas anteriores.

A busca continua enquanto existir caminho de s a t no grafo residual com capacidade > 0.

---

## Como o Fluxo é Convertido na Resposta

O valor do fluxo máximo `k` é impresso diretamente como o número de dias.

### Reconstrução dos Caminhos

Após calcular o fluxo, os k caminhos são reconstruídos um a um:

1. Partindo de s=1, percorre-se a lista de adjacência do vértice atual.
2. Uma aresta original `e` (índice par) foi usada quando: `cap[e] == 0` e `cap[e ^ 1] == 1`.
3. Ao escolher essa aresta, zera-se `cap[e ^ 1] = 0` para que ela não seja reutilizada em outra rota.
4. Repete-se até chegar em t=n.

Esse processo garante que cada aresta apareça em no máximo uma rota na saída.

---

## Análise de Complexidade

| Etapa | Complexidade |
|---|---|
| Construção do grafo | O(m) |
| BFS por iteração | O(V + E) |
| Iterações Edmonds-Karp | O(V · E) |
| Reconstrução de rotas | O(k · (V + E)) |
| **Total** | **O(V · E²)** |

Com V = n ≤ 500, E = m ≤ 1000 e k ≤ m, a solução é eficiente dentro dos limites do problema.

---

## Casos Especiais

| Caso | Tratamento |
|---|---|
| Sem caminho de 1 a n | Fluxo = 0; saída é apenas `0` sem linhas de rota |
| Capacidades unitárias | Gargalo sempre 1; sem risco de overflow em `cap[]` |
| Grafo direcionado | Sem arestas antiparalelas no enunciado; aresta reversa criada artificialmente com `cap = 0` |
| Reutilização na reconstrução | `cap[e ^ 1]` zerado após uso — impede que a mesma aresta apareça em duas rotas distintas |

---

## Evidência de Accepted

![Accepted](evidencias/Accepted.png)

---

## Explicação Resumida da Abordagem

O problema é reduzido a fluxo máximo com capacidades unitárias: cada teletransportador vira uma aresta de capacidade 1, e o fluxo máximo de sala 1 a sala n dá o número de dias jogáveis. Usamos Edmonds-Karp (Ford-Fulkerson com BFS) por sua previsibilidade com grafos esparsos. Após o fluxo, reconstruímos cada rota seguindo arestas originais que tiveram fluxo, marcando-as para evitar reuso.
