SOLUTIONS = {
    "lc_208": """
class Trie:
    def __init__(self):
        self.root = {}

    def insert(self, word: str) -> None:
        node = self.root
        for ch in word:
            node = node.setdefault(ch, {})
        node["$"] = True

    def search(self, word: str) -> bool:
        node = self.root
        for ch in word:
            if ch not in node:
                return False
            node = node[ch]
        return "$" in node

    def startsWith(self, prefix: str) -> bool:
        node = self.root
        for ch in prefix:
            if ch not in node:
                return False
            node = node[ch]
        return True
""",
    "lc_648": """
def replace_words(dictionary: list, sentence: str) -> str:
    root = {}
    for w in dictionary:
        node = root
        for ch in w:
            node = node.setdefault(ch, {})
        node["$"] = w
    def shorten(word):
        node = root
        for ch in word:
            if "$" in node:
                return node["$"]
            if ch not in node:
                return word
            node = node[ch]
        return node.get("$", word)
    return " ".join(shorten(w) for w in sentence.split())
""",
    "lc_1268": """
def suggested_products(products: list, search_word: str) -> list:
    products = sorted(products)
    res = []
    prefix = ""
    for ch in search_word:
        prefix += ch
        i = bisect.bisect_left(products, prefix)
        matches = []
        for j in range(i, min(i + 3, len(products))):
            if products[j].startswith(prefix):
                matches.append(products[j])
        res.append(matches)
    return res
""",
    "lc_211": """
class WordDictionary:
    def __init__(self):
        self.root = {}

    def addWord(self, word: str) -> None:
        node = self.root
        for ch in word:
            node = node.setdefault(ch, {})
        node["$"] = True

    def search(self, word: str) -> bool:
        def dfs(node, i):
            if i == len(word):
                return "$" in node
            ch = word[i]
            if ch == ".":
                for k, nxt in node.items():
                    if k != "$" and dfs(nxt, i + 1):
                        return True
                return False
            if ch not in node:
                return False
            return dfs(node[ch], i + 1)
        return dfs(self.root, 0)
""",
    "lc_212": """
def find_words(board: list, words: list) -> list:
    root = {}
    for w in words:
        node = root
        for ch in w:
            node = node.setdefault(ch, {})
        node["$"] = w
    R, C = len(board), len(board[0])
    res = []
    def dfs(r, c, parent):
        ch = board[r][c]
        node = parent[ch]
        if "$" in node:
            res.append(node.pop("$"))
        board[r][c] = "#"
        for dr, dc in ((1,0),(-1,0),(0,1),(0,-1)):
            nr, nc = r + dr, c + dc
            if 0 <= nr < R and 0 <= nc < C and board[nr][nc] in node:
                dfs(nr, nc, node)
        board[r][c] = ch
        if not node:
            parent.pop(ch)
    for r in range(R):
        for c in range(C):
            if board[r][c] in root:
                dfs(r, c, root)
    return res
""",
}
