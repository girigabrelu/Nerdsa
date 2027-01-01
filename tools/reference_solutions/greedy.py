SOLUTIONS = {
    "lc_455": """
def find_content_children(g: list, s: list) -> int:
    g = sorted(g)
    s = sorted(s)
    i = j = 0
    while i < len(g) and j < len(s):
        if s[j] >= g[i]:
            i += 1
        j += 1
    return i
""",
    "lc_55": """
def can_jump(nums: list) -> bool:
    far = 0
    for i, x in enumerate(nums):
        if i > far:
            return False
        far = max(far, i + x)
    return True
""",
    "lc_763": """
def partition_labels(s: str) -> list:
    last = {ch: i for i, ch in enumerate(s)}
    res = []
    start = end = 0
    for i, ch in enumerate(s):
        end = max(end, last[ch])
        if i == end:
            res.append(end - start + 1)
            start = i + 1
    return res
""",
    "lc_134": """
def can_complete_circuit(gas: list, cost: list) -> int:
    if sum(gas) < sum(cost):
        return -1
    tank = start = 0
    for i in range(len(gas)):
        tank += gas[i] - cost[i]
        if tank < 0:
            tank = 0
            start = i + 1
    return start
""",
    "lc_45": """
def jump(nums: list) -> int:
    jumps = cur_end = far = 0
    for i in range(len(nums) - 1):
        far = max(far, i + nums[i])
        if i == cur_end:
            jumps += 1
            cur_end = far
    return jumps
""",
}
