import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;

public class Main {

    static class Edge {
        int to, cap, rev;

        Edge(int to, int cap, int rev) {
            this.to = to;
            this.cap = cap;
            this.rev = rev;
        }
    }

    static List<List<Edge>> adj;
    static int[] level;
    static int[] ptr;
    static final int INF = 1_000_000_000;

    static void addEdge(int u, int v, int cap) {
        adj.get(u).add(new Edge(v, cap, adj.get(v).size()));
        adj.get(v).add(new Edge(u, 0, adj.get(u).size() - 1));
    }

    static boolean bfs(int source, int sink) {
        Arrays.fill(level, -1);
        level[source] = 0;
        ArrayDeque<Integer> q = new ArrayDeque<>();
        q.offer(source);

        while (!q.isEmpty()) {
            int u = q.poll();
            for (Edge e : adj.get(u)) {
                if (e.cap > 0 && level[e.to] < 0) {
                    level[e.to] = level[u] + 1;
                    q.offer(e.to);
                }
            }
        }
        return level[sink] >= 0;
    }

    static int dfs(int u, int sink, int pushed) {
        if (pushed == 0 || u == sink) {
            return pushed;
        }
        List<Edge> edges = adj.get(u);
        for (; ptr[u] < edges.size(); ptr[u]++) {
            Edge e = edges.get(ptr[u]);
            if (level[u] + 1 != level[e.to] || e.cap == 0) {
                continue;
            }
            int tr = dfs(e.to, sink, Math.min(pushed, e.cap));
            if (tr == 0) {
                continue;
            }
            e.cap -= tr;
            adj.get(e.to).get(e.rev).cap += tr;
            return tr;
        }
        return 0;
    }

    static BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
    static StringTokenizer st;

    static String next() throws Exception {
        while (st == null || !st.hasMoreTokens()) {
            String line = br.readLine();
            if (line == null) {
                return null;
            }
            st = new StringTokenizer(line);
        }
        return st.nextToken();
    }

    static int nextInt() throws Exception {
        return Integer.parseInt(next());
    }

    public static void main(String[] args) throws Exception {
        String first = next();
        if (first == null) {
            return;
        }
        int N = Integer.parseInt(first);
        int M = nextInt();
        int S = nextInt();
        int D = nextInt();

        int[] residents = new int[N + 1];
        for (int i = 1; i <= N; i++) {
            residents[i] = nextInt();
        }

        int[][] roads = new int[M][5];
        for (int i = 0; i < M; i++) {
            roads[i][0] = nextInt(); // U
            roads[i][1] = nextInt(); // V
            roads[i][2] = nextInt(); // C
            roads[i][3] = nextInt(); // T
            roads[i][4] = nextInt(); // K
        }

        int[][] centers = new int[D][2];
        for (int i = 0; i < D; i++) {
            centers[i][0] = nextInt(); // Z
            centers[i][1] = nextInt(); // CAP
        }

        int H = nextInt();

        int source = 0;
        int sink = 1;
        int totalNodes = 2 + N * (H + 1) + D;

        adj = new ArrayList<>(totalNodes);
        for (int i = 0; i < totalNodes; i++) {
            adj.add(new ArrayList<>());
        }

        // Source -> Zone i at time 0, and waiting edges (Zone i at t -> Zone i at t + 1)
        for (int i = 1; i <= N; i++) {
            int base = 2 + (i - 1) * (H + 1);
            if (residents[i] > 0) {
                addEdge(source, base, residents[i]);
            }
            for (int t = 0; t < H; t++) {
                addEdge(base + t, base + t + 1, INF);
            }
        }

        // Road edges: enter at t < K and arrive at t + T <= H
        for (int i = 0; i < M; i++) {
            int u = roads[i][0];
            int v = roads[i][1];
            int c = roads[i][2];
            int T = roads[i][3];
            int K = roads[i][4];

            int maxEnterTime = Math.min(K - 1, H - T);
            int uBase = 2 + (u - 1) * (H + 1);
            int vBase = 2 + (v - 1) * (H + 1);

            for (int t = 0; t <= maxEnterTime; t++) {
                addEdge(uBase + t, vBase + t + T, c);
            }
        }

        // Evacuation centers: Zone Z at any time t -> Center node -> Sink
        for (int j = 0; j < D; j++) {
            int z = centers[j][0];
            int cap = centers[j][1];
            int centerNode = 2 + N * (H + 1) + j;
            int zBase = 2 + (z - 1) * (H + 1);

            for (int t = 0; t <= H; t++) {
                addEdge(zBase + t, centerNode, INF);
            }
            addEdge(centerNode, sink, cap);
        }

        level = new int[totalNodes];
        ptr = new int[totalNodes];
        int maxEvacuated = 0;

        while (bfs(source, sink)) {
            Arrays.fill(ptr, 0);
            while (true) {
                int pushed = dfs(source, sink, INF);
                if (pushed == 0) {
                    break;
                }
                maxEvacuated += pushed;
            }
        }

        System.out.print(maxEvacuated);
    }
}
