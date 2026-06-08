import java.util.*;
import java.io.*;

public class Main {

    //1. ENTRADA DE DADOS
    public static void main(String[] args) throws IOException {
        InputStream inputStream;
        File f = new File("dados/entrada_dados.txt");
        if (f.exists()) {
            inputStream = new FileInputStream(f);
        } else {
            inputStream = System.in;
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));
        String line = br.readLine();
        if (line == null) return;
        
        StringTokenizer st = new StringTokenizer(line);
        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());

        // Inicializa as estruturas de dados baseadas nas variáveis lidas
        init(n, (m + 10) * 2);

        // Lê cada uma das m conexões e monta o grafo residual
        for (int i = 0; i < m; i++) {
            line = br.readLine();
            if (line == null) break;
            st = new StringTokenizer(line);
            int a = Integer.parseInt(st.nextToken());
            int b = Integer.parseInt(st.nextToken());
            addEdge(a, b, 1);   // capacidade unitária para rotas disjuntas
        }

        // Execução do algoritmo de fluxo máximo
        int s = 1, t = n;
        int k = maxflow(s, t, n);

        // Processamento e formatação da saída
        StringBuilder sb = new StringBuilder();
        sb.append(k).append('\n');

        List<List<Integer>> routes = reconstructRoutes(s, t, n, k);
        for (List<Integer> path : routes) {
            sb.append(path.size()).append('\n');
            for (int i = 0; i < path.size(); i++) {
                if (i > 0) sb.append(' ');
                sb.append(path.get(i));
            }
            sb.append('\n');
        }

        System.out.print(sb);
    }

    // 2. REPRESENTAÇÃO DE ARESTA RESIDUAL
    static int[] to, cap, next;   // destino, capacidade residual, próxima aresta na lista
    static int[] head;            // cabeça da lista de adjacência de cada vértice
    static int edgeCnt;

    static void init(int n, int maxEdges) {
        to   = new int[maxEdges];
        cap  = new int[maxEdges];
        next = new int[maxEdges];
        head = new int[n + 1];
        Arrays.fill(head, -1);
        edgeCnt = 0;
    }

    // Adiciona aresta u→v com capacidade c e sua reversa v→u com capacidade 0.
    // A reversa de aresta i é obtida com i^1 (XOR 1).
    static void addEdge(int u, int v, int c) {
        to[edgeCnt] = v; cap[edgeCnt] = c; next[edgeCnt] = head[u]; head[u] = edgeCnt++;
        to[edgeCnt] = u; cap[edgeCnt] = 0; next[edgeCnt] = head[v]; head[v] = edgeCnt++;
    }

    // 3. EDMONDS-KARP (BFS PARA CAMINHO AUMENTANTE) 
    static int[] prev, prevEdge;  // vértice anterior e índice da aresta usada no BFS

    static int bfs(int s, int t, int n) {
        prev     = new int[n + 1];
        prevEdge = new int[n + 1];
        Arrays.fill(prev, -1);
        prev[s] = s;
        Deque<Integer> queue = new ArrayDeque<>();
        queue.add(s);
        while (!queue.isEmpty() && prev[t] == -1) {
            int u = queue.poll();
            for (int e = head[u]; e != -1; e = next[e]) {
                int v = to[e];
                if (prev[v] == -1 && cap[e] > 0) {
                    prev[v] = u;
                    prevEdge[v] = e;
                    queue.add(v);
                }
            }
        }
        if (prev[t] == -1) return 0;   // sorvedouro não alcançado
        
        // Gargalo = capacidade mínima ao longo do caminho
        int bottleneck = Integer.MAX_VALUE;
        for (int v = t; v != s; v = prev[v])
            bottleneck = Math.min(bottleneck, cap[prevEdge[v]]);
            
        // Atualiza capacidades residuais
        for (int v = t; v != s; v = prev[v]) {
            cap[prevEdge[v]]     -= bottleneck;
            cap[prevEdge[v] ^ 1] += bottleneck;
        }
        return bottleneck;
    }

    static int maxflow(int s, int t, int n) {
        int flow = 0, f;
        while ((f = bfs(s, t, n)) > 0) flow += f;
        return flow;
    }

    // 4. RECONSTRUÇÃO DE CAMINHOS 
    static List<List<Integer>> reconstructRoutes(int s, int t, int n, int k) {
        List<List<Integer>> routes = new ArrayList<>();
        for (int r = 0; r < k; r++) {
            List<Integer> path = new ArrayList<>();
            int cur = s;
            path.add(cur);
            while (cur != t) {
                boolean moved = false;
                for (int e = head[cur]; e != -1; e = next[e]) {
                    // Uma aresta original e (par) foi usada quando: e%2==0 && cap[e]==0 && cap[e^1]==1
                    if ((e & 1) == 0 && cap[e] == 0 && cap[e ^ 1] == 1) {
                        cap[e ^ 1] = 0;  // impede reutilização nesta rota
                        cur = to[e];
                        path.add(cur);
                        moved = true;
                        break;
                    }
                }
                if (!moved) break; 
            }
            routes.add(path);
        }
        return routes;
    }
}