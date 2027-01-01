"""On-device Python judging engine and playground runner for Nerpy."""
import copy
import io
import json
import math
import sys
import time
import traceback
import tracemalloc
from collections import Counter, defaultdict, deque
import heapq
import bisect
import itertools
import functools
from typing import Any, Dict, List, Optional, Set, Tuple

from dsa_types import (
    ListNode,
    Node,
    TreeNode,
    build_graph,
    build_linked_list,
    build_tree,
    serialize_graph,
    serialize_linked_list,
    serialize_tree,
)


def _format_val(v):
    try:
        return json.dumps(v, ensure_ascii=False)
    except Exception:
        return repr(v)


def _canonicalize_nested(val):
    if isinstance(val, list):
        items = [_canonicalize_nested(x) for x in val]
        try:
            return sorted(items)
        except TypeError:
            return sorted(items, key=lambda x: json.dumps(x, sort_keys=True, default=str))
    return val


def _canonicalize_inner_sorted_only(val):
    if isinstance(val, list):
        return [sorted(x) if isinstance(x, list) else x for x in val]
    return val


def _compare_values(actual, expected, compare_mode="exact", tol=1e-5):
    if compare_mode == "exact":
        return actual == expected
    if compare_mode == "float_tol":
        if actual is None or expected is None:
            return actual == expected
        try:
            return math.isclose(float(actual), float(expected), rel_tol=tol, abs_tol=tol)
        except Exception:
            return False
    if compare_mode == "sorted":
        if not isinstance(actual, list) or not isinstance(expected, list):
            return False
        if len(actual) != len(expected):
            return False
        try:
            return sorted(actual) == sorted(expected)
        except TypeError:
            return sorted(actual, key=str) == sorted(expected, key=str)
    if compare_mode == "sorted_nested":
        if not isinstance(actual, list) or not isinstance(expected, list):
            return False
        return _canonicalize_nested(actual) == _canonicalize_nested(expected)
    if compare_mode == "sorted_inner_only":
        if not isinstance(actual, list) or not isinstance(expected, list):
            return False
        return _canonicalize_inner_sorted_only(actual) == _canonicalize_inner_sorted_only(expected)
    if compare_mode == "sorted_groups":
        if not isinstance(actual, list) or not isinstance(expected, list):
            return False
        norm_a = sorted([sorted(g) if isinstance(g, list) else g for g in actual], key=lambda x: json.dumps(x, default=str))
        norm_e = sorted([sorted(g) if isinstance(g, list) else g for g in expected], key=lambda x: json.dumps(x, default=str))
        return norm_a == norm_e
    if compare_mode == "set_eq":
        try:
            return set(actual) == set(expected)
        except Exception:
            return False
    if compare_mode == "float_list_tol_or_none":
        if not isinstance(actual, list) or not isinstance(expected, list) or len(actual) != len(expected):
            return False
        for a, b in zip(actual, expected):
            if a is None or b is None:
                if a != b:
                    return False
            elif not math.isclose(float(a), float(b), rel_tol=tol, abs_tol=tol):
                return False
        return True
    return actual == expected


