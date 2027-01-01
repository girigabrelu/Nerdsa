SOLUTIONS = {
    "lc_215": """
def find_kth_largest(nums: list, k: int) -> int:
    h = []
    for x in nums:
        heapq.heappush(h, x)
        if len(h) > k:
            heapq.heappop(h)
    return h[0]
""",
    "lc_347": """
def top_k_frequent(nums: list, k: int) -> list:
    cnt = Counter(nums)
    return [x for x, _ in heapq.nlargest(k, cnt.items(), key=lambda kv: kv[1])]
""",
    "lc_973": """
def k_closest(points: list, k: int) -> list:
    h = []
    for x, y in points:
        d = -(x * x + y * y)
        if len(h) < k:
            heapq.heappush(h, (d, [x, y]))
        elif d > h[0][0]:
            heapq.heapreplace(h, (d, [x, y]))
    return [p for _, p in h]
""",
    "lc_373": """
def k_smallest_pairs(nums1: list, nums2: list, k: int) -> list:
    if not nums1 or not nums2 or k == 0:
        return []
    h = []
    for i in range(min(len(nums1), k)):
        heapq.heappush(h, (nums1[i] + nums2[0], i, 0))
    res = []
    while h and len(res) < k:
        _, i, j = heapq.heappop(h)
        res.append([nums1[i], nums2[j]])
        if j + 1 < len(nums2):
            heapq.heappush(h, (nums1[i] + nums2[j + 1], i, j + 1))
    return res
""",
    "lc_295": """
class MedianFinder:
    def __init__(self):
        self.small = []  # max-heap via negation
        self.large = []  # min-heap

    def addNum(self, num: int) -> None:
        heapq.heappush(self.small, -num)
        heapq.heappush(self.large, -heapq.heappop(self.small))
        if len(self.large) > len(self.small):
            heapq.heappush(self.small, -heapq.heappop(self.large))

    def findMedian(self) -> float:
        if len(self.small) > len(self.large):
            return float(-self.small[0])
        return (-self.small[0] + self.large[0]) / 2.0
""",
}
