#!/usr/bin/env python3
"""Reverse check (blueprint step 15): structural claims of the documents against the code.

Mechanical part only: story and example ids (invariants.md, the Example Mapping's home, against the
feature files and the intent inventory), states and events (the brief's lifecycle against the domain
code and the AsyncAPI messages), enum values (both specs against the hand-written Java enums), Problem
codes (OpenAPI against the codes the code produces) and column names (backticked in the ADRs and the
design documents, against the migrated database). Claims it cannot extract are checked by reading.
Prints the drift table; exit code 1 on any drift.
Usage: reverse_check.py <repository root> <inventory.yaml> [<columns file: table.column per line>]
"""
import glob
import re
import sys

import yaml

DOCS = "docs/cooking-assistance"
MAIN = "cooking-assistance/src/main/java"


def read(path):
    with open(path, encoding="utf-8") as f:
        return f.read()


def fold(name):
    return re.sub(r"[^a-z0-9]", "", name.lower())


def examples_of_the_mapping(root):
    """`US-CA-03 R1.E1` items of invariants.md, keyed by story; an id of the map's story before its
    split (US-CA-01) belongs to the story of its heading (### US-CA-01a)."""
    claims, heading = {}, None
    for line in read(f"{root}/{DOCS}/design/invariants.md").splitlines():
        if line.startswith("### US-CA-"):
            heading = line[4:].split()[0]
        if "also shown by" in line.lower():
            continue  # a citation of another rule's example, not an example of this rule
        for story, example in re.findall(r"`(US-CA-\w+) (R\d+\.E\d+|S\d+\.E\d+)`", line):
            if heading and heading != story and heading.startswith(story):
                story = heading
            claims.setdefault(story, set()).add(example)
    return claims


def scenarios(root):
    """story -> {example: planned?} from the feature files' tags."""
    found = {}
    for path in glob.glob(f"{root}/larder-app/src/test/resources/features/*.feature"):
        text = read(path)
        story = re.search(r"^@\S+ @(US-CA-\w+)", text, re.M).group(1)
        for tags in re.findall(r"^\s*(@[^\n]*)\n\s*Scenario", text, re.M):
            for example in re.findall(r"@((?:R|S)\d+\.E\d+)", tags):
                found.setdefault(story, {})[example] = "@planned" in tags or "@wip" in tags
    return found


def check_examples(root, inventory, drift):
    mapping, features = examples_of_the_mapping(root), scenarios(root)
    stories = inventory["user_stories"]
    checked = 0
    for story, examples in mapping.items():
        planned = set(stories.get(story, {}).get("planned_examples", {}))
        for example in sorted(examples):
            checked += 1
            if example not in features.get(story, {}):
                drift.append(("example", f"{story} {example}", "invariants.md", "feature files",
                              "no scenario" + (" (planned in the inventory)" if example in planned else "")))
            elif features[story][example] and example not in planned:
                drift.append(("example", f"{story} {example}", "inventory", "feature files",
                              "scenario tagged @planned/@wip but the example is active in the inventory"))
    for story, examples in features.items():
        if story not in stories:
            drift.append(("example", story, "user-story list", "feature files", "@US tag of no user story"))
        for example in sorted(examples):
            checked += 1
            if example not in mapping.get(story, set()):
                drift.append(("example", f"{story} {example}", "feature files", "invariants.md",
                              "scenario with no example on the map"))
    for story, spec in stories.items():
        for example in spec["examples"]:
            checked += 1
            if example not in mapping.get(story, set()):
                drift.append(("example", f"{story} {example}", "inventory", "invariants.md",
                              "inventory example not on the map"))
    return checked


def java_enums(root):
    enums = {}
    for path in glob.glob(f"{root}/{MAIN}/**/*.java", recursive=True):
        for name, body in re.findall(r"\benum (\w+)\s*(?:implements [\w, ]+)?\{(.*?)(?:;|\}\s*$)", read(path), re.S):
            body = re.sub(r"//[^\n]*|/\*.*?\*/", "", body, flags=re.S)
            values = re.findall(r"(?:^|,)\s*([A-Z][A-Z0-9_]*)\s*(?=\(|,|$)", body.strip(), re.M)
            enums[name] = (path.removeprefix(f"{root}/"), set(values))
    return enums


def spec_enums(spec):
    """(schema name, enum values) of every named schema and of every enum property of one."""
    found = []
    for name, schema in (spec.get("components", {}).get("schemas") or {}).items():
        if "enum" in schema:
            found.append((name, set(map(str, schema["enum"]))))
        for prop, sub in (schema.get("properties") or {}).items():
            if isinstance(sub, dict) and "enum" in sub:
                found.append((f"{name}.{prop}", set(map(str, sub["enum"]))))
    return found