def _validate_special(mode, args, actual, expected):
    """Domain-specific validators for problems with multiple valid answers."""
    if mode == "course_order":
        num_courses, prereqs = args[0], args[1]
        if expected == []:
            return actual == []
        if not isinstance(actual, list) or len(actual) != num_courses:
            return False
        if set(actual) != set(range(num_courses)):
            return False
        pos = {c: i for i, c in enumerate(actual)}
        for a, b in prereqs:
            # to take a, must take b first
            if pos[b] > pos[a]:
                return False
        return True
    if mode == "mht_roots":
        if not isinstance(actual, list) or not isinstance(expected, list):
            return False
        return sorted(actual) == sorted(expected)
    if mode == "any_in_set":
        return actual in expected
    if mode == "k_pairs_smallest_sums":
        nums1, nums2, k = args[0], args[1], args[2]
        if not isinstance(actual, list) or not isinstance(expected, list):
            return False
        if len(actual) != len(expected):
            return False
        # Every pair must come from nums1 x nums2 and total sum must match sorted expected sums
        c1 = Counter(nums1)
        c2 = Counter(nums2)
        for pair in actual:
            if not isinstance(pair, list) or len(pair) != 2:
                return False
            if c1[pair[0]] == 0 or c2[pair[1]] == 0:
                return False
        # Verify sums match expected (handling ties)
        return sorted(sum(p) for p in actual) == sorted(sum(p) for p in expected)
    if mode == "k_closest_points":
        if not isinstance(actual, list) or not isinstance(expected, list):
            return False
        if len(actual) != len(expected):
            return False
        return sorted(p[0] ** 2 + p[1] ** 2 for p in actual) == sorted(p[0] ** 2 + p[1] ** 2 for p in expected)
    if mode == "top_k_frequent":
        nums, k = args[0], args[1]
        if not isinstance(actual, list) or len(actual) != k:
            return False
        if len(set(actual)) != k:
            return False
        freq = Counter(nums)
        exp_freqs = sorted((freq[x] for x in expected), reverse=True)
        act_freqs = sorted((freq.get(x, -1) for x in actual), reverse=True)
        return act_freqs == exp_freqs
    if mode == "float_list_tol":
        if not isinstance(actual, list) or not isinstance(expected, list) or len(actual) != len(expected):
            return False
        return all(math.isclose(float(a), float(b), rel_tol=1e-5, abs_tol=1e-5) for a, b in zip(actual, expected))
    if mode == "redundant_connection":
        return actual == expected
    return _compare_values(actual, expected, mode)


def _prepare_args(raw_args, arg_types):
    """Convert raw JSON args into Python objects (ListNode, TreeNode, Node, etc.)."""
    if not arg_types:
        return copy.deepcopy(raw_args), {}
    prepared = []
    meta = {}
    i = 0
    for t in arg_types:
        if t == "list_node":
            vals = raw_args[i]
            head, nodes = build_linked_list(vals, -1)
            prepared.append(head)
            meta[f"list_{i}"] = nodes
            i += 1
        elif t == "list_node_cycle":
            # consumes 2 raw args: values list, cycle pos
            vals = raw_args[i]
            pos = raw_args[i + 1]
            head, nodes = build_linked_list(vals, pos)
            prepared.append(head)
            meta["cycle_nodes"] = nodes
            meta["cycle_pos"] = pos
            i += 2
        elif t == "tree_node":
            prepared.append(build_tree(raw_args[i]))
            i += 1
        elif t == "graph_node":
            head, nodes = build_graph(raw_args[i])
            prepared.append(head)
            meta["orig_graph_nodes"] = set(id(n) for n in nodes.values())
            i += 1
        else:
            prepared.append(copy.deepcopy(raw_args[i]))
            i += 1
    return prepared, meta


def _serialize_result(result, return_type, meta):
    if return_type == "list_node":
        return serialize_linked_list(result)
    if return_type == "list_node_index":
        # Convert returned ListNode back to index (or -1 if None)
        if result is None:
            return -1
        nodes = meta.get("cycle_nodes", [])
        for idx, n in enumerate(nodes):
            if n is result:
                return idx
        return f"<invalid_node:{getattr(result, 'val', repr(result))}>"
    if return_type == "list_node_val":
        return result.val if result is not None else None
    if return_type == "tree_node":
        return serialize_tree(result)
    if return_type == "graph_node":
        if result is None:
            return []
        orig_ids = meta.get("orig_graph_nodes", set())
        # Verify deep copy: no returned node object shares identity with input nodes
        visited = set()
        q = deque([result])
        visited.add(id(result))
        while q:
            cur = q.popleft()
            if id(cur) in orig_ids:
                return "<error:returned_original_node_reference>"
            for nb in cur.neighbors:
                if id(nb) not in visited:
                    visited.add(id(nb))
                    q.append(nb)
        return serialize_graph(result)
    return result


def _exec_user_code(user_code):
    ns = {
        "__name__": "__nerpy_user__",
        "ListNode": ListNode,
        "TreeNode": TreeNode,
        "Node": Node,
        "List": List,
        "Dict": Dict,
        "Set": Set,
        "Tuple": Tuple,
        "Optional": Optional,
        "Any": Any,
        "deque": deque,
        "defaultdict": defaultdict,
        "Counter": Counter,
        "heapq": heapq,
        "bisect": bisect,
        "itertools": itertools,
        "functools": functools,
        "math": math,
    }
    exec(compile(user_code, "<solution.py>", "exec"), ns)
    return ns


