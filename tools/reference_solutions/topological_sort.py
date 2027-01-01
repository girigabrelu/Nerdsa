SOLUTIONS = {
    "lc_207": """
def can_finish(num_courses: int, prerequisites: list) -> bool:
    g = defaultdict(list)
    indeg = [0] * num_courses
    for a, b in prerequisites:
        g[b].append(a)
        indeg[a] += 1
    q = deque(i for i in range(num_courses) if indeg[i] == 0)
    taken = 0
    while q:
        u = q.popleft()
        taken += 1
        for v in g[u]:
            indeg[v] -= 1
            if indeg[v] == 0:
                q.append(v)
    return taken == num_courses
""",
    "lc_210": """
def find_order(num_courses: int, prerequisites: list) -> list:
    g = defaultdict(list)
    indeg = [0] * num_courses
    for a, b in prerequisites:
        g[b].append(a)
        indeg[a] += 1
    q = deque(i for i in range(num_courses) if indeg[i] == 0)
    order = []
    while q:
        u = q.popleft()
        order.append(u)
        for v in g[u]:
            indeg[v] -= 1
            if indeg[v] == 0:
                q.append(v)
    return order if len(order) == num_courses else []
""",
    "lc_802": """
def eventual_safe_nodes(graph: list) -> list:
    n = len(graph)
    rev = defaultdict(list)
    outdeg = [0] * n
    for u, nbrs in enumerate(graph):
        outdeg[u] = len(nbrs)
        for v in nbrs:
            rev[v].append(u)
    q = deque(i for i in range(n) if outdeg[i] == 0)
    safe = [False] * n
    while q:
        u = q.popleft()
        safe[u] = True
        for p in rev[u]:
            outdeg[p] -= 1
            if outdeg[p] == 0:
                q.append(p)
    return [i for i in range(n) if safe[i]]
""",
    "lc_2115": """
def find_all_recipes(recipes: list, ingredients: list, supplies: list) -> list:
    have = set(supplies)
    g = defaultdict(list)
    indeg = {}
    for r, ings in zip(recipes, ingredients):
        indeg[r] = 0
        for ing in ings:
            if ing not in have:
                g[ing].append(r)
                indeg[r] += 1
    q = deque(r for r, d in indeg.items() if d == 0)
    res = []
    while q:
        r = q.popleft()
        res.append(r)
        for nxt in g[r]:
            indeg[nxt] -= 1
            if indeg[nxt] == 0:
                q.append(nxt)
    return res
""",
    "lc_310": """
def find_min_height_trees(n: int, edges: list) -> list:
    if n <= 2:
        return list(range(n))
    g = [set() for _ in range(n)]
    for u, v in edges:
        g[u].add(v)
        g[v].add(u)
    leaves = deque(i for i in range(n) if len(g[i]) == 1)
    rem = n
    while rem > 2:
        sz = len(leaves)
        rem -= sz
        for _ in range(sz):
            leaf = leaves.popleft()
            nb = g[leaf].pop()
            g[nb].remove(leaf)
            if len(g[nb]) == 1:
                leaves.append(nb)
    return list(leaves)
""",
}
