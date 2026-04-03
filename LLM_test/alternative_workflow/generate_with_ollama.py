import argparse
import csv
import json
import re
import urllib.request
from pathlib import Path
from datetime import datetime

ROOT = Path(r"E:\School\Winter term\COE 891\TASKANA_TEST")
LLM_ROOT = ROOT / "LLM_test"
TARGETS_CSV = LLM_ROOT / "target_methods.csv"
MODEL = "codeqwen:v1.5-chat"
URL = "http://localhost:11434/v1/chat/completions"


def slugify(text: str) -> str:
    return re.sub(r"[^a-zA-Z0-9]+", "_", text).strip("_").lower()


def load_targets():
    with TARGETS_CSV.open("r", encoding="utf-8") as f:
        return list(csv.DictReader(f))


def find_target(identifier: str):
    targets = load_targets()
    lowered = identifier.lower()
    for row in targets:
        full = f"{Path(row['class_file']).stem}.{row['method_name']}".lower()
        method = row['method_name'].lower()
        stem = Path(row['class_file']).stem.lower()
        if lowered in {full, method, stem}:
            return row
    raise SystemExit(f"Target not found in target_methods.csv: {identifier}")


def read_text(rel_path: str) -> str:
    return (ROOT / rel_path).read_text(encoding="utf-8")


def build_prompt(row: dict) -> str:
    class_source = read_text(row["class_file"])
    baseline_files = [p.strip() for p in row["baseline_test_file"].split(";") if p.strip()]
    baseline_sections = []
    for rel in baseline_files:
        baseline_sections.append(f"FILE: {rel}\n" + read_text(rel))
    baseline_text = "\n\n".join(baseline_sections)

    return f"""You are generating a JUnit 5 test candidate for a Java project.

Project: TASKANA
Module: {row['module']}
Target class file: {row['class_file']}
Target method: {row['method_name']}
Baseline source: {row['baseline_source']}
Existing manual baseline tests are provided below.

Requirements:
- Produce exactly one Java test class.
- Use JUnit 5.
- Use AssertJ if helpful.
- Focus on useful edge cases not already covered by the baseline tests.
- Keep the test self-contained.
- Do not explain anything outside the code.
- Return the answer as a single fenced ```java code block.
- If the method is static, call it directly.
- If helper enums or small fixtures are needed, define them inside the test class.

TARGET SOURCE:
{class_source}

EXISTING BASELINE TESTS:
{baseline_text}
"""


def call_ollama(prompt: str) -> dict:
    payload = {
        "model": MODEL,
        "messages": [
            {"role": "system", "content": "You generate Java JUnit tests."},
            {"role": "user", "content": prompt},
        ],
        "temperature": 0.2,
    }
    data = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(
        URL,
        data=data,
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=180) as resp:
        return json.loads(resp.read().decode("utf-8"))


def extract_java(content: str) -> str:
    match = re.search(r"```java\s*(.*?)```", content, re.DOTALL | re.IGNORECASE)
    if match:
        return match.group(1).strip() + "\n"
    return content.strip() + "\n"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("target", help="Method name or Class.method from target_methods.csv")
    args = parser.parse_args()

    row = find_target(args.target)
    stamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    stem = slugify(f"{Path(row['class_file']).stem}_{row['method_name']}")

    prompt_dir = LLM_ROOT / "raw_outputs" / "alternative_prompts"
    response_dir = LLM_ROOT / "raw_outputs" / "alternative_responses"
    generated_dir = LLM_ROOT / "generated_tests" / "alternative_workflow"
    for d in (prompt_dir, response_dir, generated_dir):
        d.mkdir(parents=True, exist_ok=True)

    prompt = build_prompt(row)
    prompt_path = prompt_dir / f"{stamp}_{stem}_prompt.txt"
    prompt_path.write_text(prompt, encoding="utf-8")

    response = call_ollama(prompt)
    response_path = response_dir / f"{stamp}_{stem}_response.json"
    response_path.write_text(json.dumps(response, indent=2), encoding="utf-8")

    content = response["choices"][0]["message"]["content"]
    java_code = extract_java(content)
    java_path = generated_dir / f"{stamp}_{stem}_candidate.java"
    java_path.write_text(java_code, encoding="utf-8")

    summary = {
        "target_method": f"{Path(row['class_file']).stem}.{row['method_name']}",
        "prompt_path": str(prompt_path),
        "response_path": str(response_path),
        "generated_java_path": str(java_path),
    }
    print(json.dumps(summary, indent=2))


if __name__ == "__main__":
    main()
