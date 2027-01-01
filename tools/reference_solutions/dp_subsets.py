SOLUTIONS = {
    "lc_416": """
def can_partition(nums: list) -> bool:
    total = sum(nums)
    if total % 2 == 1:
        return False
    target = total // 2
    dp = [True] + [False] * target
    for x in nums:
        for s in range(target, x - 1, -1):
            if dp[s - x]:
                dp[s] = True
    return dp[target]
""",
    "lc_494": """
def find_target_sum_ways(nums: list, target: int) -> int:
    total = sum(nums)
    if abs(target) > total or (total + target) % 2 == 1:
        return 0
    sub = (total + target) // 2
    dp = [0] * (sub + 1)
    dp[0] = 1
    for x in nums:
        for s in range(sub, x - 1, -1):
            dp[s] += dp[s - x]
    return dp[sub]
""",
    "lc_322": """
def coin_change(coins: list, amount: int) -> int:
    INF = amount + 1
    dp = [0] + [INF] * amount
    for c in coins:
        for s in range(c, amount + 1):
            if dp[s - c] + 1 < dp[s]:
                dp[s] = dp[s - c] + 1
    return -1 if dp[amount] == INF else dp[amount]
""",
    "lc_518": """
def change(amount: int, coins: list) -> int:
    dp = [0] * (amount + 1)
    dp[0] = 1
    for c in coins:
        for s in range(c, amount + 1):
            dp[s] += dp[s - c]
    return dp[amount]
""",
    "lc_1049": """
def last_stone_weight_ii(stones: list) -> int:
    total = sum(stones)
    target = total // 2
    dp = [True] + [False] * target
    for x in stones:
        for s in range(target, x - 1, -1):
            if dp[s - x]:
                dp[s] = True
    for s in range(target, -1, -1):
        if dp[s]:
            return total - 2 * s
    return total
""",
}
