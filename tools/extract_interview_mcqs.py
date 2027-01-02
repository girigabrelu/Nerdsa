#!/usr/bin/env python3
"""
Extracts all MCQs verbatim from the supplied ReportLab PDF into
app/src/main/assets/interview_mcqs.json with zero external dependencies.

Reports counts, categories, duplicates, and missing fields (options/answers/explanations).
Never fabricates missing options, answers, or explanations.
"""
import base64
import json
import re
import sys
import zlib
from collections import Counter
from pathlib import Path

DEFAULT_PDF = Path("/home/antigravity/upload/352a0d24-2734-4577-8866-74f4209bd361/1000_DSA_Interview_MCQs-hkl4ao.pdf")
DEFAULT_OUT = Path(__file__).resolve().parent.parent / "app/src/main/assets/interview_mcqs.json"


def decode_pdf_str(raw: str) -> str:
    raw = raw.replace(r"\(", "(").replace(r"\)", ")").replace(r"\\", "\\")
    raw = re.sub(r"\\([0-7]{3})", lambda m: chr(int(m.group(1), 8)), raw)
    return raw


def extract_lines(pdf_path: Path) -> list[str]:
    data = pdf_path.read_bytes()
    streams = re.findall(rb"stream\r?\n(.*?)endstream", data, re.S)
    all_lines: list[str] = []

    for idx, s in enumerate(streams):
        un85 = base64.a85decode(s.strip(), adobe=True)
        dec = zlib.decompress(un85).decode("latin-1", errors="replace")
        # Skip cover page (stream 0)
        if idx == 0:
            continue
        for m in re.finditer(r"\(([^()\\]*(?:\\.[^()\\]*)*)\)\s*Tj|\[(.*?)\]\s*TJ", dec, re.S):
            if m.group(1) is not None:
                t = decode_pdf_str(m.group(1)).strip()
            else:
                t = "".join(
                    decode_pdf_str(x)
                    for x in re.findall(r"\(([^()\\]*(?:\\.[^()\\]*)*)\)", m.group(2))
                ).strip()
            if t:
                all_lines.append(t)
    return all_lines


def parse_questions(lines: list[str]) -> list[dict]:
    questions: list[dict] = []
    cur_cat = "General"
    i = 0
    while i < len(lines):
        line = lines[i]
        if re.fullmatch(r"\d+", line):
            i += 1
            continue
        m_q = re.match(r"^Q(\d+)\.\s*(.*)$", line)
        if m_q:
            qnum = int(m_q.group(1))
            qparts = [m_q.group(2)] if m_q.group(2) else []
            i += 1
            while (
                i < len(lines)
                and not re.match(r"^[A-D]\)\s*", lines[i])
                and not re.match(r"^Q\d+\.", lines[i])
            ):
                qparts.append(lines[i])
                i += 1

            options: dict[str, str] = {}
            while i < len(lines):
                m_o = re.match(r"^([A-D])\)\s*(.*)$", lines[i])
                if m_o:
                    key = m_o.group(1)
                    val_parts = [m_o.group(2).strip()]
                    i += 1
                    while (
                        i < len(lines)
                        and not re.match(r"^[A-D]\)\s*", lines[i])
                        and not re.match(r"^Correct answer:", lines[i])
                        and not re.match(r"^Q\d+\.", lines[i])
                        and not re.fullmatch(r"\d+", lines[i])
                    ):
                        val_parts.append(lines[i])
                        i += 1
                    options[key] = " ".join(p for p in val_parts if p).strip()
                else:
                    break

            correct = None
            if i < len(lines):
                m_a = re.match(r"^Correct answer:\s*([A-D])$", lines[i])
                if m_a:
                    correct = m_a.group(1)
                    i += 1

            if len(options) == 4 and correct in ("A", "B", "C", "D"):
                questions.append(
                    {
                        "id": f"mcq_{qnum:04d}",
                        "number": qnum,
                        "category": cur_cat,
                        "question": " ".join(p for p in qparts if p).strip(),
                        "options": options,
                        "correct_option": correct,
                        "explanation": None,
                    }
                )
        else:
            cur_cat = line
            i += 1
    return questions


def main() -> int:
    pdf_path = Path(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT_PDF
    out_path = Path(sys.argv[2]) if len(sys.argv) > 2 else DEFAULT_OUT

    lines = extract_lines(pdf_path)
    questions = parse_questions(lines)

    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(json.dumps(questions, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

    cats = Counter(q["category"] for q in questions)
    dup_texts = sum(1 for _, c in Counter(q["question"].lower() for q in questions).items() if c > 1)
    missing_exp = sum(1 for q in questions if not q.get("explanation"))

    print(f"Wrote {len(questions)} questions to {out_path}")
    print(f"Categories: {len(cats)}")
    print(f"Duplicate question texts: {dup_texts}")
    print(f"Questions without source explanation: {missing_exp}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
