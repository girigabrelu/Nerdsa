"""Pattern definitions and test specs for Patterns 14–20 (Most Asked)."""

PATTERNS = [
    {
        "id": "heap_top_k",
        "number": 14,
        "name": "Heap Top-K",
        "category": "Most Asked",
        "file": "14_heap_top_k.json",
        "idea": "Maintain a heap capped at size k. To keep the k largest elements, use a min-heap and evict the smallest whenever size exceeds k. This avoids sorting the entire array and runs in O(n log k).",
        "when_to_use": [
            "'K largest / smallest / most frequent' elements.",
            "K closest points or K pairs with smallest sums.",
            "Running median over a data stream (two balanced heaps)."
        ],
        "template": "import heapq\nh = []\nfor x in nums:\n    heapq.heappush(h, x)\n    if len(h) > k:\n        heapq.heappop(h)  # drop smallest\nkth_largest = h[0]",
        "dry_run": "nums = [3,2,1,5,6,4], k = 2.\nHeap retains {5, 6} -> top h[0] = 5.",
        "time_complexity": "O(n log k)",
        "space_complexity": "O(k)",
        "problems": [
            {
                "id": "lc_215", "lc_number": 215, "title": "Kth Largest Element in an Array", "difficulty": "Medium",
                "statement": "Given an integer list nums and integer k, return the kth largest value in sorted order (counting duplicates, not the kth distinct value).",
                "examples": [
                    {"input": "nums = [3,2,1,5,6,4], k = 2", "output": "5", "explanation": "Sorted descending: [6,5,4,3,2,1]."}
                ],
                "constraints": ["1 <= k <= len(nums) <= 100,000"],
                "hints": ["Keep a min-heap of size k.", "Pop whenever heap length exceeds k.", "The answer is h[0]."],
                "starter_code": "def find_kth_largest(nums: list[int], k: int) -> int:\n    pass\n",
                "expected_time": "O(n log k)", "expected_space": "O(k)",
                "entry_point": "find_kth_largest", "arg_types": ["list", "int"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[3,2,1,5,6,4], 2]), (True, [[3,2,3,1,2,4,5,5,6], 4]),
                    (False, [[1], 1]), (False, [[2, 1], 1]), (False, [[2, 1], 2]),
                    (False, [[-1, -2, -3, -4], 2]), (False, [[5, 5, 5, 5], 3]),
                    (False, [[10, 20, 30, 40, 50], 5]), (False, [[10, 20, 30, 40, 50], 1]),
                    (False, [[7, 6, 5, 4, 3, 2, 1], 3]),
                ],
            },
            {
                "id": "lc_347", "lc_number": 347, "title": "Top K Frequent Elements", "difficulty": "Medium",
                "statement": "Given an integer array nums and integer k, return any k elements that appear most frequently (order does not matter).",
                "examples": [
                    {"input": "nums = [1,1,1,2,2,3], k = 2", "output": "[1,2]", "explanation": "1 appears 3 times, 2 appears 2 times."}
                ],
                "constraints": ["1 <= k <= number of distinct elements"],
                "hints": ["Count frequencies with Counter(nums).", "Use a min-heap of size k keyed by frequency (or heapq.nlargest)."],
                "starter_code": "def top_k_frequent(nums: list[int], k: int) -> list[int]:\n    pass\n",
                "expected_time": "O(n log k)", "expected_space": "O(n)",
                "entry_point": "top_k_frequent", "arg_types": ["list", "int"], "return_type": "list", "compare_mode": "top_k_frequent",
                "raw_tests": [
                    (True, [[1,1,1,2,2,3], 2]), (True, [[1], 1]),
                    (False, [[4,1,-1,2,-1,2,3], 2]), (False, [[1,2,3], 3]),
                    (False, [[5,5,5,6,6,7], 1]), (False, [[-1,-1,0,0,0,2], 2]),
                    (False, [[7,7,8,8,9,9,7], 2]), (False, [[10,20,10,30,10,20], 2]),
                    (False, [[1,1,2,2,3,3,4], 3]), (False, [[0,0,1,2,3,0], 1]),
                ],
            },
            {
                "id": "lc_973", "lc_number": 973, "title": "K Closest Points to Origin", "difficulty": "Medium",
                "statement": "Given 2D points [x, y] and integer k, return the k points closest to (0, 0) by Euclidean distance (any order).",
                "examples": [
                    {"input": "points = [[1,3],[-2,2]], k = 1", "output": "[[-2,2]]", "explanation": "Distance^2: 10 vs 8."}
                ],
                "constraints": ["1 <= k <= len(points) <= 10,000"],
                "hints": ["Compare squared distances x*x + y*y (no sqrt needed).", "Maintain a max-heap of size k using negated distances."],
                "starter_code": "def k_closest(points: list[list[int]], k: int) -> list[list[int]]:\n    pass\n",
                "expected_time": "O(n log k)", "expected_space": "O(k)",
                "entry_point": "k_closest", "arg_types": ["list", "int"], "return_type": "list", "compare_mode": "k_closest_points",
                "raw_tests": [
                    (True, [[[1,3],[-2,2]], 1]), (True, [[[3,3],[5,-1],[-2,4]], 2]),
                    (False, [[[0,0]], 1]), (False, [[[1,0],[0,1]], 2]),
                    (False, [[[2,2],[1,1],[3,3]], 1]), (False, [[[-1,-1],[2,3],[0,1]], 2]),
                    (False, [[[10,0],[0,5],[3,4]], 2]), (False, [[[1,2],[2,1],[3,4]], 2]),
                    (False, [[[5,5],[-5,-5],[1,0]], 1]), (False, [[[0,1],[1,0],[0,-1],[-1,0]], 3]),
                ],
            },
            {
                "id": "lc_373", "lc_number": 373, "title": "Find K Pairs with Smallest Sums", "difficulty": "Medium",
                "statement": "Given two non-decreasing integer arrays nums1 and nums2 and integer k, return k pairs [u, v] (u from nums1, v from nums2) having the smallest sums.",
                "examples": [
                    {"input": "nums1=[1,7,11], nums2=[2,4,6], k=3", "output": "[[1,2],[1,4],[1,6]]", "explanation": "Sums 3, 5, 7."}
                ],
                "constraints": ["1 <= len(nums1), len(nums2) <= 100,000"],
                "hints": ["Seed a min-heap with (nums1[i] + nums2[0], i, 0) for i < min(len(nums1), k).", "Pop smallest (s, i, j) and push (nums1[i] + nums2[j+1], i, j+1)."],
                "starter_code": "def k_smallest_pairs(nums1: list[int], nums2: list[int], k: int) -> list[list[int]]:\n    pass\n",
                "expected_time": "O(k log k)", "expected_space": "O(k)",
                "entry_point": "k_smallest_pairs", "arg_types": ["list", "list", "int"], "return_type": "list", "compare_mode": "k_pairs_smallest_sums",
                "raw_tests": [
                    (True, [[1,7,11], [2,4,6], 3]), (True, [[1,1,2], [1,2,3], 2]),
                    (False, [[1,2], [3], 3]), (False, [[1], [1], 1]),
                    (False, [[1,2,3], [1,2,3], 4]), (False, [[-5,-2,0], [1,3,5], 3]),
                    (False, [[1,1,1], [2,2,2], 5]), (False, [[2,4,6], [1,3,5], 4]),
                    (False, [[1,10,100], [1,2,3], 4]), (False, [[0,0], [0,0], 4]),
                ],
            },
            {
                "id": "lc_295", "lc_number": 295, "title": "Find Median from Data Stream", "difficulty": "Hard",
                "statement": "Implement MedianFinder with addNum(num) and findMedian(). Keep insertions fast and return the current median as a float.",
                "examples": [
                    {"input": "addNum(1), addNum(2), findMedian(), addNum(3), findMedian()", "output": "[null, null, 1.5, null, 2.0]", "explanation": "Two heaps keep lower and upper halves balanced."}
                ],
                "constraints": ["Up to 50,000 calls", "findMedian called only when at least 1 number exists."],
                "hints": ["Keep a max-heap `small` (via negated values) for the lower half and a min-heap `large` for the upper half.", "Balance sizes so len(small) is equal to len(large) or len(large) + 1."],
                "starter_code": "class MedianFinder:\n    def __init__(self):\n        pass\n\n    def addNum(self, num: int) -> None:\n        pass\n\n    def findMedian(self) -> float:\n        pass\n",
                "expected_time": "O(log n) add, O(1) median", "expected_space": "O(n)",
                "mode": "class", "entry_point": "MedianFinder", "compare_mode": "float_list_tol_or_none",
                "raw_class_tests": [
                    (True, ["MedianFinder","addNum","addNum","findMedian","addNum","findMedian"], [[],[1],[2],[],[3],[]]),
                    (True, ["MedianFinder","addNum","findMedian"], [[],[5],[]]),
                    (False, ["MedianFinder","addNum","addNum","findMedian"], [[],[-1],[-2],[]]),
                    (False, ["MedianFinder","addNum","addNum","addNum","addNum","findMedian"], [[],[10],[2],[8],[4],[]]),
                    (False, ["MedianFinder","addNum","findMedian","addNum","findMedian","addNum","findMedian"], [[],[6],[],[10],[],[2],[]]),
                    (False, ["MedianFinder","addNum","addNum","addNum","findMedian"], [[],[0],[0],[0],[]]),
                    (False, ["MedianFinder","addNum","addNum","addNum","addNum","findMedian"], [[],[-5],[5],[-1],[1],[]]),
                    (False, ["MedianFinder","addNum","addNum","findMedian"], [[],[100],[200],[]]),
                    (False, ["MedianFinder","addNum","addNum","addNum","findMedian"], [[],[3],[1],[2],[]]),
                    (False, ["MedianFinder","addNum","addNum","addNum","addNum","addNum","findMedian"], [[],[1],[2],[3],[4],[5],[]]),
                ],
            },
        ],
    },
    {
        "id": "backtracking",
        "number": 15,
        "name": "Backtracking",
        "category": "Most Asked",
        "file": "15_backtracking.json",
        "idea": "Build candidate solutions incrementally: choose an option, recurse deeper, then undo the choice (pop/restore) to explore the next branch. Prune invalid partial states early.",
        "when_to_use": [
            "Generate ALL subsets, permutations, or combinations.",
            "Constraint puzzles: N-Queens, word search, Sudoku.",
            "Small input bounds (n <= 15-20)."
        ],
        "template": "res = []\ndef bt(i, path):\n    if i == len(nums):\n        res.append(path[:]); return\n    path.append(nums[i]); bt(i + 1, path)  # choose\n    path.pop();           bt(i + 1, path)  # undo, skip\nbt(0, [])",
        "dry_run": "nums = [1, 2]: branch choose/skip at each index -> [1,2], [1], [2], [].",
        "time_complexity": "Exponential (e.g. O(2^n) or O(n!))",
        "space_complexity": "O(n) recursion depth",
        "problems": [
            {
                "id": "lc_78", "lc_number": 78, "title": "Subsets", "difficulty": "Medium",
                "statement": "Given a list of unique integers nums, return all possible subsets (the power set) in any order.",
                "examples": [
                    {"input": "nums = [1,2,3]", "output": "[[],[1],[2],[3],[1,2],[1,3],[2,3],[1,2,3]]", "explanation": "2^3 = 8 subsets."}
                ],
                "constraints": ["1 <= len(nums) <= 10"],
                "hints": ["At each index, choose to include or exclude nums[i].", "Copy path[:] when saving to res."],
                "starter_code": "def subsets(nums: list[int]) -> list[list[int]]:\n    pass\n",
                "expected_time": "O(n * 2^n)", "expected_space": "O(n)",
                "entry_point": "subsets", "arg_types": ["list"], "return_type": "list", "compare_mode": "sorted_groups",
                "raw_tests": [
                    (True, [[1,2,3]]), (True, [[0]]),
                    (False, [[1,2]]), (False, [[5]]), (False, [[-1, 1]]),
                    (False, [[1,2,3,4]]), (False, [[10,20]]), (False, [[3,1,2]]),
                    (False, [[-2, 0, 2]]), (False, [[7, 8, 9]]),
                ],
            },
            {
                "id": "lc_46", "lc_number": 46, "title": "Permutations", "difficulty": "Medium",
                "statement": "Given a list of distinct integers nums, return all possible orderings (permutations) in any order.",
                "examples": [
                    {"input": "nums = [1,2,3]", "output": "[[1,2,3],[1,3,2],[2,1,3],[2,3,1],[3,1,2],[3,2,1]]", "explanation": "3! = 6 permutations."}
                ],
                "constraints": ["1 <= len(nums) <= 6"],
                "hints": ["Track which indices are already used with a boolean array.", "When len(path) == len(nums), append path[:]."],
                "starter_code": "def permute(nums: list[int]) -> list[list[int]]:\n    pass\n",
                "expected_time": "O(n * n!)", "expected_space": "O(n)",
                "entry_point": "permute", "arg_types": ["list"], "return_type": "list", "compare_mode": "sorted_nested",
                "raw_tests": [
                    (True, [[1,2,3]]), (True, [[0,1]]),
                    (False, [[1]]), (False, [[-1, 1]]), (False, [[1,2,3,4]]),
                    (False, [[5,6]]), (False, [[3,1,2]]), (False, [[-2,0,2]]),
                    (False, [[10,20]]), (False, [[9,8,7]]),
                ],
            },
            {
                "id": "lc_39", "lc_number": 39, "title": "Combination Sum", "difficulty": "Medium",
                "statement": "Given distinct positive integers `candidates` and a target integer, return all unique combinations whose elements sum to target. Each candidate may be reused unlimited times.",
                "examples": [
                    {"input": "candidates = [2,3,6,7], target = 7", "output": "[[2,2,3],[7]]", "explanation": "Order does not matter."}
                ],
                "constraints": ["1 <= len(candidates) <= 30", "1 <= target <= 40"],
                "hints": ["Pass the starting index `i` (not `i+1`) so numbers can be reused without generating duplicate permutations.", "Sort candidates so you can break early when c > remaining."],
                "starter_code": "def combination_sum(candidates: list[int], target: int) -> list[list[int]]:\n    pass\n",
                "expected_time": "O(2^(T/M))", "expected_space": "O(T/M)",
                "entry_point": "combination_sum", "arg_types": ["list", "int"], "return_type": "list", "compare_mode": "sorted_groups",
                "raw_tests": [
                    (True, [[2,3,6,7], 7]), (True, [[2,3,5], 8]),
                    (False, [[2], 1]), (False, [[2], 2]), (False, [[2], 6]),
                    (False, [[1], 3]), (False, [[3,5], 1]), (False, [[2,4,6], 6]),
                    (False, [[3,4,5], 9]), (False, [[2,3,7], 10]),
                ],
            },
            {
                "id": "lc_79", "lc_number": 79, "title": "Word Search", "difficulty": "Medium",
                "statement": "Given a 2D character grid and a string word, return True if word can be traced along sequentially adjacent (horizontal/vertical) cells without reusing the same cell twice.",
                "examples": [
                    {"input": "board = [['A','B','C','E'],['S','F','C','S'],['A','D','E','E']], word = 'ABCCED'", "output": "true", "explanation": "Valid 4-directional path exists."}
                ],
                "constraints": ["1 <= R, C <= 6", "1 <= len(word) <= 15"],
                "hints": ["Try starting DFS from every cell matching word[0].", "Temporarily overwrite board[r][c] = '#' to mark visited, then restore on backtrack."],
                "starter_code": "def exist(board: list[list[str]], word: str) -> bool:\n    pass\n",
                "expected_time": "O(R*C*3^L)", "expected_space": "O(L)",
                "entry_point": "exist", "arg_types": ["list", "str"], "return_type": "bool", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[["A","B","C","E"],["S","F","C","S"],["A","D","E","E"]], "ABCCED"]),
                    (True, [[["A","B","C","E"],["S","F","C","S"],["A","D","E","E"]], "ABCB"]),
                    (False, [[["A","B","C","E"],["S","F","C","S"],["A","D","E","E"]], "SEE"]),
                    (False, [[["a"]], "a"]), (False, [[["a"]], "b"]),
                    (False, [[["a","b"],["c","d"]], "acdb"]),
                    (False, [[["a","b"],["c","d"]], "abdc"]),
                    (False, [[["a","a"]], "aaa"]),
                    (False, [[["C","A","A"],["A","A","A"],["B","C","D"]], "AAB"]),
                    (False, [[["A","B"],["C","D"]], "ABCD"]),
                ],
            },
            {
                "id": "lc_51", "lc_number": 51, "title": "N-Queens", "difficulty": "Hard",
                "statement": "Place n queens on an n x n chessboard so no two queens attack each other. Return all distinct board solutions using 'Q' and '.' (order does not matter).",
                "examples": [
                    {"input": "n = 4", "output": "2 valid 4x4 boards", "explanation": "No shared row, col, or diagonal."}
                ],
                "constraints": ["1 <= n <= 7"],
                "hints": ["Place one queen per row.", "Track occupied columns `c`, main diagonals `r - c`, and anti-diagonals `r + c` in sets."],
                "starter_code": "def solve_n_queens(n: int) -> list[list[str]]:\n    pass\n",
                "expected_time": "O(n!)", "expected_space": "O(n^2)",
                "entry_point": "solve_n_queens", "arg_types": ["int"], "return_type": "list", "compare_mode": "sorted_nested",
                "raw_tests": [
                    (True, [4]), (True, [1]),
                    (False, [2]), (False, [3]), (False, [5]), (False, [6]),
                    (False, [1]), (False, [4]), (False, [2]), (False, [3]),
                ],
            },
        ],
    },
    {
        "id": "dp_subsets",
        "number": 16,
        "name": "DP on Subsets",
        "category": "Most Asked",
        "file": "16_dp_subsets.json",
        "idea": "Knapsack-style DP: for each item decide whether to take or skip it, storing which sums (or min counts / number of ways) are reachable. Iterate sums backwards for 0/1 (use each item once), or forwards for unbounded reuse.",
        "when_to_use": [
            "Pick items to reach a target sum.",
            "Split into two equal or nearly equal subsets.",
            "Count combinations or find minimum coins."
        ],
        "template": "dp = [True] + [False] * target\nfor x in nums:\n    for s in range(target, x - 1, -1):  # backwards: once each\n        dp[s] = dp[s] or dp[s - x]\nreturn dp[target]",
        "dry_run": "nums=[1,5,11,5]: total=22, target=11 -> dp[11] becomes True using {1,5,5}.",
        "time_complexity": "O(n * target)",
        "space_complexity": "O(target)",
        "problems": [
            {
                "id": "lc_416", "lc_number": 416, "title": "Partition Equal Subset Sum", "difficulty": "Medium",
                "statement": "Given a list of positive integers nums, return True if it can be partitioned into two subsets with equal total sum.",
                "examples": [
                    {"input": "nums = [1,5,11,5]", "output": "true", "explanation": "[1,5,5] and [11] both sum to 11."}
                ],
                "constraints": ["1 <= len(nums) <= 200"],
                "hints": ["If total sum is odd, return False immediately.", "Run 0/1 subset-sum DP targeting total // 2."],
                "starter_code": "def can_partition(nums: list[int]) -> bool:\n    pass\n",
                "expected_time": "O(n * sum)", "expected_space": "O(sum)",
                "entry_point": "can_partition", "arg_types": ["list"], "return_type": "bool", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1,5,11,5]]), (True, [[1,2,3,5]]),
                    (False, [[1]]), (False, [[2,2]]), (False, [[1,2,5]]),
                    (False, [[2,2,3,5]]), (False, [[1,1,1,1,1,1]]),
                    (False, [[3,3,3,4,5]]), (False, [[10,10,10]]),
                    (False, [[14,9,8,4,3,2]]),
                ],
            },
            {
                "id": "lc_494", "lc_number": 494, "title": "Target Sum", "difficulty": "Medium",
                "statement": "Assign '+' or '-' before every integer in nums. Count how many different sign assignments evaluate to `target`.",
                "examples": [
                    {"input": "nums = [1,1,1,1,1], target = 3", "output": "5", "explanation": "Choose one index to get '-'."}
                ],
                "constraints": ["1 <= len(nums) <= 20"],
                "hints": ["Let P be sum of '+' items: P - (total - P) = target -> P = (total + target) // 2.", "Count subsets summing to P using 0/1 knapsack DP."],
                "starter_code": "def find_target_sum_ways(nums: list[int], target: int) -> int:\n    pass\n",
                "expected_time": "O(n * sum)", "expected_space": "O(sum)",
                "entry_point": "find_target_sum_ways", "arg_types": ["list", "int"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1,1,1,1,1], 3]), (True, [[1], 1]),
                    (False, [[1], 2]), (False, [[1], -1]), (False, [[0,0,0], 0]),
                    (False, [[1,0], 1]), (False, [[1,2,3], 0]), (False, [[2,1], 1]),
                    (False, [[1,2,1], 0]), (False, [[1,1,2,3], 1]),
                ],
            },
            {
                "id": "lc_322", "lc_number": 322, "title": "Coin Change", "difficulty": "Medium",
                "statement": "Given coin denominations and a target amount, return the fewest coins needed to make exact change (unlimited supply of each coin), or -1 if impossible.",
                "examples": [
                    {"input": "coins = [1,2,5], amount = 11", "output": "3", "explanation": "5 + 5 + 1 = 11."}
                ],
                "constraints": ["1 <= len(coins) <= 12", "0 <= amount <= 10,000"],
                "hints": ["Initialize dp[0] = 0 and all others to amount + 1.", "Iterate s forwards from c to amount so coins can be reused."],
                "starter_code": "def coin_change(coins: list[int], amount: int) -> int:\n    pass\n",
                "expected_time": "O(amount * len(coins))", "expected_space": "O(amount)",
                "entry_point": "coin_change", "arg_types": ["list", "int"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1,2,5], 11]), (True, [[2], 3]),
                    (False, [[1], 0]), (False, [[1], 2]), (False, [[2,5], 1]),
                    (False, [[1,3,4], 6]), (False, [[186,419,83,408], 6249]),
                    (False, [[5,10], 25]), (False, [[3,7], 11]), (False, [[2,3,5], 10]),
                ],
            },
            {
                "id": "lc_518", "lc_number": 518, "title": "Coin Change II", "difficulty": "Medium",
                "statement": "Given an integer amount and distinct coin denominations (unlimited supply), return the number of combinations that sum to amount.",
                "examples": [
                    {"input": "amount = 5, coins = [1,2,5]", "output": "4", "explanation": "{5}, {2,2,1}, {2,1,1,1}, {1,1,1,1,1}."}
                ],
                "constraints": ["0 <= amount <= 5,000"],
                "hints": ["Put the coin loop on the OUTSIDE so order doesn't double-count permutations.", "dp[0] = 1; for c in coins: for s in range(c, amount+1): dp[s] += dp[s-c]."],
                "starter_code": "def change(amount: int, coins: list[int]) -> int:\n    pass\n",
                "expected_time": "O(amount * len(coins))", "expected_space": "O(amount)",
                "entry_point": "change", "arg_types": ["int", "list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [5, [1,2,5]]), (True, [3, [2]]),
                    (False, [10, [10]]), (False, [0, [1,2]]), (False, [5, [1]]),
                    (False, [4, [1,2,3]]), (False, [7, [2,3,5]]),
                    (False, [10, [2,5,3,6]]), (False, [1, [2,3]]), (False, [6, [1,3,4]]),
                ],
            },
            {
                "id": "lc_1049", "lc_number": 1049, "title": "Last Stone Weight II", "difficulty": "Medium",
                "statement": "Repeatedly smash any two stones x <= y leaving |y - x| behind. Return the smallest possible weight of the last remaining stone (0 if none remain).",
                "examples": [
                    {"input": "stones = [2,7,4,1,8,1]", "output": "1", "explanation": "Equivalent to partitioning into two subsets with minimal difference."}
                ],
                "constraints": ["1 <= len(stones) <= 30"],
                "hints": ["Every smashing sequence assigns +/- signs to stones.", "Find the largest reachable subset sum s <= total // 2.", "Answer is total - 2 * s."],
                "starter_code": "def last_stone_weight_ii(stones: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n * sum)", "expected_space": "O(sum)",
                "entry_point": "last_stone_weight_ii", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[2,7,4,1,8,1]]), (True, [[31,26,33,21,40]]),
                    (False, [[1]]), (False, [[2,2]]), (False, [[1,2]]),
                    (False, [[1,1,1]]), (False, [[5,5,5,5]]),
                    (False, [[1,2,4,8]]), (False, [[6,6,3]]), (False, [[10,4,2,10]]),
                ],
            },
        ],
    },
    {
        "id": "dp_strings",
        "number": 17,
        "name": "DP on Strings",
        "category": "Most Asked",
        "file": "17_dp_strings.json",
        "idea": "Build a 2D table dp[i][j] comparing prefixes s[:i] and t[:j]. When characters match, transition diagonally from dp[i-1][j-1]; otherwise combine top and left neighbors.",
        "when_to_use": [
            "Longest common subsequence, edit distance, delete to match.",
            "Longest palindromic subsequence (string vs its reverse).",
            "Count distinct subsequences."
        ],
        "template": "dp = [[0] * (m + 1) for _ in range(n + 1)]\nfor i in range(1, n + 1):\n    for j in range(1, m + 1):\n        if a[i-1] == b[j-1]:\n            dp[i][j] = dp[i-1][j-1] + 1\n        else:\n            dp[i][j] = max(dp[i-1][j], dp[i][j-1])",
        "dry_run": "a='abcde', b='ace' -> matching chars 'a','c','e' yield LCS = 3.",
        "time_complexity": "O(n * m)",
        "space_complexity": "O(n * m) or O(min(n, m))",
        "problems": [
            {
                "id": "lc_1143", "lc_number": 1143, "title": "Longest Common Subsequence", "difficulty": "Medium",
                "statement": "Given two strings text1 and text2, return the length of their longest common subsequence (0 if none).",
                "examples": [
                    {"input": "text1='abcde', text2='ace'", "output": "3", "explanation": "'ace' is common to both."}
                ],
                "constraints": ["1 <= len(text1), len(text2) <= 1,000"],
                "hints": ["Use (n+1) x (m+1) DP grid.", "Match -> diagonal + 1; mismatch -> max(top, left)."],
                "starter_code": "def longest_common_subsequence(text1: str, text2: str) -> int:\n    pass\n",
                "expected_time": "O(n * m)", "expected_space": "O(n * m)",
                "entry_point": "longest_common_subsequence", "arg_types": ["str", "str"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, ["abcde", "ace"]), (True, ["abc", "def"]),
                    (False, ["abc", "abc"]), (False, ["a", "a"]), (False, ["a", "b"]),
                    (False, ["bl", "yby"]), (False, ["ezupkr", "ubmrapg"]),
                    (False, ["oxcpqrsvwf", "shmtulqrypy"]), (False, ["aaaa", "aa"]),
                    (False, ["abcbdab", "bdcaba"]),
                ],
            },
            {
                "id": "lc_583", "lc_number": 583, "title": "Delete Operation for Two Strings", "difficulty": "Medium",
                "statement": "In one step you may delete any character from either word1 or word2. Return the minimum number of deletions required to make both words identical.",
                "examples": [
                    {"input": "word1='sea', word2='eat'", "output": "2", "explanation": "Delete 's' and 't' to leave 'ea'."}
                ],
                "constraints": ["1 <= len(word1), len(word2) <= 500"],
                "hints": ["Find the Longest Common Subsequence length `lcs`.", "Answer is len(word1) + len(word2) - 2 * lcs."],
                "starter_code": "def min_distance(word1: str, word2: str) -> int:\n    pass\n",
                "expected_time": "O(n * m)", "expected_space": "O(n * m)",
                "entry_point": "min_distance", "arg_types": ["str", "str"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, ["sea", "eat"]), (True, ["leetcode", "etco"]),
                    (False, ["a", "a"]), (False, ["a", "b"]), (False, ["abc", "abc"]),
                    (False, ["abc", "def"]), (False, ["abcd", "bc"]),
                    (False, ["intention", "execution"]), (False, ["park", "spake"]),
                    (False, ["aaaa", "a"]),
                ],
            },
            {
                "id": "lc_516", "lc_number": 516, "title": "Longest Palindromic Subsequence", "difficulty": "Medium",
                "statement": "Given a string s, return the length of the longest subsequence of s that reads the same forwards and backwards.",
                "examples": [
                    {"input": "s = 'bbbab'", "output": "4", "explanation": "'bbbb' has length 4."}
                ],
                "constraints": ["1 <= len(s) <= 1,000"],
                "hints": ["The longest palindromic subsequence of s is simply LCS(s, s[::-1])."],
                "starter_code": "def longest_palindrome_subseq(s: str) -> int:\n    pass\n",
                "expected_time": "O(n^2)", "expected_space": "O(n^2)",
                "entry_point": "longest_palindrome_subseq", "arg_types": ["str"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, ["bbbab"]), (True, ["cbbd"]),
                    (False, ["a"]), (False, ["aa"]), (False, ["ab"]),
                    (False, ["racecar"]), (False, ["agbdba"]),
                    (False, ["abcdef"]), (False, ["aaaa"]), (False, ["abacaba"]),
                ],
            },
            {
                "id": "lc_72", "lc_number": 72, "title": "Edit Distance", "difficulty": "Medium",
                "statement": "Given word1 and word2, return the minimum number of single-character insertions, deletions, or replacements needed to transform word1 into word2.",
                "examples": [
                    {"input": "word1='horse', word2='ros'", "output": "3", "explanation": "horse -> rorse -> rose -> ros."}
                ],
                "constraints": ["0 <= len(word1), len(word2) <= 500"],
                "hints": ["Base cases: dp[i][0] = i and dp[0][j] = j.", "Match: dp[i-1][j-1]. Mismatch: 1 + min(delete, insert, replace)."],
                "starter_code": "def edit_distance(word1: str, word2: str) -> int:\n    pass\n",
                "expected_time": "O(n * m)", "expected_space": "O(n * m)",
                "entry_point": "edit_distance", "arg_types": ["str", "str"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, ["horse", "ros"]), (True, ["intention", "execution"]),
                    (False, ["", ""]), (False, ["", "abc"]), (False, ["abc", ""]),
                    (False, ["a", "a"]), (False, ["a", "b"]),
                    (False, ["kitten", "sitting"]), (False, ["abc", "yabd"]),
                    (False, ["saturday", "sunday"]),
                ],
            },
            {
                "id": "lc_115", "lc_number": 115, "title": "Distinct Subsequences", "difficulty": "Hard",
                "statement": "Given strings s and t, count how many distinct subsequences of s equal t.",
                "examples": [
                    {"input": "s='rabbbit', t='rabbit'", "output": "3", "explanation": "Choose which of the 3 'b's to omit."}
                ],
                "constraints": ["1 <= len(s), len(t) <= 1,000"],
                "hints": ["Use 1D DP array of size len(t)+1 with dp[0] = 1.", "Iterate j backwards from m down to 1: if s[i-1] == t[j-1], dp[j] += dp[j-1]."],
                "starter_code": "def num_distinct(s: str, t: str) -> int:\n    pass\n",
                "expected_time": "O(n * m)", "expected_space": "O(m)",
                "entry_point": "num_distinct", "arg_types": ["str", "str"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, ["rabbbit", "rabbit"]), (True, ["babgbag", "bag"]),
                    (False, ["a", "a"]), (False, ["a", "b"]), (False, ["abc", "abcd"]),
                    (False, ["aaaa", "aa"]), (False, ["abab", "ab"]),
                    (False, ["aaa", "aaa"]), (False, ["aabb", "ab"]), (False, ["xyz", "z"]),
                ],
            },
        ],
    },
    {
        "id": "trie",
        "number": 18,
        "name": "Trie",
        "category": "Most Asked",
        "file": "18_trie.json",
        "idea": "A prefix tree of characters where each root-to-node path spells a prefix. Insert, exact search, and prefix checks all run in O(word length) regardless of dictionary size.",
        "when_to_use": [
            "Prefix search and autocomplete.",
            "Many words and repeated lookups.",
            "Board word search against a dictionary."
        ],
        "template": "class Trie:\n    def __init__(self): self.root = {}\n    def insert(self, w):\n        node = self.root\n        for ch in w: node = node.setdefault(ch, {})\n        node['$'] = True\n    def starts_with(self, p):\n        node = self.root\n        for ch in p:\n            if ch not in node: return False\n            node = node[ch]\n        return True",
        "dry_run": "Insert 'app' and 'apple': shared path a->p->p has end marker '$' at second 'p' and at 'e'.",
        "time_complexity": "O(L) per operation",
        "space_complexity": "O(total characters)",
        "problems": [
            {
                "id": "lc_208", "lc_number": 208, "title": "Implement Trie (Prefix Tree)", "difficulty": "Medium",
                "statement": "Implement Trie with insert(word), search(word) -> bool, and startsWith(prefix) -> bool.",
                "examples": [
                    {"input": "insert('apple'), search('apple'), search('app'), startsWith('app')", "output": "[null, true, false, true]", "explanation": "'app' is a prefix, not yet inserted."}
                ],
                "constraints": ["Lowercase English letters only."],
                "hints": ["Use nested dictionaries with '$' marking word endings.", "search checks '$' in final node; startsWith only checks the path exists."],
                "starter_code": "class Trie:\n    def __init__(self):\n        pass\n\n    def insert(self, word: str) -> None:\n        pass\n\n    def search(self, word: str) -> bool:\n        pass\n\n    def startsWith(self, prefix: str) -> bool:\n        pass\n",
                "expected_time": "O(L)", "expected_space": "O(total chars)",
                "mode": "class", "entry_point": "Trie", "compare_mode": "exact",
                "raw_class_tests": [
                    (True, ["Trie","insert","search","search","startsWith","insert","search"], [[],["apple"],["apple"],["app"],["app"],["app"],["app"]]),
                    (True, ["Trie","search","startsWith"], [[],["a"],["a"]]),
                    (False, ["Trie","insert","search","startsWith"], [[],["hello"],["hell"],["hell"]]),
                    (False, ["Trie","insert","insert","search","search"], [[],["cat"],["car"],["cat"],["cab"]]),
                    (False, ["Trie","insert","startsWith","startsWith"], [[],["nerpy"],["ner"],["nep"]]),
                    (False, ["Trie","insert","search","search"], [[],["a"],["a"],["aa"]]),
                    (False, ["Trie","insert","startsWith"], [[],["python"],[""]]),
                    (False, ["Trie","insert","insert","search"], [[],["bat"],["bath"],["bat"]]),
                    (False, ["Trie","insert","search"], [[],["dog"],["doge"]]),
                    (False, ["Trie","insert","insert","startsWith","search"], [[],["foo"],["foobar"],["foob"],["fooba"]]),
                ],
            },
            {
                "id": "lc_648", "lc_number": 648, "title": "Replace Words", "difficulty": "Medium",
                "statement": "Given a list of root words and a space-separated sentence, replace every word in the sentence with the shortest root from the dictionary that is its prefix.",
                "examples": [
                    {"input": "dictionary=['cat','bat','rat'], sentence='the cattle was rattled by the battery'", "output": "'the cat was rat by the bat'", "explanation": "Shortest matching prefix wins."}
                ],
                "constraints": ["1 <= len(dictionary) <= 1,000"],
                "hints": ["Insert all roots into a Trie.", "Walk each sentence word character by character and stop at the FIRST end-of-word marker."],
                "starter_code": "def replace_words(dictionary: list[str], sentence: str) -> str:\n    pass\n",
                "expected_time": "O(total chars)", "expected_space": "O(dict chars)",
                "entry_point": "replace_words", "arg_types": ["list", "str"], "return_type": "str", "compare_mode": "exact",
                "raw_tests": [
                    (True, [["cat","bat","rat"], "the cattle was rattled by the battery"]),
                    (True, [["a","b","c"], "aadsfasf absbs bbab cadsfafs"]),
                    (False, [["a","aa","aaa"], "aa aaaa aaa"]),
                    (False, [["cat","cater"], "caterpillar"]),
                    (False, [["xyz"], "hello world"]),
                    (False, [["pro","gram"], "program grammar"]),
                    (False, [["do"], "dog doing done"]),
                    (False, [["e"], "every single elephant"]),
                    (False, [["ab","abc"], "abcdef"]),
                    (False, [["sun"], "sunny Sunday sunset"]),
                ],
            },
            {
                "id": "lc_1268", "lc_number": 1268, "title": "Search Suggestions System", "difficulty": "Medium",
                "statement": "As each character of `search_word` is typed, return up to 3 lexicographically smallest product names sharing the typed prefix so far.",
                "examples": [
                    {"input": "products=['mobile','mouse','moneypot','monitor','mousepad'], search_word='mouse'", "output": "5 suggestion lists", "explanation": "Sorted matches limited to 3."}
                ],
                "constraints": ["1 <= len(products) <= 1,000"],
                "hints": ["Sort products lexicographically.", "Use bisect_left (or a Trie) for each prefix and take up to 3 matching items."],
                "starter_code": "def suggested_products(products: list[str], search_word: str) -> list[list[str]]:\n    pass\n",
                "expected_time": "O(n log n + L log n)", "expected_space": "O(n)",
                "entry_point": "suggested_products", "arg_types": ["list", "str"], "return_type": "list", "compare_mode": "exact",
                "raw_tests": [
                    (True, [["mobile","mouse","moneypot","monitor","mousepad"], "mouse"]),
                    (True, [["havana"], "havana"]),
                    (False, [["havana"], "tatiana"]),
                    (False, [["bags","baggage","banner","box","cloths"], "bags"]),
                    (False, [["a","b","c"], "a"]),
                    (False, [["app","apple","apply","apt"], "ap"]),
                    (False, [["code","coding","coder","coders"], "code"]),
                    (False, [["x","y"], "z"]),
                    (False, [["cat","car","cab","cap"], "ca"]),
                    (False, [["one"], "o"]),
                ],
            },
            {
                "id": "lc_211", "lc_number": 211, "title": "Design Add and Search Words Data Structure", "difficulty": "Medium",
                "statement": "Design WordDictionary with addWord(word) and search(word). In search, '.' matches any single lowercase letter.",
                "examples": [
                    {"input": "addWord('bad'), addWord('dad'), search('.ad'), search('b..')", "output": "[null,null,true,true]", "explanation": "'.' acts as a single-char wildcard."}
                ],
                "constraints": ["Lowercase letters and '.' in search."],
                "hints": ["Insert words into a Trie.", "When search encounters '.', DFS across all child branches (except '$')."],
                "starter_code": "class WordDictionary:\n    def __init__(self):\n        pass\n\n    def addWord(self, word: str) -> None:\n        pass\n\n    def search(self, word: str) -> bool:\n        pass\n",
                "expected_time": "O(L) exact, branching on '.'", "expected_space": "O(total chars)",
                "mode": "class", "entry_point": "WordDictionary", "compare_mode": "exact",
                "raw_class_tests": [
                    (True, ["WordDictionary","addWord","addWord","addWord","search","search","search","search"], [[],["bad"],["dad"],["mad"],["pad"],["bad"],[".ad"],["b.."]]),
                    (True, ["WordDictionary","addWord","search","search"], [[],["a"],["a"],["."]]),
                    (False, ["WordDictionary","addWord","search"], [[],["abc"],["..."]]),
                    (False, ["WordDictionary","addWord","search"], [[],["abc"],[".."]]),
                    (False, ["WordDictionary","addWord","search"], [[],["abc"],["a.c"]]),
                    (False, ["WordDictionary","addWord","addWord","search"], [[],["at"],["and"],[".at"]]),
                    (False, ["WordDictionary","search"], [[],["a"]]),
                    (False, ["WordDictionary","addWord","search","search"], [[],["dog"],["d.g"],["d.d"]]),
                    (False, ["WordDictionary","addWord","search"], [[],["hello"],["h...o"]]),
                    (False, ["WordDictionary","addWord","search"], [[],["ab"],[".."]]),
                ],
            },
            {
                "id": "lc_212", "lc_number": 212, "title": "Word Search II", "difficulty": "Hard",
                "statement": "Given a 2D letter board and a list of dictionary words, return all words from the list that can be formed by following orthogonally adjacent cells without reusing a cell within one word (any order).",
                "examples": [
                    {"input": "board=[['o','a','a','n'],['e','t','a','e'],['i','h','k','r'],['i','f','l','v']], words=['oath','pea','eat','rain']", "output": "['eat','oath']", "explanation": "Both words exist on the board."}
                ],
                "constraints": ["1 <= R, C <= 12"],
                "hints": ["Build a Trie of all target words so you can search all of them simultaneously in one DFS pass.", "Pop found words from the Trie to avoid duplicates and prune empty branches."],
                "starter_code": "def find_words(board: list[list[str]], words: list[str]) -> list[str]:\n    pass\n",
                "expected_time": "O(R*C*4*3^(L-1))", "expected_space": "O(total dict chars)",
                "entry_point": "find_words", "arg_types": ["list", "list"], "return_type": "list", "compare_mode": "sorted",
                "raw_tests": [
                    (True, [[["o","a","a","n"],["e","t","a","e"],["i","h","k","r"],["i","f","l","v"]], ["oath","pea","eat","rain"]]),
                    (True, [[["a","b"],["c","d"]], ["abcb"]]),
                    (False, [[["a"]], ["a"]]), (False, [[["a"]], ["b"]]),
                    (False, [[["a","b"],["c","d"]], ["ab","ac","bd","cd","abcd"]]),
                    (False, [[["a","a"]], ["aaa"]]), (False, [[["a","a"]], ["aa","a"]]),
                    (False, [[["c","a","t"]], ["cat","at","tac","dog"]]),
                    (False, [[["d"],["o"],["g"]], ["dog","god","do","go"]]),
                    (False, [[["a","b","c"],["d","e","f"]], ["abe","def","xyz"]]),
                ],
            },
        ],
    },
    {
        "id": "bit_manipulation",
        "number": 19,
        "name": "Bit Manipulation",
        "category": "Most Asked",
        "file": "19_bit_manipulation.json",
        "idea": "Exploit binary properties: XOR cancels equal pairs (x ^ x == 0), `n & (n - 1)` clears the lowest set bit, and shifts inspect or build 32-bit values in O(1) extra space.",
        "when_to_use": [
            "'Every element appears twice except one.'",
            "Counting set bits, checking powers of two, reversing bits.",
            "Strict O(1) extra space with integers."
        ],
        "template": "ans = 0\nfor x in nums:\n    ans ^= x  # pairs cancel\n\ndef count_bits(n):\n    c = 0\n    while n:\n        n &= n - 1  # clear lowest 1-bit\n        c += 1\n    return c",
        "dry_run": "[4, 1, 2, 1, 2]: 4 ^ 1 ^ 2 ^ 1 ^ 2 = 4.",
        "time_complexity": "O(n) or O(number of bits)",
        "space_complexity": "O(1)",
        "problems": [
            {
                "id": "lc_136", "lc_number": 136, "title": "Single Number", "difficulty": "Easy",
                "statement": "Every integer in nums appears exactly twice except one element that appears once. Find that single element in O(n) time and O(1) extra space.",
                "examples": [
                    {"input": "nums = [4,1,2,1,2]", "output": "4", "explanation": "Pairs cancel via XOR."}
                ],
                "constraints": ["1 <= len(nums) <= 30,000"],
                "hints": ["XOR is commutative and associative, with x ^ x = 0 and x ^ 0 = x."],
                "starter_code": "def single_number(nums: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "single_number", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[4,1,2,1,2]]), (True, [[2,2,1]]),
                    (False, [[1]]), (False, [[-1,-1,-2]]), (False, [[0,1,0]]),
                    (False, [[7,3,5,3,7]]), (False, [[10,20,30,20,10]]),
                    (False, [[99,0,99]]), (False, [[5,4,3,2,1,2,3,4,5]]),
                    (False, [[-5, 10, -5]]),
                ],
            },
            {
                "id": "lc_191", "lc_number": 191, "title": "Number of 1 Bits", "difficulty": "Easy",
                "statement": "Given a non-negative integer n, return its Hamming weight — the count of set bits (1s) in its binary representation.",
                "examples": [
                    {"input": "n = 11", "output": "3", "explanation": "11 is 1011 in binary (three 1s)."}
                ],
                "constraints": ["0 <= n <= 2^31 - 1"],
                "hints": ["Repeatedly execute n &= n - 1 and increment a counter until n == 0."],
                "starter_code": "def hamming_weight(n: int) -> int:\n    pass\n",
                "expected_time": "O(set bits)", "expected_space": "O(1)",
                "entry_point": "hamming_weight", "arg_types": ["int"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [11]), (True, [128]),
                    (False, [0]), (False, [1]), (False, [7]), (False, [15]),
                    (False, [255]), (False, [1023]), (False, [2147483645]), (False, [42]),
                ],
            },
            {
                "id": "lc_338", "lc_number": 338, "title": "Counting Bits", "difficulty": "Easy",
                "statement": "Given a non-negative integer n, return a list ans of length n + 1 where ans[i] is the number of 1-bits in i.",
                "examples": [
                    {"input": "n = 5", "output": "[0,1,1,2,1,2]", "explanation": "0, 1, 10, 11, 100, 101."}
                ],
                "constraints": ["0 <= n <= 100,000"],
                "hints": ["Reuse earlier results: dp[i] = dp[i >> 1] + (i & 1)."],
                "starter_code": "def count_bits(n: int) -> list[int]:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(n)",
                "entry_point": "count_bits", "arg_types": ["int"], "return_type": "list", "compare_mode": "exact",
                "raw_tests": [
                    (True, [5]), (True, [2]),
                    (False, [0]), (False, [1]), (False, [3]), (False, [4]),
                    (False, [7]), (False, [8]), (False, [10]), (False, [16]),
                ],
            },
            {
                "id": "lc_268", "lc_number": 268, "title": "Missing Number", "difficulty": "Easy",
                "statement": "Given n distinct numbers drawn from the range [0, n], return the single number from that range that is missing.",
                "examples": [
                    {"input": "nums = [3,0,1]", "output": "2", "explanation": "Range [0..3] is missing 2."}
                ],
                "constraints": ["1 <= len(nums) <= 10,000"],
                "hints": ["XOR all indices 0..n with all elements in nums — everything cancels except the missing number."],
                "starter_code": "def missing_number(nums: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "missing_number", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[3,0,1]]), (True, [[0,1]]),
                    (False, [[9,6,4,2,3,5,7,0,1]]), (False, [[0]]), (False, [[1]]),
                    (False, [[1,2,3]]), (False, [[0,1,2]]), (False, [[0,2]]),
                    (False, [[4,2,1,0]]), (False, [[5,3,2,1,0]]),
                ],
            },
            {
                "id": "lc_190", "lc_number": 190, "title": "Reverse Bits", "difficulty": "Easy",
                "statement": "Reverse the bits of a given 32-bit unsigned integer n and return the resulting unsigned integer.",
                "examples": [
                    {"input": "n = 43261596", "output": "964176192", "explanation": "All 32 bits reversed end-to-end."}
                ],
                "constraints": ["0 <= n <= 2^32 - 1"],
                "hints": ["Loop 32 times: shift res left by 1, OR with (n & 1), shift n right by 1."],
                "starter_code": "def reverse_bits(n: int) -> int:\n    pass\n",
                "expected_time": "O(1)", "expected_space": "O(1)",
                "entry_point": "reverse_bits", "arg_types": ["int"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [43261596]), (True, [4294967293]),
                    (False, [0]), (False, [1]), (False, [2]), (False, [2147483648]),
                    (False, [4294967295]), (False, [255]), (False, [15]), (False, [3]),
                ],
            },
        ],
    },
    {
        "id": "greedy",
        "number": 20,
        "name": "Greedy",
        "category": "Most Asked",
        "file": "20_greedy.json",
        "idea": "Commit to the locally optimal choice at each step without reconsidering past decisions. Works whenever an exchange argument proves the local choice never blocks a global optimum.",
        "when_to_use": [
            "Sort first, then pick smallest / largest / earliest ending.",
            "Minimum jumps, arrows, or gas-station start index.",
            "Tracking farthest reachable index so far."
        ],
        "template": "far = 0\nfor i, x in enumerate(nums):\n    if i > far:\n        return False  # stuck\n    far = max(far, i + x)\nreturn True",
        "dry_run": "Jump Game [2,3,1,1,4]: far goes 2 -> 4 -> reaches last index True.",
        "time_complexity": "O(n) or O(n log n)",
        "space_complexity": "O(1)",
        "problems": [
            {
                "id": "lc_455", "lc_number": 455, "title": "Assign Cookies", "difficulty": "Easy",
                "statement": "Each child i requires a cookie of size at least g[i], and cookie sizes are given in s. Assign at most one cookie per child to maximize the number of content children.",
                "examples": [
                    {"input": "g = [1,2,3], s = [1,1]", "output": "1", "explanation": "Only one child with greed 1 is satisfied."}
                ],
                "constraints": ["1 <= len(g) <= 30,000", "0 <= len(s) <= 30,000"],
                "hints": ["Sort both g and s.", "Match the smallest remaining cookie that satisfies the least greedy remaining child."],
                "starter_code": "def find_content_children(g: list[int], s: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n log n + m log m)", "expected_space": "O(1)",
                "entry_point": "find_content_children", "arg_types": ["list", "list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1,2,3], [1,1]]), (True, [[1,2], [1,2,3]]),
                    (False, [[1,2,3], []]), (False, [[10,9,8,7], [5,6,7,8]]),
                    (False, [[1], [1]]), (False, [[2], [1]]),
                    (False, [[1,1,1], [1,1,1]]), (False, [[5,4,3], [6,5,4]]),
                    (False, [[1,2,3], [3]]), (False, [[2,3,4], [1,2,3,4,5]]),
                ],
            },
            {
                "id": "lc_55", "lc_number": 55, "title": "Jump Game", "difficulty": "Medium",
                "statement": "At index i you may jump forward by at most nums[i] steps. Starting at index 0, return True if you can reach the last index.",
                "examples": [
                    {"input": "nums = [2,3,1,1,4]", "output": "true", "explanation": "0->1->4 reaches the end."},
                    {"input": "nums = [3,2,1,0,4]", "output": "false", "explanation": "Always trapped at index 3."}
                ],
                "constraints": ["1 <= len(nums) <= 10,000"],
                "hints": ["Track `far`, the largest reachable index so far.", "If the current index i > far, you are stuck and return False."],
                "starter_code": "def can_jump(nums: list[int]) -> bool:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "can_jump", "arg_types": ["list"], "return_type": "bool", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[2,3,1,1,4]]), (True, [[3,2,1,0,4]]),
                    (False, [[0]]), (False, [[0,1]]), (False, [[1,0]]),
                    (False, [[2,0,0]]), (False, [[1,1,1,1]]), (False, [[1,0,1,0]]),
                    (False, [[4,0,0,0,0]]), (False, [[2,5,0,0]]),
                ],
            },
            {
                "id": "lc_763", "lc_number": 763, "title": "Partition Labels", "difficulty": "Medium",
                "statement": "Split string s into as many contiguous parts as possible so that no letter appears in more than one part. Return the list of part lengths.",
                "examples": [
                    {"input": "s = 'ababcbacadefegdehijhklij'", "output": "[9,7,8]", "explanation": "Each slice closes once all its letters' last occurrences are inside."}
                ],
                "constraints": ["1 <= len(s) <= 500"],
                "hints": ["Precompute the last index of every character.", "Extend `end = max(end, last[ch])`; cut a partition whenever `i == end`."],
                "starter_code": "def partition_labels(s: str) -> list[int]:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "partition_labels", "arg_types": ["str"], "return_type": "list", "compare_mode": "exact",
                "raw_tests": [
                    (True, ["ababcbacadefegdehijhklij"]), (True, ["eccbbbbdec"]),
                    (False, ["a"]), (False, ["abcdef"]), (False, ["aaaaaa"]),
                    (False, ["abac"]), (False, ["aabbcc"]), (False, ["abca"]),
                    (False, ["qiejxqfnqceocmy"]), (False, ["xyzzyxab"]),
                ],
            },
            {
                "id": "lc_134", "lc_number": 134, "title": "Gas Station", "difficulty": "Medium",
                "statement": "Around a circular route of gas stations, station i gives gas[i] fuel and costs cost[i] to reach i+1. Return the unique starting index to complete one full loop, or -1 if impossible.",
                "examples": [
                    {"input": "gas=[1,2,3,4,5], cost=[3,4,5,1,2]", "output": "3", "explanation": "Starting at 3 completes the loop with gas to spare."}
                ],
                "constraints": ["1 <= len(gas) <= 100,000"],
                "hints": ["If sum(gas) < sum(cost), no loop is possible (-1).", "Whenever running tank drops below 0 at station i, reset tank = 0 and set start = i + 1."],
                "starter_code": "def can_complete_circuit(gas: list[int], cost: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "can_complete_circuit", "arg_types": ["list", "list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1,2,3,4,5], [3,4,5,1,2]]), (True, [[2,3,4], [3,4,3]]),
                    (False, [[5,1,2,3,4], [4,4,1,5,1]]),
                    (False, [[1], [1]]), (False, [[1], [2]]),
                    (False, [[3,1,1], [1,2,2]]), (False, [[4,5,2,6,5,3], [3,2,7,3,2,9]]),
                    (False, [[0,0,0], [0,0,0]]), (False, [[2,0,3], [1,2,2]]),
                    (False, [[1,2,3,4], [2,2,2,4]]),
                ],
            },
            {
                "id": "lc_45", "lc_number": 45, "title": "Jump Game II", "difficulty": "Medium",
                "statement": "Each element nums[i] is the maximum jump length from index i. Guaranteed you can reach the last index, return the minimum number of jumps required.",
                "examples": [
                    {"input": "nums = [2,3,1,1,4]", "output": "2", "explanation": "0 -> 1 -> 4 takes 2 jumps."}
                ],
                "constraints": ["1 <= len(nums) <= 10,000"],
                "hints": ["Treat jumps like BFS levels: track current level end `cur_end` and next farthest reach `far`.", "When i reaches `cur_end`, increment jumps and set cur_end = far."],
                "starter_code": "def jump(nums: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "jump", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[2,3,1,1,4]]), (True, [[2,3,0,1,4]]),
                    (False, [[0]]), (False, [[1,2]]), (False, [[1,1,1,1]]),
                    (False, [[5,1,1,1,1]]), (False, [[2,1,1,1,1]]),
                    (False, [[1,2,1,1,1]]), (False, [[3,2,1,1,4]]),
                    (False, [[4,1,1,3,1,1,1]]),
                ],
            },
        ],
    },
]
