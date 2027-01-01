SOLUTIONS = {
    "lc_104": """
def max_depth(root) -> int:
    if not root:
        return 0
    return 1 + max(max_depth(root.left), max_depth(root.right))
""",
    "lc_112": """
def has_path_sum(root, target_sum: int) -> bool:
    if not root:
        return False
    if not root.left and not root.right:
        return root.val == target_sum
    rem = target_sum - root.val
    return has_path_sum(root.left, rem) or has_path_sum(root.right, rem)
""",
    "lc_733": """
def flood_fill(image: list, sr: int, sc: int, color: int) -> list:
    orig = image[sr][sc]
    if orig == color:
        return image
    R, C = len(image), len(image[0])
    def dfs(r, c):
        if not (0 <= r < R and 0 <= c < C) or image[r][c] != orig:
            return
        image[r][c] = color
        dfs(r+1, c); dfs(r-1, c); dfs(r, c+1); dfs(r, c-1)
    dfs(sr, sc)
    return image
""",
    "lc_695": """
def max_area_of_island(grid: list) -> int:
    R, C = len(grid), len(grid[0])
    def dfs(r, c):
        if not (0 <= r < R and 0 <= c < C) or grid[r][c] != 1:
            return 0
        grid[r][c] = 0
        return 1 + dfs(r+1,c) + dfs(r-1,c) + dfs(r,c+1) + dfs(r,c-1)
    best = 0
    for r in range(R):
        for c in range(C):
            if grid[r][c] == 1:
                best = max(best, dfs(r, c))
    return best
""",
    "lc_133": """
def clone_graph(node):
    if not node:
        return None
    clones = {}
    def dfs(n):
        if n in clones:
            return clones[n]
        c = Node(n.val)
        clones[n] = c
        for nb in n.neighbors:
            c.neighbors.append(dfs(nb))
        return c
    return dfs(node)
""",
}