def judge_submission_json(user_code: str, spec_json: str, sample_only: bool = False) -> str:
    """
    Execute user_code against problem spec_json and return a JSON verdict string.

    Verdict fields:
      status: "Accepted" | "Wrong Answer" | "Runtime Error"
      passed: int
      total: int
      runtime_ms: float
      memory_kb: float
      stdout: str
      error: str (optional)
      failing_input: str (optional)
      expected: str (optional)
      actual: str (optional)
      results: list of per-test summaries
    """
    spec = json.loads(spec_json)
    mode = spec.get("mode", "function")
    entry = spec.get("entry_point", "")
    arg_types = spec.get("arg_types", [])
    return_type = spec.get("return_type", "value")
    compare_mode = spec.get("compare_mode", "exact")
    in_place_arg_index = spec.get("in_place_arg_index", None)
    all_tests = spec.get("tests", [])
    tests = [t for t in all_tests if t.get("sample", False)] if sample_only else all_tests
    if sample_only and not tests:
        tests = all_tests[:2]

    stdout_buf = io.StringIO()
    old_stdout = sys.stdout
    old_recursion = sys.getrecursionlimit()
    sys.setrecursionlimit(max(old_recursion, 5000))

    tracemalloc.start()
    t0 = time.perf_counter_ns()
    passed = 0
    results = []

    try:
        sys.stdout = stdout_buf
        ns = _exec_user_code(user_code)

        first_failure = None

        if mode == "class":
            cls = ns.get(entry)
            if cls is None:
                raise AttributeError(f"Class '{entry}' not found in your code.")
            for idx, tc in enumerate(tests):
                is_sample = bool(tc.get("sample", False))
                ops = tc["ops"]
                args_list = tc["args"]
                expected_list = tc["expected"]
                obj = None
                actual_list = []
                for op, op_args in zip(ops, args_list):
                    if op == entry:
                        obj = cls(*copy.deepcopy(op_args))
                        actual_list.append(None)
                    else:
                        fn = getattr(obj, op)
                        actual_list.append(fn(*copy.deepcopy(op_args)))
                ok = _compare_values(actual_list, expected_list, compare_mode)
                if ok:
                    passed += 1
                    item = {"index": idx + 1, "passed": True, "is_sample": is_sample}
                    if sample_only or is_sample:
                        item["input"] = f"ops={_format_val(ops)}\nargs={_format_val(args_list)}"
                        item["expected"] = _format_val(expected_list)
                        item["actual"] = _format_val(actual_list)
                    results.append(item)
                else:
                    item = {"index": idx + 1, "passed": False, "is_sample": is_sample}
                    if sample_only or is_sample:
                        item["input"] = f"ops={_format_val(ops)}\nargs={_format_val(args_list)}"
                        item["expected"] = _format_val(expected_list)
                        item["actual"] = _format_val(actual_list)
                    results.append(item)
                    if first_failure is None:
                        first_failure = (idx + 1, is_sample, f"ops={_format_val(ops)}\nargs={_format_val(args_list)}", _format_val(expected_list), _format_val(actual_list))
                    if not sample_only:
                        break
        else:
            fn = ns.get(entry)
            if fn is None and "Solution" in ns:
                sol_obj = ns["Solution"]()
                fn = getattr(sol_obj, entry, None)
            if fn is None or not callable(fn):
                raise AttributeError(f"Function '{entry}' not found in your code.")

            for idx, tc in enumerate(tests):
                is_sample = bool(tc.get("sample", False))
                raw_args = tc["args"]
                expected = tc["expected"]
                prepared_args, meta = _prepare_args(raw_args, arg_types)
                raw_ret = fn(*prepared_args)
                if in_place_arg_index is not None:
                    actual = prepared_args[in_place_arg_index]
                else:
                    actual = _serialize_result(raw_ret, return_type, meta)

                if compare_mode in (
                    "course_order",
                    "mht_roots",
                    "any_in_set",
                    "k_pairs_smallest_sums",
                    "k_closest_points",
                    "top_k_frequent",
                    "float_list_tol",
                    "redundant_connection",
                ):
                    ok = _validate_special(compare_mode, raw_args, actual, expected)
                else:
                    ok = _compare_values(actual, expected, compare_mode)

                if ok:
                    passed += 1
                    item = {"index": idx + 1, "passed": True, "is_sample": is_sample}
                    if sample_only or is_sample:
                        item["input"] = _format_val(raw_args)
                        item["expected"] = _format_val(expected)
                        item["actual"] = _format_val(actual)
                    results.append(item)
                else:
                    item = {"index": idx + 1, "passed": False, "is_sample": is_sample}
                    if sample_only or is_sample:
                        item["input"] = _format_val(raw_args)
                        item["expected"] = _format_val(expected)
                        item["actual"] = _format_val(actual)
                    results.append(item)
                    if first_failure is None:
                        first_failure = (idx + 1, is_sample, _format_val(raw_args), _format_val(expected), _format_val(actual))
                    if not sample_only:
                        break

        elapsed_ms = (time.perf_counter_ns() - t0) / 1_000_000.0
        _, peak_bytes = tracemalloc.get_traced_memory()

        if first_failure is not None:
            fail_idx, fail_is_sample, fail_in, fail_exp, fail_act = first_failure
            payload = {
                "status": "Wrong Answer",
                "passed": passed,
                "total": len(tests),
                "runtime_ms": round(elapsed_ms, 2),
                "memory_kb": round(peak_bytes / 1024.0, 1),
                "stdout": stdout_buf.getvalue()[:4000],
                "failing_index": fail_idx,
                "failing_is_hidden": (not sample_only and not fail_is_sample),
                "results": results,
            }
            if sample_only or fail_is_sample:
                payload["failing_input"] = fail_in
                payload["expected"] = fail_exp
                payload["actual"] = fail_act
            return json.dumps(payload)

        return json.dumps({
            "status": "Accepted",
            "passed": passed,
            "total": len(tests),
            "runtime_ms": round(elapsed_ms, 2),
            "memory_kb": round(peak_bytes / 1024.0, 1),
            "stdout": stdout_buf.getvalue()[:4000],
            "results": results,
        })
    except Exception:
        elapsed_ms = (time.perf_counter_ns() - t0) / 1_000_000.0
        _, peak_bytes = tracemalloc.get_traced_memory()
        return json.dumps({
            "status": "Runtime Error",
            "passed": passed,
            "total": len(tests),
            "runtime_ms": round(elapsed_ms, 2),
            "memory_kb": round(peak_bytes / 1024.0, 1),
            "stdout": stdout_buf.getvalue()[:4000],
            "error": traceback.format_exc(limit=6)[-3000:],
            "results": results,
        })
    finally:
        sys.stdout = old_stdout
        sys.setrecursionlimit(old_recursion)
        tracemalloc.stop()


