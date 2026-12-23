"""Checks that requirements and tests match, and prints a table that links them.

Usage: python scripts/traceability.py
Needs the full Git history. Exits with 1 if something does not match.
"""
import re
import subprocess
import sys
from collections import Counter, defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
REQUIREMENTS = ROOT / "docs" / "requirements.md"
EVIDENCE = [("backend/src/test", "*.java"), ("backend/src/test", "*.kt"), (".github/workflows", "*.yml")]
STATUSES = {"2019", "open", "done", "retired"}
ID = re.compile(r"\b(?:FR|SEC|QR)-\d+\b")


def git(*args):
    return subprocess.run(["git", "-C", str(ROOT), *args], check=True, capture_output=True, encoding="utf-8").stdout


def read_requirements(errors):
    rows = []
    for line in REQUIREMENTS.read_text(encoding="utf-8").splitlines():
        cells = [cell.strip() for cell in line.strip("| ").split("|")]
        if line.startswith("|") and ID.fullmatch(cells[0]):
            rows.append((cells[0], cells[-1]))
            if cells[-1] not in STATUSES:
                errors.append(f"{cells[0]} has the unknown status '{cells[-1]}'")
    if not rows:
        errors.append(f"no requirements found in {REQUIREMENTS.name}")
    errors += [f"{id} is listed {n} times" for id, n in Counter(id for id, _ in rows).items() if n > 1]
    return rows


def read_evidence():
    found = defaultdict(set)
    for folder, pattern in EVIDENCE:
        for path in (ROOT / folder).rglob(pattern):
            for id in ID.findall(path.read_text(encoding="utf-8")):
                found[id].add(path.name)
    return found


def read_pull_requests():
    """Maps each ID in a `Req:` footer to the pull requests that brought the commits to main."""
    found = defaultdict(set)
    for merge in git("log", "--first-parent", "--merges", "--format=%H %s").splitlines():
        number = re.search(r" Merge pull request #(\d+) ", merge)
        if number:
            commit = merge.split()[0]
            # Git does not see these lines as trailers, because "Refs #8" has no colon.
            messages = git("log", "--format=%B", f"{commit}^1..{commit}^2")
            for footer in re.findall(r"^Req: .*$", messages, re.MULTILINE):
                for id in ID.findall(footer):
                    found[id].add(int(number[1]))
    return found


def main():
    errors = []
    requirements = read_requirements(errors)
    evidence = read_evidence()
    pull_requests = read_pull_requests()

    known = {id for id, _ in requirements}
    errors += [f"{id} does not exist, but {', '.join(sorted(evidence[id]))} names it"
               for id in sorted(evidence.keys() - known)]
    errors += [f"{id} is done, but no test or CI check names it"
               for id, status in requirements if status == "done" and not evidence[id]]

    print("| Requirement | Status | Test or check | Pull requests |\n|---|---|---|---|")
    for id, status in requirements:
        print(f"| {id} | {status} | {', '.join(sorted(evidence[id]))} "
              f"| {', '.join(f'#{n}' for n in sorted(pull_requests[id]))} |")
    for error in errors:
        print(f"error: {error}", file=sys.stderr)
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
