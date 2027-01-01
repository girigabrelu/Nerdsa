SOLUTIONS = {
    "lc_875": """
def min_eating_speed(piles: list, h: int) -> int:
    lo, hi = 1, max(piles)
    while lo < hi:
        mid = (lo + hi) // 2
        hours = sum((p + mid - 1) // mid for p in piles)
        if hours <= h:
            hi = mid
        else:
            lo = mid + 1
    return lo
""",
    "lc_1283": """
def smallest_divisor(nums: list, threshold: int) -> int:
    lo, hi = 1, max(nums)
    while lo < hi:
        mid = (lo + hi) // 2
        total = sum((x + mid - 1) // mid for x in nums)
        if total <= threshold:
            hi = mid
        else:
            lo = mid + 1
    return lo
""",
    "lc_1011": """
def ship_within_days(weights: list, days: int) -> int:
    lo, hi = max(weights), sum(weights)
    while lo < hi:
        mid = (lo + hi) // 2
        needed = 1
        load = 0
        for w in weights:
            if load + w > mid:
                needed += 1
                load = 0
            load += w
        if needed <= days:
            hi = mid
        else:
            lo = mid + 1
    return lo
""",
    "lc_1482": """
def min_days(bloom_day: list, m: int, k: int) -> int:
    if m * k > len(bloom_day):
        return -1
    def can(d):
        bouquets = adj = 0
        for b in bloom_day:
            if b <= d:
                adj += 1
                if adj == k:
                    bouquets += 1
                    adj = 0
            else:
                adj = 0
        return bouquets >= m
    lo, hi = min(bloom_day), max(bloom_day)
    while lo < hi:
        mid = (lo + hi) // 2
        if can(mid):
            hi = mid
        else:
            lo = mid + 1
    return lo
""",
    "lc_410": """
def split_array(nums: list, k: int) -> int:
    lo, hi = max(nums), sum(nums)
    while lo < hi:
        mid = (lo + hi) // 2
        parts = 1
        cur = 0
        for x in nums:
            if cur + x > mid:
                parts += 1
                cur = 0
            cur += x
        if parts <= k:
            hi = mid
        else:
            lo = mid + 1
    return lo
""",
}
