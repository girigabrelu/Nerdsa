#!/usr/bin/env python3
"""Host-side verifier that checks every problem JSON asset against its reference solution."""
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PYTHON_DIR = ROOT / "app" / "src" / "main" / "python"
ASSETS_DIR = ROOT / "app" / "src" / "main" / "assets" / "patterns"
REFS_DIR = ROOT / "tools" / "reference_solutions"

sys.path.insert(0, str(PYTHON_DIR))
import judge  # noqa: E402


def load_reference_code(pattern_id: str, problem_id: str) -> str:
    ref_file = REFS_DIR / f"{pattern_id}.py"
    if not ref_file.exists():
        raise FileNotFoundError(f"Missing reference file: {ref_file}")
    ns = {}
    exec(ref_file.read_text(), ns)
    sol_map = ns.get("SOLUTIONS", {})
    if problem_id not in sol_map:
        raise KeyError(f"Missing reference solution for {problem_id} in {ref_file}")
    return sol_map[problem_id]


def main():
    index_path = ASSETS_DIR / "index.json"
    index = json.loads(index_path.read_text())
    total_problems = 0
    total_tests = 0
    failures = []

    for entry in index:
        pattern_id = entry["id"]
        pfile = ASSETS_DIR / entry["file"]
        pdata = json.loads(pfile.read_text())
        for prob in pdata["problems"]:
            total_problems += 1
            tests = prob.get("tests", [])
            total_tests += len(tests)
            if len(tests) < 10:
                failures.append((prob["id"], f"Only {len(tests)} tests (need >= 10)"))
                continue
            code = load_reference_code(pattern_id, prob["id"])
            res = json.loads(judge.judge_submission_json(code, json.dumps(prob), sample_only=False))
            if res["status"] != "Accepted":
                failures.append((prob["id"], f"{res['status']} ({res['passed']}/{res['total']}): {res.get('error') or res.get('failing_input')} exp={res.get('expected')} act={res.get('actual')}"))

    print(f"Verified {total_problems} problems, {total_tests} total tests across {len(index)} pattern(s).")
    if failures:
        print("FAILURES:")
        for pid, msg in failures:
            print(f"  - {pid}: {msg}")
        sys.exit(1)
    print("ALL PASSED!")


if __name__ == "__main__":
    main()
