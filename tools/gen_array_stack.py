"""Pattern definitions and test specs for Patterns 02–08 (Array + Pointers & Stack)."""

PATTERNS = [
    {
        "id": "sliding_window",
        "number": 2,
        "name": "Sliding Window",
        "category": "Array",
        "file": "02_sliding_window.json",
        "idea": "Maintain a contiguous window [l, r] over the sequence. Expand r to include new elements, and shrink l whenever the window violates a constraint (or exceeds size k). Every element enters and leaves the window at most once, keeping the scan O(n).",
        "when_to_use": [
            "The prompt asks for a contiguous subarray or substring.",
            "You need the longest, shortest, or maximum-sum slice of size k.",
            "Phrases like 'at most K distinct', 'without repeating', or 'minimum window'."
        ],
        "template": "seen, l, best = {}, 0, 0\nfor r, ch in enumerate(s):\n    seen[ch] = seen.get(ch, 0) + 1\n    while seen[ch] > 1:  # window broke rule\n        seen[s[l]] -= 1\n        l += 1\n    best = max(best, r - l + 1)",
        "dry_run": "String \"abcabcbb\":\n1. Expand r=0..2 -> \"abc\" (len 3).\n2. r=3 ('a') repeats -> shrink l past first 'a' -> \"bca\" (len 3).\n3. Continue until end; maximum unique window length is 3.",
        "time_complexity": "O(n)",
        "space_complexity": "O(k) or O(alphabet)",
        "problems": [
            {
                "id": "lc_643", "lc_number": 643, "title": "Maximum Average Subarray I", "difficulty": "Easy",
                "statement": "Given an integer array nums and an integer k, find the contiguous subarray of length exactly k that has the highest average value, and return that average as a float.",
                "examples": [
                    {"input": "nums = [1, 12, -5, -6, 50, 3], k = 4", "output": "12.75", "explanation": "(12 - 5 - 6 + 50) / 4 = 12.75."},
                    {"input": "nums = [5], k = 1", "output": "5.0", "explanation": "Only one window exists."}
                ],
                "constraints": ["1 <= k <= len(nums) <= 100,000", "-10^4 <= nums[i] <= 10^4"],
                "hints": ["Compute the sum of the first k items.", "Slide the window right by adding nums[i] and subtracting nums[i - k].", "Divide the maximum window sum by k at the end."],
                "starter_code": "def find_max_average(nums: list[int], k: int) -> float:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "find_max_average", "arg_types": ["list", "int"], "return_type": "float", "compare_mode": "float_tol",
                "raw_tests": [
                    (True, [[1, 12, -5, -6, 50, 3], 4]),
                    (True, [[5], 1]),
                    (False, [[-1, -2, -3, -4], 2]),
                    (False, [[0, 4, 0, 3, 2], 1]),
                    (False, [[7, 4, 5, 8, 8, 3, 9, 8, 7, 6], 7]),
                    (False, [[1, 2, 3, 4, 5], 5]),
                    (False, [[-10, 10, -10, 10], 2]),
                    (False, [[100, -1, 100, -1], 2]),
                    (False, [[0, 0, 0, 0], 3]),
                    (False, [[3, 3, 4, 3, 0], 3]),
                ],
            },
            {
                "id": "lc_3", "lc_number": 3, "title": "Longest Substring Without Repeating Characters", "difficulty": "Medium",
                "statement": "Given a string s, return the length of the longest contiguous substring that contains no duplicate characters.",
                "examples": [
                    {"input": "s = \"abcabcbb\"", "output": "3", "explanation": "\"abc\" has length 3 with all unique characters."},
                    {"input": "s = \"bbbbb\"", "output": "1", "explanation": "Every character is the same, so the max length is 1."}
                ],
                "constraints": ["0 <= len(s) <= 50,000", "s may contain letters, digits, symbols, and spaces."],
                "hints": ["Store the last seen index of each character in a dictionary.", "When you see a duplicate inside the current window [l, r], jump l to seen[ch] + 1.", "Update best = max(best, r - l + 1) at every step."],
                "starter_code": "def length_of_longest_substring(s: str) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(min(n, alphabet))",
                "entry_point": "length_of_longest_substring", "arg_types": ["str"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, ["abcabcbb"]), (True, ["bbbbb"]),
                    (False, ["pwwkew"]), (False, [""]), (False, [" "]),
                    (False, ["au"]), (False, ["dvdf"]), (False, ["abba"]),
                    (False, ["abcdefg"]), (False, ["a1b2c3a4b5"]), (False, ["tmmzuxt"]),
                ],
            },
            {
                "id": "lc_209", "lc_number": 209, "title": "Minimum Size Subarray Sum", "difficulty": "Medium",
                "statement": "Given a positive integer target and a list of positive integers nums, return the smallest length of a contiguous subarray whose sum is at least target. Return 0 if no such subarray exists.",
                "examples": [
                    {"input": "target = 7, nums = [2, 3, 1, 2, 4, 3]", "output": "2", "explanation": "[4, 3] has sum 7 and length 2."},
                    {"input": "target = 11, nums = [1, 1, 1, 1, 1]", "output": "0", "explanation": "The total sum is only 5."}
                ],
                "constraints": ["1 <= len(nums) <= 100,000", "1 <= nums[i] <= 10,000"],
                "hints": ["Because all numbers are positive, expanding r increases the sum and shrinking l decreases it.", "Whenever total >= target, record the length and shrink from the left.", "Return 0 if the best length was never updated."],
                "starter_code": "def min_subarray_len(target: int, nums: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "min_subarray_len", "arg_types": ["int", "list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [7, [2, 3, 1, 2, 4, 3]]),
                    (True, [11, [1, 1, 1, 1, 1]]),
                    (False, [4, [1, 4, 4]]),
                    (False, [15, [1, 2, 3, 4, 5]]),
                    (False, [10, [10]]),
                    (False, [11, [10]]),
                    (False, [100, [1, 2, 3, 4, 5]]),
                    (False, [6, [1, 1, 1, 1, 6]]),
                    (False, [5, [2, 3, 1, 1, 1, 1]]),
                    (False, [8, [3, 4, 1, 1, 6]]),
                ],
            },
            {
                "id": "lc_424", "lc_number": 424, "title": "Longest Repeating Character Replacement", "difficulty": "Medium",
                "statement": "Given an uppercase string s and an integer k, you may replace at most k characters with any other uppercase letter. Return the length of the longest substring that can be turned into all identical characters.",
                "examples": [
                    {"input": "s = \"ABAB\", k = 2", "output": "4", "explanation": "Replace both A's or both B's to get length 4."},
                    {"input": "s = \"AABABBA\", k = 1", "output": "4", "explanation": "Change one B in \"AABA\" -> \"AAAA\"."}
                ],
                "constraints": ["1 <= len(s) <= 100,000", "0 <= k <= len(s)"],
                "hints": ["A window is valid when (window_len - max_freq) <= k.", "Track character counts and the highest frequency seen in the window.", "When invalid, shrink from the left by 1."],
                "starter_code": "def character_replacement(s: str, k: int) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "character_replacement", "arg_types": ["str", "int"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, ["ABAB", 2]), (True, ["AABABBA", 1]),
                    (False, ["AAAA", 0]), (False, ["ABCD", 0]),
                    (False, ["ABCD", 3]), (False, ["A", 0]),
                    (False, ["ABBB", 2]), (False, ["BAAAB", 2]),
                    (False, ["KRSCDCSONAJNHLBMDQGIFCPEKPOHQIHLTDFQKLKLK", 4]),
                    (False, ["XYZZYZZ", 1]),
                ],
            },
            {
                "id": "lc_76", "lc_number": 76, "title": "Minimum Window Substring", "difficulty": "Hard",
                "statement": "Given two strings s and t, return the shortest contiguous substring of s that includes every character of t with at least the same multiplicity. If none exists, return an empty string.",
                "examples": [
                    {"input": "s = \"ADOBECODEBANC\", t = \"ABC\"", "output": "\"BANC\"", "explanation": "\"BANC\" is the shortest window containing A, B, and C."},
                    {"input": "s = \"a\", t = \"aa\"", "output": "\"\"", "explanation": "s does not contain two 'a' characters."}
                ],
                "constraints": ["1 <= len(s), len(t) <= 100,000", "Case-sensitive English letters."],
                "hints": ["Keep a frequency map `need` for t and a counter `missing` of unmatched chars.", "Expand r until `missing == 0`, then shrink l while still valid to minimize length.", "Track the best start index and window length."],
                "starter_code": "def min_window(s: str, t: str) -> str:\n    pass\n",
                "expected_time": "O(n + m)", "expected_space": "O(alphabet)",
                "entry_point": "min_window", "arg_types": ["str", "str"], "return_type": "str", "compare_mode": "exact",
                "raw_tests": [
                    (True, ["ADOBECODEBANC", "ABC"]), (True, ["a", "aa"]),
                    (False, ["a", "a"]), (False, ["ab", "b"]),
                    (False, ["ab", "a"]), (False, ["abc", "cba"]),
                    (False, ["aaflslflsldkalskaaa", "aaa"]),
                    (False, ["xyz", "a"]), (False, ["bbaa", "aba"]),
                    (False, ["cabwefgewcwaefgcf", "cae"]),
                ],
            },
        ],
    },
    {
        "id": "prefix_sum",
        "number": 3,
        "name": "Prefix Sum",
        "category": "Array",
        "file": "03_prefix_sum.json",
        "idea": "Precompute running totals P where P[i] is the sum of the first i elements. Any range sum [l..r] becomes O(1): P[r + 1] - P[l]. Combined with a hashmap of seen prefix sums, you can count or maximize subarrays matching a target sum in linear time.",
        "when_to_use": [
            "Many repeated range sum queries on an immutable array.",
            "Count or find subarrays with sum equal to k (especially with negative numbers).",
            "Balance left side vs right side sums."
        ],
        "template": "P = [0]\nfor x in a:\n    P.append(P[-1] + x)\n# sum(a[l..r]) == P[r + 1] - P[l]\n\ncnt, run, seen = 0, 0, {0: 1}\nfor x in a:\n    run += x\n    cnt += seen.get(run - k, 0)\n    seen[run] = seen.get(run, 0) + 1",
        "dry_run": "a = [1, 1, 1], k = 2.\nPrefix sums: 0 -> 1 -> 2 -> 3.\nWhen run=2, run-k=0 was seen once (+1).\nWhen run=3, run-k=1 was seen once (+1). Total = 2.",
        "time_complexity": "O(n) build / O(1) query",
        "space_complexity": "O(n)",
        "problems": [
            {
                "id": "lc_303", "lc_number": 303, "title": "Range Sum Query - Immutable", "difficulty": "Easy",
                "statement": "Design a class NumArray initialized with an integer list nums that supports sumRange(left, right), returning the inclusive sum from index left to right.",
                "examples": [
                    {"input": "NumArray([-2, 0, 3, -5, 2, -1]), sumRange(0, 2)", "output": "1", "explanation": "-2 + 0 + 3 = 1."},
                    {"input": "sumRange(2, 5)", "output": "-1", "explanation": "3 - 5 + 2 - 1 = -1."}
                ],
                "constraints": ["1 <= len(nums) <= 10,000", "Up to 10,000 sumRange calls."],
                "hints": ["Store a prefix array with leading 0: prefix[i + 1] = prefix[i] + nums[i].", "sumRange(l, r) is simply prefix[r + 1] - prefix[l].", "Leading 0 avoids special-casing l == 0."],
                "starter_code": "class NumArray:\n    def __init__(self, nums: list[int]):\n        pass\n\n    def sumRange(self, left: int, right: int) -> int:\n        pass\n",
                "expected_time": "O(n) init, O(1) query", "expected_space": "O(n)",
                "mode": "class", "entry_point": "NumArray", "compare_mode": "exact",
                "raw_class_tests": [
                    (True, ["NumArray", "sumRange", "sumRange", "sumRange"], [[[-2, 0, 3, -5, 2, -1]], [0, 2], [2, 5], [0, 5]]),
                    (True, ["NumArray", "sumRange"], [[[5]], [0, 0]]),
                    (False, ["NumArray", "sumRange", "sumRange"], [[[1, 2, 3, 4]], [0, 3], [1, 2]]),
                    (False, ["NumArray", "sumRange", "sumRange"], [[[-1, -2, -3]], [0, 2], [1, 1]]),
                    (False, ["NumArray", "sumRange", "sumRange"], [[[0, 0, 0, 0]], [0, 3], [2, 2]]),
                    (False, ["NumArray", "sumRange", "sumRange"], [[[10, -10, 10, -10]], [0, 1], [0, 3]]),
                    (False, ["NumArray", "sumRange"], [[[4, 7, 2, 9]], [2, 3]]),
                    (False, ["NumArray", "sumRange"], [[[100, 200, 300]], [1, 2]]),
                    (False, ["NumArray", "sumRange", "sumRange"], [[[-5, 5, -5, 5, 1]], [0, 4], [4, 4]]),
                    (False, ["NumArray", "sumRange"], [[[3, 1, 4, 1, 5, 9]], [2, 4]]),
                ],
            },
            {
                "id": "lc_724", "lc_number": 724, "title": "Find Pivot Index", "difficulty": "Easy",
                "statement": "Find the leftmost index i where the sum of elements strictly to its left equals the sum of elements strictly to its right. Return -1 if no such index exists.",
                "examples": [
                    {"input": "nums = [1, 7, 3, 6, 5, 6]", "output": "3", "explanation": "Left sum 1+7+3 = 11 equals right sum 5+6 = 11."},
                    {"input": "nums = [1, 2, 3]", "output": "-1", "explanation": "No index balances both sides."}
                ],
                "constraints": ["1 <= len(nums) <= 10,000", "-1,000 <= nums[i] <= 1,000"],
                "hints": ["Compute total = sum(nums) once.", "As you walk with left_sum, the right sum is total - left_sum - nums[i].", "Check index 0 and index n-1 naturally (empty side sums to 0)."],
                "starter_code": "def pivot_index(nums: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "pivot_index", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1, 7, 3, 6, 5, 6]]), (True, [[1, 2, 3]]),
                    (False, [[2, 1, -1]]), (False, [[0]]), (False, [[5]]),
                    (False, [[-1, -1, -1, -1, -1, 0]]), (False, [[-1, -1, 0, 1, 1, 0]]),
                    (False, [[1, 0]]), (False, [[0, 1]]), (False, [[0, 0, 0]]),
                ],
            },
            {
                "id": "lc_560", "lc_number": 560, "title": "Subarray Sum Equals K", "difficulty": "Medium",
                "statement": "Given an integer list nums (which may include negatives and zeros) and an integer k, return the total count of contiguous subarrays whose elements sum to k.",
                "examples": [
                    {"input": "nums = [1, 1, 1], k = 2", "output": "2", "explanation": "Subarrays [1,1] at (0..1) and (1..2)."},
                    {"input": "nums = [1, 2, 3], k = 3", "output": "2", "explanation": "[1,2] and [3]."}
                ],
                "constraints": ["1 <= len(nums) <= 20,000", "-1,000 <= nums[i] <= 1,000"],
                "hints": ["Sliding window fails because negative numbers are allowed.", "Track running sum `run` and a hashmap `seen = {0: 1}` of earlier prefix counts.", "Each step adds `seen.get(run - k, 0)` to the answer."],
                "starter_code": "def subarray_sum(nums: list[int], k: int) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(n)",
                "entry_point": "subarray_sum", "arg_types": ["list", "int"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1, 1, 1], 2]), (True, [[1, 2, 3], 3]),
                    (False, [[1], 0]), (False, [[1], 1]), (False, [[0, 0, 0], 0]),
                    (False, [[-1, -1, 1], 0]), (False, [[1, -1, 0], 0]),
                    (False, [[3, 4, 7, 2, -3, 1, 4, 2], 7]),
                    (False, [[2, 2, 2], 4]), (False, [[-2, 2, -2, 2], 0]),
                ],
            },
            {
                "id": "lc_238", "lc_number": 238, "title": "Product of Array Except Self", "difficulty": "Medium",
                "statement": "Given an integer list nums, return an array answer where answer[i] is the product of every element of nums except nums[i], without using division.",
                "examples": [
                    {"input": "nums = [1, 2, 3, 4]", "output": "[24, 12, 8, 6]", "explanation": "Prefix products times suffix products."},
                    {"input": "nums = [-1, 1, 0, -3, 3]", "output": "[0, 0, 9, 0, 0]", "explanation": "Only the index holding 0 gets a nonzero product."}
                ],
                "constraints": ["2 <= len(nums) <= 100,000", "Avoid division; aim for O(n) time."],
                "hints": ["First pass left-to-right storing the product of everything before index i.", "Second pass right-to-left multiplying by the running suffix product.", "You only need two scalar accumulators beyond the output list."],
                "starter_code": "def product_except_self(nums: list[int]) -> list[int]:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1) extra",
                "entry_point": "product_except_self", "arg_types": ["list"], "return_type": "list", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1, 2, 3, 4]]), (True, [[-1, 1, 0, -3, 3]]),
                    (False, [[2, 3]]), (False, [[0, 0]]), (False, [[0, 4, 0]]),
                    (False, [[-1, -2, -3, -4]]), (False, [[5, 1, 1, 1]]),
                    (False, [[1, 0, 2, 3]]), (False, [[2, 2, 2, 2]]), (False, [[-1, 2, -3, 4]]),
                ],
            },
            {
                "id": "lc_525", "lc_number": 525, "title": "Contiguous Array", "difficulty": "Medium",
                "statement": "Given a binary array containing only 0s and 1s, return the length of the longest contiguous subarray that has an equal number of 0s and 1s.",
                "examples": [
                    {"input": "nums = [0, 1]", "output": "2", "explanation": "The whole array has one 0 and one 1."},
                    {"input": "nums = [0, 1, 0]", "output": "2", "explanation": "Either [0, 1] or [1, 0]."}
                ],
                "constraints": ["1 <= len(nums) <= 100,000", "nums[i] is 0 or 1."],
                "hints": ["Treat 0 as -1 and 1 as +1; equal counts means subarray sum 0.", "Record only the FIRST index where each running balance appears.", "Seed the map with {0: -1} to handle balanced prefixes starting at index 0."],
                "starter_code": "def find_max_length(nums: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(n)",
                "entry_point": "find_max_length", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[0, 1]]), (True, [[0, 1, 0]]),
                    (False, [[0]]), (False, [[1, 1, 1]]), (False, [[0, 0, 0]]),
                    (False, [[0, 0, 1, 0, 0, 0, 1, 1]]),
                    (False, [[0, 1, 1, 0, 1, 1, 1, 0]]),
                    (False, [[1, 0, 1, 0, 1, 0]]),
                    (False, [[0, 0, 0, 1, 1, 1]]),
                    (False, [[1, 1, 0, 0, 1, 0]]),
                ],
            },
        ],
    },
    {
        "id": "kadanes_algorithm",
        "number": 4,
        "name": "Kadane's Algorithm",
        "category": "Array",
        "file": "04_kadanes_algorithm.json",
        "idea": "Scan left-to-right maintaining the best subarray ending at the current element: either extend the previous run (cur + x) or restart fresh at x. Track the best value seen across all positions.",
        "when_to_use": [
            "Maximum subarray sum or product.",
            "Single buy/sell stock profit.",
            "Circular max subarray (max of normal vs total - min subarray)."
        ],
        "template": "cur = best = a[0]\nfor x in a[1:]:\n    cur = max(x, cur + x)  # extend or restart\n    best = max(best, cur)",
        "dry_run": "a = [-2, 1, -3, 4, -1, 2, 1, -5, 4].\nRestart at 4 -> run becomes 4, 3, 5, 6 -> best = 6.",
        "time_complexity": "O(n)",
        "space_complexity": "O(1)",
        "problems": [
            {
                "id": "lc_121", "lc_number": 121, "title": "Best Time to Buy and Sell Stock", "difficulty": "Easy",
                "statement": "Given daily stock prices, choose one day to buy and a later day to sell to maximize profit. Return the maximum achievable profit, or 0 if no profit is possible.",
                "examples": [
                    {"input": "prices = [7, 1, 5, 3, 6, 4]", "output": "5", "explanation": "Buy at 1, sell at 6 -> profit 5."},
                    {"input": "prices = [7, 6, 4, 3, 1]", "output": "0", "explanation": "Prices only drop."}
                ],
                "constraints": ["1 <= len(prices) <= 100,000", "0 <= prices[i] <= 10,000"],
                "hints": ["Track the lowest price seen so far.", "At each day, compute price - min_price.", "Keep the maximum profit."],
                "starter_code": "def max_profit(prices: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "max_profit", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[7, 1, 5, 3, 6, 4]]), (True, [[7, 6, 4, 3, 1]]),
                    (False, [[1]]), (False, [[1, 2]]), (False, [[2, 1]]),
                    (False, [[2, 4, 1]]), (False, [[3, 3, 3]]),
                    (False, [[1, 2, 3, 4, 5]]), (False, [[2, 1, 2, 1, 0, 1, 2]]),
                    (False, [[9, 2, 8, 1, 5]]),
                ],
            },
            {
                "id": "lc_53", "lc_number": 53, "title": "Maximum Subarray", "difficulty": "Medium",
                "statement": "Given an integer list nums, find the contiguous non-empty subarray with the largest possible sum and return that sum.",
                "examples": [
                    {"input": "nums = [-2, 1, -3, 4, -1, 2, 1, -5, 4]", "output": "6", "explanation": "[4, -1, 2, 1] sums to 6."},
                    {"input": "nums = [1]", "output": "1", "explanation": "Single element subarray."}
                ],
                "constraints": ["1 <= len(nums) <= 100,000", "-10^4 <= nums[i] <= 10^4"],
                "hints": ["At each element, decide: start a new subarray here or extend the previous one.", "Initialize both cur and best to nums[0] so all-negative inputs work.", "Update best = max(best, cur) each iteration."],
                "starter_code": "def max_subarray(nums: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "max_subarray", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[-2, 1, -3, 4, -1, 2, 1, -5, 4]]), (True, [[1]]),
                    (False, [[5, 4, -1, 7, 8]]), (False, [[-1]]),
                    (False, [[-2, -1]]), (False, [[-5, -2, -8, -1, -3]]),
                    (False, [[0, 0, 0]]), (False, [[1, -1, 1, -1, 2]]),
                    (False, [[8, -19, 5, -4, 20]]), (False, [[-2, 3, -1, 2]]),
                ],
            },
            {
                "id": "lc_152", "lc_number": 152, "title": "Maximum Product Subarray", "difficulty": "Medium",
                "statement": "Given an integer list nums, find a non-empty contiguous subarray whose product is largest, and return that product.",
                "examples": [
                    {"input": "nums = [2, 3, -2, 4]", "output": "6", "explanation": "[2, 3] gives product 6."},
                    {"input": "nums = [-2, 0, -1]", "output": "0", "explanation": "Single 0 beats any negative product."}
                ],
                "constraints": ["1 <= len(nums) <= 20,000", "-10 <= nums[i] <= 10"],
                "hints": ["A negative number flips the smallest product into the largest!", "Track both cur_max and cur_min at every step.", "Swap cur_max and cur_min whenever x < 0."],
                "starter_code": "def max_product(nums: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "max_product", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[2, 3, -2, 4]]), (True, [[-2, 0, -1]]),
                    (False, [[-2]]), (False, [[0]]), (False, [[-2, 3, -4]]),
                    (False, [[2, -5, -2, -4, 3]]), (False, [[0, 2]]),
                    (False, [[-1, -2, -9, -6]]), (False, [[1, 2, 3, 4]]),
                    (False, [[-3, 0, 1, -2]]),
                ],
            },
            {
                "id": "lc_918", "lc_number": 918, "title": "Maximum Sum Circular Subarray", "difficulty": "Medium",
                "statement": "Given a circular integer array nums (the end connects back to the start), return the maximum sum of any non-empty contiguous subarray, visiting each index at most once.",
                "examples": [
                    {"input": "nums = [5, -3, 5]", "output": "10", "explanation": "Wrap around using the last 5 and first 5."},
                    {"input": "nums = [-3, -2, -3]", "output": "-2", "explanation": "All negative: return the single largest element."}
                ],
                "constraints": ["1 <= len(nums) <= 30,000", "-30,000 <= nums[i] <= 30,000"],
                "hints": ["Either the best subarray does not wrap (normal Kadane max) or it wraps (total - Kadane min).", "Handle the all-negative case where max_sum < 0.", "Return max(max_sum, total - min_sum)."],
                "starter_code": "def max_subarray_sum_circular(nums: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "max_subarray_sum_circular", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[5, -3, 5]]), (True, [[-3, -2, -3]]),
                    (False, [[1, -2, 3, -2]]), (False, [[3, -1, 2, -1]]),
                    (False, [[3, -2, 2, -3]]), (False, [[1]]), (False, [[-1]]),
                    (False, [[2, -2, 2, 7, 8, 0]]), (False, [[-5, 3, 5]]),
                    (False, [[4, -1, -2, 4]]),
                ],
            },
            {
                "id": "lc_1749", "lc_number": 1749, "title": "Maximum Absolute Sum of Any Subarray", "difficulty": "Medium",
                "statement": "Given an integer array nums, return the maximum possible value of |sum(subarray)| across all contiguous subarrays (including empty = 0).",
                "examples": [
                    {"input": "nums = [1, -3, 2, 3, -4]", "output": "5", "explanation": "[2, 3] has sum 5."},
                    {"input": "nums = [2, -5, 1, -4, 3, -2]", "output": "8", "explanation": "[-5, 1, -4] has sum -8, abs 8."}
                ],
                "constraints": ["1 <= len(nums) <= 100,000", "-10^4 <= nums[i] <= 10^4"],
                "hints": ["Track both max prefix sum and min prefix sum (starting at 0).", "Any subarray sum is prefix[j] - prefix[i].", "The largest absolute difference is simply max_prefix - min_prefix."],
                "starter_code": "def max_absolute_sum(nums: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "max_absolute_sum", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1, -3, 2, 3, -4]]), (True, [[2, -5, 1, -4, 3, -2]]),
                    (False, [[0]]), (False, [[-5]]), (False, [[5]]),
                    (False, [[-1, -2, -3]]), (False, [[1, 2, 3]]),
                    (False, [[1, -1, 1, -1]]), (False, [[-7, -1, 0, -2, 1, 3, 8, -2, -6, -1]]),
                    (False, [[10, -20, 15]]),
                ],
            },
        ],
    },
    {
        "id": "binary_search_answer",
        "number": 5,
        "name": "Binary Search on Answer",
        "category": "Array",
        "file": "05_binary_search_answer.json",
        "idea": "When the answer is a numeric value inside a range [lo, hi] and 'can we achieve X?' is monotonic (false, false, ..., true, true), binary search directly on X using a greedy feasibility check.",
        "when_to_use": [
            "'Minimum speed / capacity / days' or 'minimize the maximum'.",
            "Checking whether one candidate guess works is easy (O(n) greedy).",
            "The answer search space is large (e.g. 1 to 10^9)."
        ],
        "template": "lo, hi = 1, max(piles)\nwhile lo < hi:\n    mid = (lo + hi) // 2\n    if can(mid):\n        hi = mid       # works, try smaller\n    else:\n        lo = mid + 1\nreturn lo",
        "dry_run": "piles=[3,6,7,11], h=8.\nTry mid=6: ceil(3/6)+1+2+2 = 6 <= 8 (ok).\nTry smaller until mid=4: 1+2+2+3 = 8 <= 8 (ok), mid=3 fails -> answer 4.",
        "time_complexity": "O(n log M)",
        "space_complexity": "O(1)",
        "problems": [
            {
                "id": "lc_875", "lc_number": 875, "title": "Koko Eating Bananas", "difficulty": "Medium",
                "statement": "Given piles of bananas and h total hours, pick the smallest integer eating speed k (bananas per hour) so all piles can be finished within h hours. Each hour you eat from one pile only.",
                "examples": [
                    {"input": "piles = [3, 6, 7, 11], h = 8", "output": "4", "explanation": "Speed 4 takes 1+2+2+3 = 8 hours."},
                    {"input": "piles = [30, 11, 23, 4, 20], h = 5", "output": "30", "explanation": "One pile per hour requires speed 30."}
                ],
                "constraints": ["1 <= len(piles) <= 10,000", "len(piles) <= h <= 10^9"],
                "hints": ["Search speed k in [1, max(piles)].", "Hours needed for pile p at speed k is (p + k - 1) // k.", "If hours <= h, keep mid as a candidate (hi = mid)."],
                "starter_code": "def min_eating_speed(piles: list[int], h: int) -> int:\n    pass\n",
                "expected_time": "O(n log max(piles))", "expected_space": "O(1)",
                "entry_point": "min_eating_speed", "arg_types": ["list", "int"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[3, 6, 7, 11], 8]), (True, [[30, 11, 23, 4, 20], 5]),
                    (False, [[30, 11, 23, 4, 20], 6]), (False, [[1], 1]),
                    (False, [[10], 5]), (False, [[10], 10]), (False, [[10], 100]),
                    (False, [[1, 1, 1, 1], 4]), (False, [[100, 100, 100], 6]),
                    (False, [[2, 2], 2]),
                ],
            },
            {
                "id": "lc_1283", "lc_number": 1283, "title": "Find the Smallest Divisor Given a Threshold", "difficulty": "Medium",
                "statement": "Given positive integers nums and a threshold, find the smallest positive integer divisor d such that the sum of ceil(num / d) over all elements is at most threshold.",
                "examples": [
                    {"input": "nums = [1, 2, 5, 9], threshold = 6", "output": "5", "explanation": "Divisor 5 gives 1+1+1+2 = 5 <= 6."},
                    {"input": "nums = [44, 22, 33, 11, 1], threshold = 5", "output": "44", "explanation": "Need each term <= 1."}
                ],
                "constraints": ["1 <= len(nums) <= 50,000", "len(nums) <= threshold <= 10^6"],
                "hints": ["Search divisor in [1, max(nums)].", "Use integer ceiling: (x + d - 1) // d.", "Larger divisors never increase the sum, so binary search works."],
                "starter_code": "def smallest_divisor(nums: list[int], threshold: int) -> int:\n    pass\n",
                "expected_time": "O(n log max(nums))", "expected_space": "O(1)",
                "entry_point": "smallest_divisor", "arg_types": ["list", "int"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1, 2, 5, 9], 6]), (True, [[44, 22, 33, 11, 1], 5]),
                    (False, [[2, 3, 5, 7, 11], 11]), (False, [[19], 5]),
                    (False, [[1], 1]), (False, [[100], 10]), (False, [[100], 1]),
                    (False, [[5, 5, 5], 3]), (False, [[10, 20, 30], 6]),
                    (False, [[1, 2, 3, 4, 5], 15]),
                ],
            },
            {
                "id": "lc_1011", "lc_number": 1011, "title": "Capacity To Ship Packages Within D Days", "difficulty": "Medium",
                "statement": "Packages with given weights must be shipped in order within `days` days. Return the minimum ship weight capacity needed to deliver all packages on time.",
                "examples": [
                    {"input": "weights = [1,2,3,4,5,6,7,8,9,10], days = 5", "output": "15", "explanation": "5 groups each <= 15."},
                    {"input": "weights = [3,2,2,4,1,4], days = 3", "output": "6", "explanation": "[3,2], [2,4], [1,4]."}
                ],
                "constraints": ["1 <= days <= len(weights) <= 50,000", "1 <= weights[i] <= 500"],
                "hints": ["Minimum possible capacity is max(weights); maximum is sum(weights).", "Greedily pack packages until the next would exceed mid, then start a new day.", "Binary search for the smallest capacity needing <= days."],
                "starter_code": "def ship_within_days(weights: list[int], days: int) -> int:\n    pass\n",
                "expected_time": "O(n log sum(weights))", "expected_space": "O(1)",
                "entry_point": "ship_within_days", "arg_types": ["list", "int"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1,2,3,4,5,6,7,8,9,10], 5]), (True, [[3,2,2,4,1,4], 3]),
                    (False, [[1,2,3,1,1], 4]), (False, [[10], 1]),
                    (False, [[5, 5, 5, 5], 2]), (False, [[5, 5, 5, 5], 4]),
                    (False, [[1, 2, 3, 4], 1]), (False, [[10, 2, 2, 2], 2]),
                    (False, [[1, 1, 1, 1, 1], 3]), (False, [[7, 2, 5, 10, 8], 2]),
                ],
            },
            {
                "id": "lc_1482", "lc_number": 1482, "title": "Minimum Number of Days to Make m Bouquets", "difficulty": "Medium",
                "statement": "Each flower i blooms on day bloom_day[i]. To make a bouquet you need k adjacent bloomed flowers. Return the earliest day you can make m bouquets, or -1 if impossible.",
                "examples": [
                    {"input": "bloom_day = [1,10,3,10,2], m = 3, k = 1", "output": "3", "explanation": "Days 1, 2, 3 give 3 single-flower bouquets."},
                    {"input": "bloom_day = [1,10,3,10,2], m = 3, k = 2", "output": "-1", "explanation": "Only 5 flowers exist but 6 are needed."}
                ],
                "constraints": ["1 <= len(bloom_day) <= 100,000", "1 <= bloom_day[i] <= 10^9"],
                "hints": ["If m * k > len(bloom_day), return -1 immediately.", "Search day d in [min(bloom_day), max(bloom_day)].", "Count consecutive flowers with bloom_day[i] <= d."],
                "starter_code": "def min_days(bloom_day: list[int], m: int, k: int) -> int:\n    pass\n",
                "expected_time": "O(n log max(day))", "expected_space": "O(1)",
                "entry_point": "min_days", "arg_types": ["list", "int", "int"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1,10,3,10,2], 3, 1]), (True, [[1,10,3,10,2], 3, 2]),
                    (False, [[7,7,7,7,12,7,7], 2, 3]), (False, [[100], 1, 1]),
                    (False, [[1, 2, 3], 1, 3]), (False, [[1, 2, 3], 2, 2]),
                    (False, [[5, 5, 5, 5], 2, 2]), (False, [[10, 1, 10, 1, 10], 2, 1]),
                    (False, [[1, 10, 2, 9, 3, 8, 4, 7, 5, 6], 4, 2]),
                    (False, [[2, 2, 10, 2, 2], 2, 2]),
                ],
            },
            {
                "id": "lc_410", "lc_number": 410, "title": "Split Array Largest Sum", "difficulty": "Hard",
                "statement": "Split a non-negative integer array nums into k non-empty contiguous subarrays so that the largest subarray sum is minimized. Return that minimized largest sum.",
                "examples": [
                    {"input": "nums = [7, 2, 5, 10, 8], k = 2", "output": "18", "explanation": "[7,2,5] and [10,8] give max sum 18."},
                    {"input": "nums = [1, 2, 3, 4, 5], k = 2", "output": "9", "explanation": "[1,2,3] and [4,5]."}
                ],
                "constraints": ["1 <= k <= min(50, len(nums))", "0 <= nums[i] <= 10^6"],
                "hints": ["This is identical to shipping capacity! Search cap in [max(nums), sum(nums)].", "Count how many contiguous pieces are needed if no piece exceeds mid.", "Shrink hi when pieces <= k."],
                "starter_code": "def split_array(nums: list[int], k: int) -> int:\n    pass\n",
                "expected_time": "O(n log sum(nums))", "expected_space": "O(1)",
                "entry_point": "split_array", "arg_types": ["list", "int"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[7, 2, 5, 10, 8], 2]), (True, [[1, 2, 3, 4, 5], 2]),
                    (False, [[1, 4, 4], 3]), (False, [[10], 1]), (False, [[0, 0, 0], 2]),
                    (False, [[1, 2, 3, 4, 5], 1]), (False, [[1, 2, 3, 4, 5], 5]),
                    (False, [[5, 2, 4, 1, 3, 6, 0], 4]), (False, [[10, 10, 10], 2]),
                    (False, [[2, 3, 1, 1, 1, 1, 1], 5]),
                ],
            },
        ],
    },
    {
        "id": "fast_slow_pointers",
        "number": 6,
        "name": "Fast & Slow Pointers",
        "category": "Pointers & Stack",
        "file": "06_fast_slow_pointers.json",
        "idea": "Advance one pointer by 1 step and another by 2 steps. If a cycle exists, fast laps slow inside the loop. If there is no cycle, when fast reaches the end, slow sits at the middle.",
        "when_to_use": [
            "Detecting a cycle in a linked list or number sequence.",
            "Finding the middle node of a linked list in one pass.",
            "Finding a duplicate number in O(1) extra space."
        ],
        "template": "slow = fast = head\nwhile fast and fast.next:\n    slow = slow.next\n    fast = fast.next.next\n    if slow is fast:\n        return True  # cycle\nreturn False  # slow is at the middle",
        "dry_run": "List 1->2->3->4->5:\nStart: s=1, f=1.\nStep 1: s=2, f=3.\nStep 2: s=3, f=5. Stop -> slow is 3 (middle).",
        "time_complexity": "O(n)",
        "space_complexity": "O(1)",
        "problems": [
            {
                "id": "lc_876", "lc_number": 876, "title": "Middle of the Linked List", "difficulty": "Easy",
                "statement": "Given the head of a singly linked list, return the middle node. If the list has an even number of nodes, return the second of the two middle nodes.",
                "examples": [
                    {"input": "head = [1, 2, 3, 4, 5]", "output": "[3, 4, 5]", "explanation": "Middle node is 3."},
                    {"input": "head = [1, 2, 3, 4, 5, 6]", "output": "[4, 5, 6]", "explanation": "Second middle node is 4."}
                ],
                "constraints": ["1 <= number of nodes <= 100"],
                "hints": ["Initialize both slow and fast to head.", "Loop while fast and fast.next exist, moving slow by 1 and fast by 2.", "Return slow when the loop finishes."],
                "starter_code": "# class ListNode:\n#     def __init__(self, val=0, next=None):\n#         self.val = val\n#         self.next = next\n\ndef middle_node(head):\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "middle_node", "arg_types": ["list_node"], "return_type": "list_node", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1, 2, 3, 4, 5]]), (True, [[1, 2, 3, 4, 5, 6]]),
                    (False, [[1]]), (False, [[1, 2]]), (False, [[1, 2, 3]]),
                    (False, [[1, 2, 3, 4]]), (False, [[10, 20, 30, 40, 50, 60, 70]]),
                    (False, [[9, 8, 7, 6, 5, 4, 3, 2]]), (False, [[0, 0, 0]]),
                    (False, [[5, 4, 3, 2, 1, 0, -1, -2, -3]]),
                ],
            },
            {
                "id": "lc_141", "lc_number": 141, "title": "Linked List Cycle", "difficulty": "Easy",
                "statement": "Given the head of a linked list, return True if following next pointers eventually enters a cycle, or False if it terminates at None.",
                "examples": [
                    {"input": "head = [3, 2, 0, -4], pos = 1", "output": "true", "explanation": "Tail links back to index 1 (value 2)."},
                    {"input": "head = [1], pos = -1", "output": "false", "explanation": "No cycle."}
                ],
                "constraints": ["0 <= number of nodes <= 10,000"],
                "hints": ["Use slow (1 step) and fast (2 steps).", "Check identity using `slow is fast`.", "If fast reaches None, there is no cycle."],
                "starter_code": "def has_cycle(head) -> bool:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "has_cycle", "arg_types": ["list_node_cycle"], "return_type": "bool", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[3, 2, 0, -4], 1]), (True, [[1], -1]),
                    (False, [[1, 2], 0]), (False, [[1, 2], -1]), (False, [[], -1]),
                    (False, [[1], 0]), (False, [[1, 2, 3, 4, 5], 2]),
                    (False, [[1, 2, 3, 4, 5], 4]), (False, [[1, 2, 3, 4, 5], -1]),
                    (False, [[10, 20, 30], 0]),
                ],
            },
            {
                "id": "lc_202", "lc_number": 202, "title": "Happy Number", "difficulty": "Easy",
                "statement": "Starting with positive integer n, repeatedly replace it with the sum of squares of its digits. Return True if this process reaches 1, or False if it loops forever without reaching 1.",
                "examples": [
                    {"input": "n = 19", "output": "true", "explanation": "19 -> 82 -> 68 -> 100 -> 1."},
                    {"input": "n = 2", "output": "false", "explanation": "Enters a cycle without hitting 1."}
                ],
                "constraints": ["1 <= n <= 2^31 - 1"],
                "hints": ["Treat each number as a node with next pointer = sum_of_squared_digits(n).", "Run Floyd's slow/fast cycle detection.", "If fast reaches 1, it is happy; if slow == fast, it looped."],
                "starter_code": "def is_happy(n: int) -> bool:\n    pass\n",
                "expected_time": "O(log n)", "expected_space": "O(1)",
                "entry_point": "is_happy", "arg_types": ["int"], "return_type": "bool", "compare_mode": "exact",
                "raw_tests": [
                    (True, [19]), (True, [2]),
                    (False, [1]), (False, [7]), (False, [4]), (False, [10]),
                    (False, [23]), (False, [111]), (False, [100]), (False, [3]),
                ],
            },
            {
                "id": "lc_142", "lc_number": 142, "title": "Linked List Cycle II", "difficulty": "Medium",
                "statement": "Given the head of a linked list, return the node where the cycle begins, or None if there is no cycle. (The judge checks node identity by its 0-based index, or -1 for None.)",
                "examples": [
                    {"input": "head = [3, 2, 0, -4], pos = 1", "output": "1", "explanation": "Cycle starts at node index 1."},
                    {"input": "head = [1], pos = -1", "output": "-1", "explanation": "No cycle exists."}
                ],
                "constraints": ["0 <= number of nodes <= 10,000"],
                "hints": ["First detect the meeting point using slow and fast.", "Once they meet, put a pointer p at head and advance both p and slow by 1 step.", "Where p meets slow is guaranteed to be the cycle entrance."],
                "starter_code": "def detect_cycle(head):\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "detect_cycle", "arg_types": ["list_node_cycle"], "return_type": "list_node_index", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[3, 2, 0, -4], 1]), (True, [[1], -1]),
                    (False, [[1, 2], 0]), (False, [[1, 2], -1]), (False, [[], -1]),
                    (False, [[1], 0]), (False, [[1, 2, 3, 4, 5], 2]),
                    (False, [[1, 2, 3, 4, 5], 4]), (False, [[1, 2, 3, 4, 5], 0]),
                    (False, [[10, 20, 30, 40], -1]),
                ],
            },
            {
                "id": "lc_287", "lc_number": 287, "title": "Find the Duplicate Number", "difficulty": "Medium",
                "statement": "Given an array of n + 1 integers where every value is between 1 and n inclusive, exactly one value repeats (possibly multiple times). Find that duplicate without modifying the array and using O(1) extra space.",
                "examples": [
                    {"input": "nums = [1, 3, 4, 2, 2]", "output": "2", "explanation": "2 appears twice."},
                    {"input": "nums = [3, 1, 3, 4, 2]", "output": "3", "explanation": "3 appears twice."}
                ],
                "constraints": ["1 <= n <= 100,000", "O(1) extra space, do not sort or mutate."],
                "hints": ["Think of i -> nums[i] as a linked list where a duplicate creates a cycle.", "Run Floyd's slow/fast pointers to find the meeting point.", "Reset slow to nums[0] and move both 1 step at a time to locate the duplicate."],
                "starter_code": "def find_duplicate(nums: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(1)",
                "entry_point": "find_duplicate", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1, 3, 4, 2, 2]]), (True, [[3, 1, 3, 4, 2]]),
                    (False, [[1, 1]]), (False, [[2, 2, 2, 2, 2]]),
                    (False, [[1, 4, 4, 2, 4]]), (False, [[2, 5, 9, 6, 9, 3, 8, 9, 7, 1]]),
                    (False, [[1, 2, 3, 4, 1]]), (False, [[4, 3, 1, 4, 2]]),
                    (False, [[1, 3, 2, 2]]), (False, [[5, 4, 3, 2, 1, 5]]),
                ],
            },
        ],
    },
    {
        "id": "monotonic_stack",
        "number": 7,
        "name": "Monotonic Stack",
        "category": "Pointers & Stack",
        "file": "07_monotonic_stack.json",
        "idea": "Keep a stack of indices whose values stay strictly increasing or decreasing. When a new element breaks that order, pop elements from the stack — the new element is their next greater (or smaller) neighbor. Each index is pushed and popped once.",
        "when_to_use": [
            "Next greater / next smaller element queries.",
            "Days until warmer temperature or stock price span.",
            "Largest rectangle in a histogram."
        ],
        "template": "res, st = [-1] * len(a), []  # stack of indices\nfor i, x in enumerate(a):\n    while st and a[st[-1]] < x:\n        res[st.pop()] = x  # x is next greater\n    st.append(i)",
        "dry_run": "[73, 74, 75, 71, 69, 72, 76].\n71 and 69 wait on the stack until 72 arrives and pops both (spans 2 and 1).",
        "time_complexity": "O(n)",
        "space_complexity": "O(n)",
        "problems": [
            {
                "id": "lc_496", "lc_number": 496, "title": "Next Greater Element I", "difficulty": "Easy",
                "statement": "Given two arrays of unique integers where nums1 is a subset of nums2, return for each value in nums1 the first greater value to its right in nums2, or -1 if none exists.",
                "examples": [
                    {"input": "nums1 = [4, 1, 2], nums2 = [1, 3, 4, 2]", "output": "[-1, 3, -1]", "explanation": "4->-1, 1->3, 2->-1."},
                    {"input": "nums1 = [2, 4], nums2 = [1, 2, 3, 4]", "output": "[3, -1]", "explanation": "2->3, 4->-1."}
                ],
                "constraints": ["1 <= len(nums1) <= len(nums2) <= 1,000", "All values in each array are unique."],
                "hints": ["Run a decreasing monotonic stack over nums2.", "Store popped -> current value in a dictionary.", "Map each element of nums1 through that dictionary (default -1)."],
                "starter_code": "def next_greater_element(nums1: list[int], nums2: list[int]) -> list[int]:\n    pass\n",
                "expected_time": "O(n + m)", "expected_space": "O(m)",
                "entry_point": "next_greater_element", "arg_types": ["list", "list"], "return_type": "list", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[4, 1, 2], [1, 3, 4, 2]]), (True, [[2, 4], [1, 2, 3, 4]]),
                    (False, [[1], [1]]), (False, [[3, 2, 1], [3, 2, 1]]),
                    (False, [[1, 2, 3], [1, 2, 3]]), (False, [[5, 1], [5, 4, 3, 2, 1, 6]]),
                    (False, [[1, 3, 5, 2, 4], [6, 5, 4, 3, 2, 1, 7]]),
                    (False, [[2, 1], [2, 1, 3]]), (False, [[4], [4, 1, 2, 5]]),
                    (False, [[10, 20], [20, 10, 30]]),
                ],
            },
            {
                "id": "lc_739", "lc_number": 739, "title": "Daily Temperatures", "difficulty": "Medium",
                "statement": "Given daily temperatures, return a list where answer[i] is how many days after day i you must wait for a warmer temperature (or 0 if no warmer day comes).",
                "examples": [
                    {"input": "temperatures = [73,74,75,71,69,72,76,73]", "output": "[1,1,4,2,1,1,0,0]", "explanation": "Day 2 (75) waits 4 days until day 6 (76)."},
                    {"input": "temperatures = [30,40,50,60]", "output": "[1,1,1,0]", "explanation": "Next day is always warmer."}
                ],
                "constraints": ["1 <= len(temperatures) <= 100,000"],
                "hints": ["Store indices in a stack ordered by non-increasing temperature.", "When a warmer day i arrives, pop index j and set res[j] = i - j.", "Indices left in the stack keep default 0."],
                "starter_code": "def daily_temperatures(temperatures: list[int]) -> list[int]:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(n)",
                "entry_point": "daily_temperatures", "arg_types": ["list"], "return_type": "list", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[73,74,75,71,69,72,76,73]]), (True, [[30,40,50,60]]),
                    (False, [[30, 60, 90]]), (False, [[90, 60, 30]]),
                    (False, [[50]]), (False, [[50, 50, 50]]),
                    (False, [[70, 69, 68, 71]]), (False, [[89, 62, 70, 58, 47, 47, 46, 76, 100, 70]]),
                    (False, [[30, 31]]), (False, [[31, 30]]),
                ],
            },
            {
                "id": "lc_503", "lc_number": 503, "title": "Next Greater Element II", "difficulty": "Medium",
                "statement": "Given a circular integer array nums, return the next greater number for every position (wrapping around from the end to the start). Use -1 if no greater number exists.",
                "examples": [
                    {"input": "nums = [1, 2, 1]", "output": "[2, -1, 2]", "explanation": "Last 1 wraps around to find 2."},
                    {"input": "nums = [1, 2, 3, 4, 3]", "output": "[2, 3, 4, -1, 4]", "explanation": "Last 3 wraps to 4."}
                ],
                "constraints": ["1 <= len(nums) <= 10,000"],
                "hints": ["Loop i from 0 to 2*n - 1 using index i % n.", "Only push indices onto the stack during the first pass (i < n).", "Pop whenever nums[st[-1]] < nums[i % n]."],
                "starter_code": "def next_greater_elements(nums: list[int]) -> list[int]:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(n)",
                "entry_point": "next_greater_elements", "arg_types": ["list"], "return_type": "list", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[1, 2, 1]]), (True, [[1, 2, 3, 4, 3]]),
                    (False, [[5]]), (False, [[5, 5, 5]]), (False, [[3, 2, 1]]),
                    (False, [[1, 2, 3]]), (False, [[-1, -2, -3]]), (False, [[5, 4, 3, 2, 1, 5]]),
                    (False, [[10, 1, 10, 2]]), (False, [[0, 1]]),
                ],
            },
            {
                "id": "lc_901", "lc_number": 901, "title": "Online Stock Span", "difficulty": "Medium",
                "statement": "Design a StockSpanner class whose next(price) method returns the number of consecutive days (including today) going backwards whose stock price was less than or equal to today's price.",
                "examples": [
                    {"input": "prices: 100, 80, 60, 70, 60, 75, 85", "output": "[1, 1, 1, 2, 1, 4, 6]", "explanation": "85 absorbs 75(4), 80(1), and itself(1)."}
                ],
                "constraints": ["1 <= price <= 10^5", "At most 10,000 calls to next()."],
                "hints": ["Keep a stack of (price, span) pairs.", "Pop while stack top price <= today's price and add its span to yours.", "Push (price, span) and return span."],
                "starter_code": "class StockSpanner:\n    def __init__(self):\n        pass\n\n    def next(self, price: int) -> int:\n        pass\n",
                "expected_time": "O(1) amortized", "expected_space": "O(n)",
                "mode": "class", "entry_point": "StockSpanner", "compare_mode": "exact",
                "raw_class_tests": [
                    (True, ["StockSpanner","next","next","next","next","next","next","next"], [[],[100],[80],[60],[70],[60],[75],[85]]),
                    (True, ["StockSpanner","next","next","next"], [[],[10],[20],[30]]),
                    (False, ["StockSpanner","next","next","next"], [[],[30],[20],[10]]),
                    (False, ["StockSpanner","next","next","next"], [[],[5],[5],[5]]),
                    (False, ["StockSpanner","next"], [[],[42]]),
                    (False, ["StockSpanner","next","next","next","next"], [[],[31],[41],[48],[59]]),
                    (False, ["StockSpanner","next","next","next","next","next"], [[],[28],[14],[28],[35],[46]]),
                    (False, ["StockSpanner","next","next","next","next"], [[],[100],[10],[10],[100]]),
                    (False, ["StockSpanner","next","next","next","next"], [[],[1],[2],[1],[2]]),
                    (False, ["StockSpanner","next","next","next","next","next"], [[],[50],[40],[30],[45],[55]]),
                ],
            },
            {
                "id": "lc_84", "lc_number": 84, "title": "Largest Rectangle in Histogram", "difficulty": "Hard",
                "statement": "Given heights of adjacent histogram bars (each of width 1), return the area of the largest axis-aligned rectangle that fits inside the histogram.",
                "examples": [
                    {"input": "heights = [2, 1, 5, 6, 2, 3]", "output": "10", "explanation": "Bars 5 and 6 form a 5x2 rectangle of area 10."},
                    {"input": "heights = [2, 4]", "output": "4", "explanation": "Either height 2 width 2 or height 4 width 1."}
                ],
                "constraints": ["1 <= len(heights) <= 100,000", "0 <= heights[i] <= 10,000"],
                "hints": ["Keep an increasing stack of bar indices.", "Append a sentinel 0 at the end to flush all remaining bars.", "When popping bar height h, its width spans from stack[-1]+1 to i-1."],
                "starter_code": "def largest_rectangle_area(heights: list[int]) -> int:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(n)",
                "entry_point": "largest_rectangle_area", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[2, 1, 5, 6, 2, 3]]), (True, [[2, 4]]),
                    (False, [[0]]), (False, [[5]]), (False, [[1, 2, 3, 4, 5]]),
                    (False, [[5, 4, 3, 2, 1]]), (False, [[2, 2, 2, 2]]),
                    (False, [[2, 0, 2]]), (False, [[6, 2, 5, 4, 5, 1, 6]]),
                    (False, [[1, 1]]),
                ],
            },
        ],
    },
    {
        "id": "merge_intervals",
        "number": 8,
        "name": "Merge Intervals",
        "category": "Pointers & Stack",
        "file": "08_merge_intervals.json",
        "idea": "Sort intervals by start time (or end time when greedily picking non-overlapping intervals). Walk once: if the next interval overlaps the last merged range, extend the end; otherwise start a new range.",
        "when_to_use": [
            "Input is a list of [start, end] ranges.",
            "Overlapping events, meeting rooms, or free-time windows.",
            "Inserting, removing, or intersecting intervals."
        ],
        "template": "out = []\nfor s, e in sorted(intervals):\n    if out and s <= out[-1][1]:\n        out[-1][1] = max(out[-1][1], e)\n    else:\n        out.append([s, e])",
        "dry_run": "[[1,3],[2,6],[8,10],[9,12]] -> [1,3]+[2,6]=[1,6], [8,10]+[9,12]=[8,12].",
        "time_complexity": "O(n log n)",
        "space_complexity": "O(n)",
        "problems": [
            {
                "id": "lc_56", "lc_number": 56, "title": "Merge Intervals", "difficulty": "Medium",
                "statement": "Given a list of [start, end] intervals, combine all overlapping intervals and return the resulting non-overlapping list.",
                "examples": [
                    {"input": "intervals = [[1,3],[2,6],[8,10],[15,18]]", "output": "[[1,6],[8,10],[15,18]]", "explanation": "[1,3] and [2,6] overlap."},
                    {"input": "intervals = [[1,4],[4,5]]", "output": "[[1,5]]", "explanation": "Touching endpoints count as overlapping."}
                ],
                "constraints": ["1 <= len(intervals) <= 10,000"],
                "hints": ["Sort by start coordinate first.", "Compare s with out[-1][1].", "Update out[-1][1] = max(out[-1][1], e) on overlap."],
                "starter_code": "def merge(intervals: list[list[int]]) -> list[list[int]]:\n    pass\n",
                "expected_time": "O(n log n)", "expected_space": "O(n)",
                "entry_point": "merge", "arg_types": ["list"], "return_type": "list", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[[1,3],[2,6],[8,10],[15,18]]]), (True, [[[1,4],[4,5]]]),
                    (False, [[[1,4],[0,4]]]), (False, [[[1,4],[2,3]]]),
                    (False, [[[5,6],[1,2],[3,4]]]), (False, [[[1,10]]]),
                    (False, [[[1,1],[1,1]]]), (False, [[[2,3],[4,5],[6,7],[8,9],[1,10]]]),
                    (False, [[[1,3],[2,4],[3,5]]]), (False, [[[10,12],[1,5],[4,6]]]),
                ],
            },
            {
                "id": "lc_57", "lc_number": 57, "title": "Insert Interval", "difficulty": "Medium",
                "statement": "Given sorted non-overlapping intervals and a new_interval, insert it into the list and merge any overlaps so the result stays sorted and disjoint.",
                "examples": [
                    {"input": "intervals = [[1,3],[6,9]], new_interval = [2,5]", "output": "[[1,5],[6,9]]", "explanation": "[1,3] merges with [2,5]."}
                ],
                "constraints": ["0 <= len(intervals) <= 10,000"],
                "hints": ["Add all intervals ending before new_interval starts.", "Merge all intervals whose start <= new_interval end.", "Append the merged interval and then all remaining intervals."],
                "starter_code": "def insert(intervals: list[list[int]], new_interval: list[int]) -> list[list[int]]:\n    pass\n",
                "expected_time": "O(n)", "expected_space": "O(n)",
                "entry_point": "insert", "arg_types": ["list", "list"], "return_type": "list", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[[1,3],[6,9]], [2,5]]),
                    (True, [[[1,2],[3,5],[6,7],[8,10],[12,16]], [4,8]]),
                    (False, [[], [5,7]]), (False, [[[1,5]], [2,3]]),
                    (False, [[[1,5]], [2,7]]), (False, [[[1,5]], [6,8]]),
                    (False, [[[6,8]], [1,5]]), (False, [[[1,2],[5,6]], [3,4]]),
                    (False, [[[1,3],[6,9]], [0,10]]), (False, [[[2,4],[6,8]], [4,6]]),
                ],
            },
            {
                "id": "lc_435", "lc_number": 435, "title": "Non-overlapping Intervals", "difficulty": "Medium",
                "statement": "Return the minimum number of intervals you must remove so that the remaining intervals do not overlap (touching endpoints like [1,2] and [2,3] do NOT overlap).",
                "examples": [
                    {"input": "intervals = [[1,2],[2,3],[3,4],[1,3]]", "output": "1", "explanation": "Remove [1,3]."}
                ],
                "constraints": ["1 <= len(intervals) <= 100,000"],
                "hints": ["Sort intervals by their END coordinate.", "Greedily keep any interval whose start >= last kept end.", "Count every skipped interval as a removal."],
                "starter_code": "def erase_overlap_intervals(intervals: list[list[int]]) -> int:\n    pass\n",
                "expected_time": "O(n log n)", "expected_space": "O(1)",
                "entry_point": "erase_overlap_intervals", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[[1,2],[2,3],[3,4],[1,3]]]), (True, [[[1,2],[1,2],[1,2]]]),
                    (False, [[[1,2],[2,3]]]), (False, [[[1,100],[11,22],[1,11],[2,12]]]),
                    (False, [[[0,2],[1,3],[2,4],[3,5],[4,6]]]),
                    (False, [[[1,5]]]), (False, [[[1,4],[2,3],[3,4]]]),
                    (False, [[[-5,-1],[-3,0],[0,2]]]), (False, [[[1,3],[2,4],[5,7],[6,8]]]),
                    (False, [[[1,10],[2,3],[4,5],[6,7]]]),
                ],
            },
            {
                "id": "lc_452", "lc_number": 452, "title": "Minimum Number of Arrows to Burst Balloons", "difficulty": "Medium",
                "statement": "Each balloon covers a horizontal range [x_start, x_end]. A vertical arrow at x bursts every balloon with x_start <= x <= x_end. Return the minimum number of arrows to burst all balloons.",
                "examples": [
                    {"input": "points = [[10,16],[2,8],[1,6],[7,12]]", "output": "2", "explanation": "Arrows at x=6 and x=12 burst all four."}
                ],
                "constraints": ["1 <= len(points) <= 100,000"],
                "hints": ["Sort balloons by end coordinate.", "Shoot your first arrow at points[0][1].", "Whenever the next balloon starts strictly after the arrow position, shoot a new arrow at its end."],
                "starter_code": "def find_min_arrow_shots(points: list[list[int]]) -> int:\n    pass\n",
                "expected_time": "O(n log n)", "expected_space": "O(1)",
                "entry_point": "find_min_arrow_shots", "arg_types": ["list"], "return_type": "int", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[[10,16],[2,8],[1,6],[7,12]]]), (True, [[[1,2],[3,4],[5,6],[7,8]]]),
                    (False, [[[1,2],[2,3],[3,4],[4,5]]]), (False, [[[1,10]]]),
                    (False, [[[1,5],[1,5],[1,5]]]), (False, [[[-10,-5],[-6,0],[1,3]]]),
                    (False, [[[1,2],[1,3],[1,4]]]), (False, [[[2,4],[1,3],[5,7],[6,8]]]),
                    (False, [[[1,10],[2,3],[4,5]]]), (False, [[[0,1],[1,2],[2,3]]]),
                ],
            },
            {
                "id": "lc_986", "lc_number": 986, "title": "Interval List Intersections", "difficulty": "Medium",
                "statement": "Given two sorted lists of disjoint closed intervals first_list and second_list, return all pairwise non-empty intersections in sorted order.",
                "examples": [
                    {"input": "first = [[0,2],[5,10],[13,23],[24,25]], second = [[1,5],[8,12],[15,24],[25,26]]", "output": "[[1,2],[5,5],[8,10],[15,23],[24,24],[25,25]]", "explanation": "Advance whichever interval ends first."}
                ],
                "constraints": ["0 <= len(first_list), len(second_list) <= 1,000"],
                "hints": ["Use two pointers i and j.", "Intersection is [max(a.start, b.start), min(a.end, b.end)] when lo <= hi.", "Increment the pointer whose interval finishes earlier."],
                "starter_code": "def interval_intersection(first_list: list[list[int]], second_list: list[list[int]]) -> list[list[int]]:\n    pass\n",
                "expected_time": "O(n + m)", "expected_space": "O(n + m)",
                "entry_point": "interval_intersection", "arg_types": ["list", "list"], "return_type": "list", "compare_mode": "exact",
                "raw_tests": [
                    (True, [[[0,2],[5,10],[13,23],[24,25]], [[1,5],[8,12],[15,24],[25,26]]]),
                    (True, [[[1,3],[5,9]], []]),
                    (False, [[], [[1,5]]]), (False, [[], []]),
                    (False, [[[1,5]], [[1,5]]]), (False, [[[1,2]], [[3,4]]]),
                    (False, [[[1,3]], [[3,5]]]), (False, [[[1,10]], [[2,3],[5,6],[8,9]]]),
                    (False, [[[0,5],[12,14],[15,18]], [[11,15],[18,19]]]),
                    (False, [[[3,5],[9,20]], [[4,5],[7,10],[11,12],[14,15],[16,20]]]),
                ],
            },
        ],
    },
]
