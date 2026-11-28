#!/usr/bin/env python3
"""Merge the open-PR branches into a throwaway consolidated branch, resolving the ONE conflict
shape these branches produce: both sides appended entries to the same Map literal in
Overrides.scala / CodeGlossary.scala.

"Keep both sides" is only correct for a PURE APPEND conflict, so each hunk is checked before the
markers are stripped:
  - the conflicted file must be one of the two glossary files,
  - neither side may be empty (that would be a delete/modify, not an append),
  - the two sides must share no identical non-comment line (that would be the SAME key edited on
    both sides, where keeping both silently keeps the last pair -- the defect class dup-keys.scala
    exists for),
  - and no MAP KEY may appear on both sides. Comparing whole lines is not enough: one side carrying
    `"lect-w04-objects" -> Map("grön" -> "green")` and the other the extended
    `"lect-w04-objects" -> Map("grön" -> "green", "exempel" -> "example", ...)` are different lines
    but the same key, so the right resolution is "take the superset", not "keep both". Keeping both
    there compiles, and even behaves correctly because the last pair wins -- which is exactly why it
    has to be caught here rather than left to be noticed.
Anything else stops the run and is left conflicted for a human to look at.

ALWAYS run scratch/dup-keys.scala afterwards regardless: this guard is a pre-check, not a proof.

Usage: python3 autotranslate/scratch/merge-consolidated.py <branch>...
"""
import subprocess, sys, re

ALLOWED = {"autotranslate/Overrides.scala", "autotranslate/CodeGlossary.scala"}

def git(*a):
    return subprocess.run(["git", *a], capture_output=True, text=True)

def conflicted():
    return [f for f in git("diff", "--name-only", "--diff-filter=U").stdout.split() if f]

def body(lines):
    """non-blank, non-comment payload lines of one conflict side"""
    return [l.strip() for l in lines if l.strip() and not l.strip().startswith("//")]

KEY = re.compile(r'^\s*(""".*?"""|"(?:[^"\\]|\\.)*")\s*->')

def keys(lines):
    """the map keys a conflict side defines, so an extended entry is not mistaken for a new one"""
    return {m.group(1) for l in lines if (m := KEY.match(l))}

def resolve(path):
    out, hunks = [], 0
    it = iter(open(path).read().split("\n"))
    for line in it:
        if not line.startswith("<<<<<<<"):
            out.append(line); continue
        ours, theirs, cur = [], [], None
        for l in it:
            if l.startswith("======="): cur = theirs; continue
            if l.startswith(">>>>>>>"): break
            (theirs if cur is theirs else ours).append(l)
        a, b = body(ours), body(theirs)
        if not a or not b:
            print(f"  STOP {path}: one side of a hunk is empty (delete/modify, not append)"); return None
        shared = set(a) & set(b)
        if shared:
            print(f"  STOP {path}: both sides carry the same line(s): {sorted(shared)[:3]}"); return None
        dup = keys(a) & keys(b)
        if dup:
            print(f"  STOP {path}: both sides define the same map key(s): {sorted(dup)[:3]}"
                  f"\n       -> take the SUPERSET side, do not keep both"); return None
        out.extend(ours); out.extend(theirs); hunks += 1
    return "\n".join(out), hunks

for br in sys.argv[1:]:
    r = git("merge", "--no-edit", br)
    if r.returncode == 0:
        print(f"{br} :: ok"); continue
    files = conflicted()
    bad = [f for f in files if f not in ALLOWED]
    if bad or not files:
        print(f"{br} :: STOP, unexpected conflict in {bad or 'nothing'}"); sys.exit(1)
    total = 0
    for f in files:
        got = resolve(f)
        if got is None: sys.exit(1)
        text, n = got
        open(f, "w").write(text); total += n
        git("add", f)
    c = git("commit", "--no-edit")
    if c.returncode != 0:
        print(f"{br} :: STOP, commit failed: {c.stderr.strip()[:200]}"); sys.exit(1)
    print(f"{br} :: merged, {total} append hunk(s) kept both sides in {len(files)} file(s)")
print("all merged")
