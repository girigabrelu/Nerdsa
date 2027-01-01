#!/usr/bin/env python3
"""Generate all 19 remaining pattern JSON assets using verified reference solutions."""
import copy
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PYTHON_DIR = ROOT / "app" / "src" / "main" / "python"
ASSETS_DIR = ROOT / "app" / "src" / "main" / "assets" / "patterns"
REFS_DIR = ROOT / "tools" / "reference_solutions"

sys.path.insert(0, str(PYTHON_DIR))
sys.path.insert(0, str(ROOT / "tools"))

import judge  # noqa: E402
import gen_array_stack  # noqa: E402
import gen_tree_graph  # noqa: E402
import gen_most_asked  # noqa: E402


def load_ref(pattern_id, problem_id):
    ref_file = REFS_DIR / f"{pattern_id}.py"
    ns = {}
    exec(ref_file.read_text(), ns)
    return ns["SOLUTIONS"][problem_id]


def compute_expected_func(code, entry, arg_types, return_type, raw_args):
    ns = judge._exec_user_code(code)
    fn = ns[entry]
    prepared, meta = judge._prepare_args(raw_args, arg_types)
    ret = fn(*prepared)
    return judge._serialize_result(ret, return_type, meta)


def compute_expected_class(code, entry, ops, args_list):
    ns = judge._exec_user_code(code)
    cls = ns[entry]
    obj = None
    out = []
    for op, op_args in zip(ops, args_list):
        if op == entry:
            obj = cls(*copy.deepcopy(op_args))
            out.append(None)
        else:
            out.append(getattr(obj, op)(*copy.deepcopy(op_args)))
    return out


def main():
    all_pats = gen_array_stack.PATTERNS + gen_tree_graph.PATTERNS + gen_most_asked.PATTERNS

    # Start index with existing pattern 01 Two Pointers
    index_entries = [
        {
            "id": "two_pointers",
            "number": 1,
            "name": "Two Pointers",
            "category": "Array",
            "file": "01_two_pointers.json",
            "problem_count": 5,
        }
    ]

    for pat in all_pats:
        pid = pat["id"]
        problems_out = []
        for p in pat["problems"]:
            ref_code = load_ref(pid, p["id"])
            mode = p.get("mode", "function")
            tests_out = []
            if mode == "class":
                for is_sample, ops, args_list in p["raw_class_tests"]:
                    exp = compute_expected_class(ref_code, p["entry_point"], ops, args_list)
                    tests_out.append({
                        "sample": is_sample,
                        "ops": ops,
                        "args": args_list,
                        "expected": exp,
                    })
            else:
                for is_sample, raw_args in p["raw_tests"]:
                    exp = compute_expected_func(
                        ref_code,
                        p["entry_point"],
                        p["arg_types"],
                        p["return_type"],
                        raw_args,
                    )
                    tests_out.append({
                        "sample": is_sample,
                        "args": raw_args,
                        "expected": exp,
                    })

            prob_json = {
                "id": p["id"],
                "lc_number": p["lc_number"],
                "title": p["title"],
                "difficulty": p["difficulty"],
                "statement": p["statement"],
                "examples": p["examples"],
                "constraints": p["constraints"],
                "hints": p["hints"],
                "starter_code": p["starter_code"],
                "expected_time": p["expected_time"],
                "expected_space": p["expected_space"],
                "mode": mode,
                "entry_point": p["entry_point"],
                "arg_types": p.get("arg_types", []),
                "return_type": p.get("return_type", "value"),
                "compare_mode": p.get("compare_mode", "exact"),
                "tests": tests_out,
            }
            problems_out.append(prob_json)

        out_doc = {
            "id": pid,
            "number": pat["number"],
            "name": pat["name"],
            "category": pat["category"],
            "idea": pat["idea"],
            "when_to_use": pat["when_to_use"],
            "template": pat["template"],
            "dry_run": pat["dry_run"],
            "time_complexity": pat["time_complexity"],
            "space_complexity": pat["space_complexity"],
            "problems": problems_out,
        }
        out_path = ASSETS_DIR / pat["file"]
        out_path.write_text(json.dumps(out_doc, indent=2, ensure_ascii=False) + "\n")
        index_entries.append({
            "id": pid,
            "number": pat["number"],
            "name": pat["name"],
            "category": pat["category"],
            "file": pat["file"],
            "problem_count": len(problems_out),
        })

    (ASSETS_DIR / "index.json").write_text(json.dumps(index_entries, indent=2) + "\n")
    print(f"Generated {len(all_pats)} pattern files. Total patterns in index: {len(index_entries)}.")


if __name__ == "__main__":
    main()
