SOLUTIONS = {
    "lc_743": """
def network_delay_time(times: list, n: int, k: int) -> int:
    g = defaultdict(list)
    for u, v, w in times:
        g[u].append((v, w))
    dist = {k: 0}
    pq = [(0, k)]
    while pq:
        d, u = heapq.heappop(pq)
        if d > dist.get(u, float('inf')):
            continue
        for v, w in g[u]:
            if d + w < dist.get(v, float('inf')):
                dist[v] = d + w
                heapq.heappush(pq, (d + w, v))
    return max(dist.values()) if len(dist) == n else -1
""",
    "lc_1514": """
def max_probability(n: int, edges: list, succ_prob: list, start: int, end: int) -> float:
    g = defaultdict(list)
    for (u, v), p in zip(edges, succ_prob):
        g[u].append((v, p))
        g[v].append((u, p))
    best = [0.0] * n
    best[start] = 1.0
    pq = [(-1.0, start)]
    while pq:
        neg_p, u = heapq.heappop(pq)
        p = -neg_p
        if u == end:
            return p
        if p < best[u]:
            continue
        for v, w in g[u]:
            np = p * w
            if np > best[v]:
                best[v] = np
                heapq.heappush(pq, (-np, v))
    return 0.0
""",
    "lc_1631": """
def minimum_effort_path(heights: list) -> int:
    R, C = len(heights), len(heights[0])
    dist = [[float('inf')] * C for _ in range(R)]
    dist[0][0] = 0
    pq = [(0, 0, 0)]
    while pq:
        eff, r, c = heapq.heappop(pq)
        if r == R - 1 and c == C - 1:
            return eff
        if eff > dist[r][c]:
            continue
        for dr, dc in ((1,0),(-1,0),(0,1),(0,-1)):
            nr, nc = r + dr, c + dc
            if 0 <= nr < R and 0 <= nc < C:
                ne = max(eff, abs(heights[nr][nc] - heights[r][c]))
                if ne < dist[nr][nc]:
                    dist[nr][nc] = ne
                    heapq.heappush(pq, (ne, nr, nc))
    return 0
""",
    "lc_787": """
def find_cheapest_price(n: int, flights: list, src: int, dst: int, k: int) -> int:
    g = defaultdict(list)
    for u, v, w in flights:
        g[u].append((v, w))
    # Bellman-Ford style for exactly k+1 edges avoids tricky heap pruning edge cases
    prices = [float('inf')] * n
    prices[src] = 0
    for _ in range(k + 1):
        tmp = prices[:]
        for u, v, w in flights:
            if prices[u] != float('inf') and prices[u] + w < tmp[v]:
                tmp[v] = prices[u] + w
        prices = tmp
    return -1 if prices[dst] == float('inf') else prices[dst]
""",
    "lc_1976": """
def count_paths(n: int, roads: list) -> int:
    MOD = 10**9 + 7
    g = defaultdict(list)
    for u, v, w in roads:
        g[u].append((v, w))
        g[v].append((u, w))
    dist = [float('inf')] * n
    ways = [0] * n
    dist[0] = 0
    ways[0] = 1
    pq = [(0, 0)]
    while pq:
        d, u = heapq.heappop(pq)
        if d > dist[u]:
            continue
        for v, w in g[u]:
            nd = d + w
            if nd < dist[v]:
                dist[v] = nd
                ways[v] = ways[u]
                heapq.heappush(pq, (nd, v))
            elif nd == dist[v]:
                ways[v] = (ways[v] + ways[u]) % MOD
    return ways[n - 1]
""",
}