def run_playground_json(code: str, stdin_text: str = "") -> str:
    """Execute free-form Python code with optional stdin and capture stdout/stderr + metrics."""
    stdout_buf = io.StringIO()
    stderr_buf = io.StringIO()
    old_stdout, old_stderr, old_stdin = sys.stdout, sys.stderr, sys.stdin
    tracemalloc.start()
    t0 = time.perf_counter_ns()
    status = "OK"
    try:
        sys.stdout = stdout_buf
        sys.stderr = stderr_buf
        sys.stdin = io.StringIO(stdin_text)
        ns = {"__name__": "__main__"}
        exec(compile(code, "<playground.py>", "exec"), ns)
    except Exception:
        status = "Error"
        stderr_buf.write(traceback.format_exc(limit=8))
    finally:
        elapsed_ms = (time.perf_counter_ns() - t0) / 1_000_000.0
        _, peak_bytes = tracemalloc.get_traced_memory()
        sys.stdout, sys.stderr, sys.stdin = old_stdout, old_stderr, old_stdin
        tracemalloc.stop()
    return json.dumps({
        "status": status,
        "stdout": stdout_buf.getvalue()[:16000],
        "stderr": stderr_buf.getvalue()[:8000],
        "runtime_ms": round(elapsed_ms, 2),
        "memory_kb": round(peak_bytes / 1024.0, 1),
    })
