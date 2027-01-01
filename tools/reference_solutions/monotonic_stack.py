SOLUTIONS = {
    "lc_496": """
def next_greater_element(nums1: list, nums2: list) -> list:
    nxt = {}
    st = []
    for x in nums2:
        while st and st[-1] < x:
            nxt[st.pop()] = x
        st.append(x)
    return [nxt.get(x, -1) for x in nums1]
""",
    "lc_739": """
def daily_temperatures(temperatures: list) -> list:
    res = [0] * len(temperatures)
    st = []
    for i, t in enumerate(temperatures):
        while st and temperatures[st[-1]] < t:
            j = st.pop()
            res[j] = i - j
        st.append(i)
    return res
""",
    "lc_503": """
def next_greater_elements(nums: list) -> list:
    n = len(nums)
    res = [-1] * n
    st = []
    for i in range(2 * n):
        x = nums[i % n]
        while st and nums[st[-1]] < x:
            res[st.pop()] = x
        if i < n:
            st.append(i)
    return res
""",
    "lc_901": """
class StockSpanner:
    def __init__(self):
        self.st = []  # (price, span)

    def next(self, price: int) -> int:
        span = 1
        while self.st and self.st[-1][0] <= price:
            span += self.st.pop()[1]
        self.st.append((price, span))
        return span
""",
    "lc_84": """
def largest_rectangle_area(heights: list) -> int:
    st = []
    best = 0
    arr = heights + [0]
    for i, h in enumerate(arr):
        while st and arr[st[-1]] > h:
            height = arr[st.pop()]
            width = i if not st else i - st[-1] - 1
            best = max(best, height * width)
        st.append(i)
    return best
""",
}
