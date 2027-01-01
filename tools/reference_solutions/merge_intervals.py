SOLUTIONS = {
    "lc_56": """
def merge(intervals: list) -> list:
    out = []
    for s, e in sorted(intervals):
        if out and s <= out[-1][1]:
            out[-1][1] = max(out[-1][1], e)
        else:
            out.append([s, e])
    return out
""",
    "lc_57": """
def insert(intervals: list, new_interval: list) -> list:
    res = []
    i, n = 0, len(intervals)
    ns, ne = new_interval
    while i < n and intervals[i][1] < ns:
        res.append(intervals[i])
        i += 1
    while i < n and intervals[i][0] <= ne:
        ns = min(ns, intervals[i][0])
        ne = max(ne, intervals[i][1])
        i += 1
    res.append([ns, ne])
    while i < n:
        res.append(intervals[i])
        i += 1
    return res
""",
    "lc_435": """
def erase_overlap_intervals(intervals: list) -> int:
    intervals = sorted(intervals, key=lambda x: x[1])
    end = float('-inf')
    removed = 0
    for s, e in intervals:
        if s >= end:
            end = e
        else:
            removed += 1
    return removed
""",
    "lc_452": """
def find_min_arrow_shots(points: list) -> int:
    if not points:
        return 0
    points = sorted(points, key=lambda x: x[1])
    arrows = 1
    end = points[0][1]
    for s, e in points[1:]:
        if s > end:
            arrows += 1
            end = e
    return arrows
""",
    "lc_986": """
def interval_intersection(first_list: list, second_list: list) -> list:
    i = j = 0
    res = []
    while i < len(first_list) and j < len(second_list):
        lo = max(first_list[i][0], second_list[j][0])
        hi = min(first_list[i][1], second_list[j][1])
        if lo <= hi:
            res.append([lo, hi])
        if first_list[i][1] < second_list[j][1]:
            i += 1
        else:
            j += 1
    return res
""",
}
