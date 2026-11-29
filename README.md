# Disk Usage Analyzer

Java tool that scans a folder and reports what's eating your storage.

## Features
- Recursive folder size scan (symlink-safe, skips unreadable folders)
- Top-K biggest files using a **hand-written min-heap** (O(n log k), O(k) memory)
- Duplicate finder: groups by size first, then SHA-256 only on groups with 2+ files
- File type breakdown by extension

## Benchmarks
Folder: <describe it>, <N> files, <X> GB. Median of 5 runs after warm-up.

| Task | Time |
|---|---|
| Folder size scan | __ ms |
| Top-10 files | __ ms |
| Duplicate finder | __ ms |

Duplicate finder hashed **__ of __ files (__%)** thanks to size grouping.

## How it works
(2-3 sentences each: DFS recursion, why a min-heap, why size-then-hash)

## What broke (and how I fixed it)
- Symlink loops -> skip symlinks
- Unreadable folders (listFiles() returns null) -> treat as empty
- Empty files all "match" -> ignored them

## Run it
mvn compile
java -cp target/classes com.rangan.DiskUsage <folder>

## Tests
mvn test

## Roadmap
Spring Boot API, React treemap
