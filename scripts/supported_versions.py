"""Checks that the Java and Spring Boot versions in backend/pom.xml still receive free security updates.

Usage: python scripts/supported_versions.py
Asks endoflife.date. Exits with 1 if a version has reached its end or cannot be looked up.
"""
import json
import re
import sys
import urllib.request
from datetime import date
from pathlib import Path

POM = Path(__file__).resolve().parent.parent / "backend" / "pom.xml"


def version(pattern, pom):
    match = re.search(pattern, pom)
    if not match:
        sys.exit(f"{POM.name}: no match for {pattern}")
    return match.group(1)


def end_of_free_updates(product, release):
    url = f"https://endoflife.date/api/{product}/{release}.json"
    request = urllib.request.Request(url, headers={"User-Agent": "supported-versions-check"})
    with urllib.request.urlopen(request, timeout=20) as answer:
        return date.fromisoformat(json.load(answer)["eol"])


def main():
    pom = POM.read_text(encoding="utf-8")
    used = [
        ("spring-boot", version(r"<artifactId>spring-boot-starter-parent</artifactId>\s*<version>(\d+\.\d+)", pom)),
        ("eclipse-temurin", version(r"<java\.version>(\d+)</java\.version>", pom)),
    ]
    expired = False
    for product, release in used:
        end = end_of_free_updates(product, release)
        expired |= end < date.today()
        print(f"{product} {release}: free security updates until {end}{' - EXPIRED' if end < date.today() else ''}")
    return 1 if expired else 0


if __name__ == "__main__":
    sys.exit(main())
