SOLUTIONS = {
    "lc_136": """
def single_number(nums: list) -> int:
    ans = 0
    for x in nums:
        ans ^= x
    return ans
""",
    "lc_191": """
def hamming_weight(n: int) -> int:
    c = 0
    while n:
        n &= n - 1
        c += 1
    return c
""",
    "lc_338": """
def count_bits(n: int) -> list:
    dp = [0] * (n + 1)
    for i in range(1, n + 1):
        dp[i] = dp[i >> 1] + (i & 1)
    return dp
""",
    "lc_268": """
def missing_number(nums: list) -> int:
    ans = len(nums)
    for i, x in enumerate(nums):
        ans ^= i ^ x
    return ans
""",
    "lc_190": """
def reverse_bits(n: int) -> int:
    res = 0
    for _ in range(32):
        res = (res << 1) | (n & 1)
        n >>= 1
    return res
""",
}
