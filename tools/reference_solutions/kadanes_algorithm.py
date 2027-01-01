SOLUTIONS = {
    "lc_121": """
def max_profit(prices: list) -> int:
    min_p = float('inf')
    best = 0
    for p in prices:
        if p < min_p:
            min_p = p
        elif p - min_p > best:
            best = p - min_p
    return best
""",
    "lc_53": """
def max_subarray(nums: list) -> int:
    cur = best = nums[0]
    for x in nums[1:]:
        cur = max(x, cur + x)
        best = max(best, cur)
    return best
""",
    "lc_152": """
def max_product(nums: list) -> int:
    cur_max = cur_min = best = nums[0]
    for x in nums[1:]:
        if x < 0:
            cur_max, cur_min = cur_min, cur_max
        cur_max = max(x, cur_max * x)
        cur_min = min(x, cur_min * x)
        best = max(best, cur_max)
    return best
""",
    "lc_918": """
def max_subarray_sum_circular(nums: list) -> int:
    cur_max = max_sum = nums[0]
    cur_min = min_sum = nums[0]
    total = nums[0]
    for x in nums[1:]:
        total += x
        cur_max = max(x, cur_max + x)
        max_sum = max(max_sum, cur_max)
        cur_min = min(x, cur_min + x)
        min_sum = min(min_sum, cur_min)
    if max_sum < 0:
        return max_sum
    return max(max_sum, total - min_sum)
""",
    "lc_1749": """
def max_absolute_sum(nums: list) -> int:
    prefix = min_p = max_p = 0
    for x in nums:
        prefix += x
        if prefix < min_p:
            min_p = prefix
        if prefix > max_p:
            max_p = prefix
    return max_p - min_p
""",
}
