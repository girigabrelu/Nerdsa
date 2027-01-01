SOLUTIONS = {
    "lc_78": """
def subsets(nums: list) -> list:
    res = []
    def bt(i, path):
        if i == len(nums):
            res.append(path[:])
            return
        path.append(nums[i])
        bt(i + 1, path)
        path.pop()
        bt(i + 1, path)
    bt(0, [])
    return res
""",
    "lc_46": """
def permute(nums: list) -> list:
    res = []
    used = [False] * len(nums)
    def bt(path):
        if len(path) == len(nums):
            res.append(path[:])
            return
        for i, x in enumerate(nums):
            if not used[i]:
                used[i] = True
                path.append(x)
                bt(path)
                path.pop()
                used[i] = False
    bt([])
    return res
""",
    "lc_39": """
def combination_sum(candidates: list, target: int) -> list:
    candidates = sorted(candidates)
    res = []
    def bt(start, rem, path):
        if rem == 0:
            res.append(path[:])
            return
        for i in range(start, len(candidates)):
            c = candidates[i]
            if c > rem:
                break
            path.append(c)
            bt(i, rem - c, path)
            path.pop()
    bt(0, target, [])
    return res
""",
    "lc_79": """
def exist(board: list, word: str) -> bool:
    R, C = len(board), len(board[0])
    def dfs(r, c, i):
        if i == len(word):
            return True
        if not (0 <= r < R and 0 <= c < C) or board[r][c] != word[i]:
            return False
        tmp = board[r][c]
        board[r][c] = "#"
        found = dfs(r+1,c,i+1) or dfs(r-1,c,i+1) or dfs(r,c+1,i+1) or dfs(r,c-1,i+1)
        board[r][c] = tmp
        return found
    for r in range(R):
        for c in range(C):
            if dfs(r, c, 0):
                return True
    return False
""",
    "lc_51": """
def solve_n_queens(n: int) -> list:
    res = []
    cols = set()
    d1 = set()
    d2 = set()
    board = [["."] * n for _ in range(n)]
    def bt(r):
        if r == n:
            res.append(["".join(row) for row in board])
            return
        for c in range(n):
            if c in cols or (r - c) in d1 or (r + c) in d2:
                continue
            cols.add(c); d1.add(r - c); d2.add(r + c)
            board[r][c] = "Q"
            bt(r + 1)
            board[r][c] = "."
            cols.remove(c); d1.remove(r - c); d2.remove(r + c)
    bt(0)
    return res
""",
}