def check_enums(root, drift, unmatched):
    enums = java_enums(root)
    checked = 0
    for spec_file in ("cooking-assistance.openapi.yaml", "cooking-assistance.asyncapi.yaml"):
        spec = yaml.safe_load(read(f"{root}/{DOCS}/api/{spec_file}"))
        for name, values in spec_enums(spec):
            simple = name.split(".")[-1]
            java = enums.get(name) or enums.get(simple[0].upper() + simple[1:])
            if java is None:
                unmatched.append(f"{spec_file}: {name} {sorted(values)}")
                continue
            checked += 1
            path, code = java
            spec_folded, code_folded = {fold(v) for v in values}, {fold(v) for v in code}
            # a property may narrow the type to the values its message carries (HelpProvided: ANSWERED)
            narrowed = "." in name and spec_folded <= code_folded
            if spec_folded != code_folded and not narrowed:
                drift.append(("enum", f"{name}", spec_file, path,
                              f"spec only {sorted(spec_folded - code_folded)}, code only {sorted(code_folded - spec_folded)}"))
    return checked


def check_problem_codes(root, drift):
    spec = yaml.safe_load(read(f"{root}/{DOCS}/api/cooking-assistance.openapi.yaml"))
    text = yaml.safe_dump(spec)
    documented = set(re.findall(r"\b([A-Z][A-Z]+(?:_[A-Z]+)+|NOT_FOUND|CONFLICT)\b", text))
    produced = set()
    for path in glob.glob(f"{root}/{MAIN}/**/*.java", recursive=True):
        source = read(path)
        produced |= set(re.findall(r'super\(\s*"[^"]*",\s*"([A-Z_]+)"', source))
        if path.endswith("NamedProblem.java"):
            produced |= set(re.findall(r"^\s*([A-Z][A-Z_]+)\(HttpStatus", source, re.M))
        produced |= set(re.findall(r'"(NOT_[A-Z_]+|[A-Z]+_NOT_[A-Z_]+)"', source))
    for code in sorted(produced - documented):
        drift.append(("enum", f"Problem code {code}", "OpenAPI", "code", "produced, not named in the spec"))
    return len(produced)


def check_states_and_events(root, drift):
    brief = read(f"{root}/{DOCS}/design/design-brief.md")
    lifecycle = brief.split("## 3. Lifecycle", 1)[1].split("\n## ", 1)[0]
    states = {fold(s) for s in re.findall(r"\b(Open|Answered|Closed|Cancelled|Timed out)\b", lifecycle.split("| From |")[0])}
    status = java_enums(root).get("HelpRequestStatus", ("", set()))
    code_states = {fold(v) for v in status[1]}
    checked = len(states | code_states)
    if states != code_states:
        drift.append(("state", "Help Request states", "design-brief.md §3", status[0],
                      f"brief only {sorted(states - code_states)}, code only {sorted(code_states - states)}"))
    # an Event cell may name two events in order ("Help rejected, then Help request cancelled (…)")
    # or none ("— (no event)")
    events = set()
    for cell in re.findall(r"^\|[^|]*\|[^|]*\|\s*([^|]+?)\s*\|", lifecycle, re.M):
        for event in re.split(r",\s*then\s+|\s+then\s+|\s*\+\s*", re.sub(r"\([^)]*\)", "", cell)):
            event = event.strip().removeprefix("once every side has timed out:").strip()
            if event and event not in ("Event", "---", "—"):
                events.add(fold(event))
    classes = {fold(p.rsplit("/", 1)[1][:-5]) for p in glob.glob(f"{root}/{MAIN}/**/domain/**/*.java", recursive=True)}
    for event in sorted(events):
        checked += 1
        if event not in classes:
            drift.append(("name", f"event '{event}'", "design-brief.md §3", "domain", "no domain class of that name"))
    return checked


def check_columns(root, columns_file, drift):
    if not columns_file:
        return 0
    real = {line.strip() for line in open(columns_file) if line.strip()}
    tables = {c.split(".")[0] for c in real}
    names = tables | {c.split(".")[1] for c in real} | {"cooking_assistance"}
    checked = 0
    for path in glob.glob(f"{root}/{DOCS}/adr/*.md") + glob.glob(f"{root}/{DOCS}/design/*.md"):
        for claim in sorted(set(re.findall(r"`([a-z]+_[a-z_]+(?:\.[a-z_]+)?)`", read(path)))):
            checked += 1
            if "." in claim and claim not in real or "." not in claim and claim not in names:
                drift.append(("column", claim, path.removeprefix(f"{root}/"), "migrated database", "no such table or column"))
    return checked


def main(root, inventory_path, columns_file=None):
    inventory = yaml.safe_load(read(inventory_path))
    drift, unmatched = [], []
    counts = {
        "story and example ids": check_examples(root, inventory, drift),
        "states and events": check_states_and_events(root, drift),
        "enums": check_enums(root, drift, unmatched),
        "problem codes": check_problem_codes(root, drift),
        "columns": check_columns(root, columns_file, drift),
    }
    print("| # | Kind | Claim | Document location | Code location | Finding |\n|---|---|---|---|---|---|")
    for i, (kind, claim, doc, code, finding) in enumerate(drift, 1):
        print(f"| {i} | {kind} | {claim} | {doc} | {code} | {finding} |")
    print("\nChecked: " + ", ".join(f"{kind} {n}" for kind, n in counts.items()) + f"; drifted {len(drift)}")
    if unmatched:
        print("\nSpec enums with no hand-written Java enum of the same name (check by reading):")
        print("\n".join(f"- {u}" for u in unmatched))
    return 1 if drift else 0


if __name__ == "__main__":
    sys.exit(main(*sys.argv[1:]))
