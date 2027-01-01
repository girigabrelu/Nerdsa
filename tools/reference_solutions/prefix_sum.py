SOLUTIONS = {
    "lc_303": """
class NumArray:
    def __init__(self, nums: list):
        self.prefix = [0]
        for x in nums:
            self.prefix.append(self.prefix[-1] + x)

    def sumRange(self, left: int, right: int) -> int:
        return self.prefix[right + 1] - self.prefix[left]
""",
    "lc_724": """
def pivot_index(nums: list) -> int:
    total = sum(nums)
    left = 0
    for i, x in enumerate(nums):
        if left == total - left - x:
            return i
        left += x
    return -1
""",
    "lc_560": """
def subarray_sum(nums: list, k: int) -> int:
    seen = {0: 1}
    run = cnt = 0
    for x in nums:
        run += x
        cnt += seen.get(run - k, 0)
        seen[run] = seen.get(run, 0) + 1
    return cnt
""",
    "lc_238": """
def product_except_self(nums: list) -> list:
    n = len(nums)
    res = [1] * n
    left = 1
    for i in range(n):
        res[i] = left
        left *= nums[i]
    right = 1
    for i in range(n - 1, -1, -1):
        res[i] *= right
        right *= nums[i]
    return res
""",
    "lc_525": """
def find_max_length(nums: list) -> int:
    seen = {0: -1}
    balance = best = 0
    for i, x in enumerate(nums):
        balance += 1 if x == 1 else -1
        if balance in seen:
            best = max(best, i - seen[balance])
        else:
            seen[balance] = i
    return best
""",
}
