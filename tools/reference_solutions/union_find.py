SOLUTIONS = {
    "lc_547": """
def find_circle_num(is_connected: list) -> int:
    n = len(is_connected)
    parent = list(range(n))
    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x
    def union(a, b):
        ra, rb = find(a), find(b)
        if ra == rb:
            return False
        parent[ra] = rb
        return True
    comps = n
    for i in range(n):
        for j in range(i + 1, n):
            if is_connected[i][j] == 1 and union(i, j):
                comps -= 1
    return comps
""",
    "lc_684": """
def find_redundant_connection(edges: list) -> list:
    n = len(edges)
    parent = list(range(n + 1))
    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x
    for u, v in edges:
        ru, rv = find(u), find(v)
        if ru == rv:
            return [u, v]
        parent[ru] = rv
    return []
""",
    "lc_1319": """
def make_connected(n: int, connections: list) -> int:
    if len(connections) < n - 1:
        return -1
    parent = list(range(n))
    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x
    comps = n
    for u, v in connections:
        ru, rv = find(u), find(v)
        if ru != rv:
            parent[ru] = rv
            comps -= 1
    return comps - 1
""",
    "lc_947": """
def remove_stones(stones: list) -> int:
    parent = {}
    def find(x):
        parent.setdefault(x, x)
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x
    def union(a, b):
        ra, rb = find(a), find(b)
        if ra != rb:
            parent[ra] = rb
    for r, c in stones:
        union(r, ~c)
    roots = {find(r) for r, _ in stones}
    return len(stones) - len(roots)
""",
    "lc_721": """
def accounts_merge(accounts: list) -> list:
    parent = {}
    email_to_name = {}
    def find(x):
        parent.setdefault(x, x)
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x
    def union(a, b):
        ra, rb = find(a), find(b)
        if ra != rb:
            parent[ra] = rb
    for acc in accounts:
        name = acc[0]
        first = acc[1]
        for email in acc[1:]:
            email_to_name[email] = name
            union(first, email)
    groups = defaultdict(list)
    for email in email_to_name:
        groups[find(email)].append(email)
    return [[email_to_name[root]] + sorted(emails) for root, emails in groups.items()]
""",
}
