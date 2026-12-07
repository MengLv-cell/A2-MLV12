# PROG2004 A2 Theme Park Management System

This Java project models a theme park with staff, visitors, rides, shows, and inspectable facilities. `AssignmentTwo` runs eight demonstrations covering the assessment features.

## Build and run

Open PowerShell in the project root. Make sure the Java Development Kit is installed and `javac` is available on your PATH.

```powershell
New-Item -ItemType Directory -Path out -Force | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Path src -Filter '*.java').FullName
if ($LASTEXITCODE -eq 0) { java -cp out AssignmentTwo }
```

## Demonstrations

1. **People** — Edit and validate staff and visitor details, preserve IDs, and sort visitors by age and then ID.
2. **Inspections** — Assign, replace, and remove an operator. Inspect rides and toilets and query their latest completed inspections.
3. **Waiting lines** — Serve visitors in FIFO order and check that serving one attraction leaves another attraction's queue intact.
4. **Visit history** — Record repeat visits, find visitors by ID, and sort history without changing the original service order.
5. **Operating cycles** — Apply ride and show operating rules, serve visitors up to capacity, and update visit histories.
6. **Park management** — Register attractions and report service events and distinct visitors.
7. **Backup and restore** — Restore a ride closed for inspection, finish its inspection, and handle older or malformed backup files.
8. **Concurrent operation** — Run attractions in parallel and verify the shared attendance count against their visit histories.

## Backup format and design

Each park snapshot is stored in a single UTF-8 tab-separated values (TSV) file.
Using one file keeps attractions, operator assignments, waiting queues, and
visit histories together. Queue and history order are preserved.

New backups use `THEME_PARK_V2`. The program also reads `THEME_PARK_V1`.
Both versions store `RIDE`, `SHOW`, `QUEUE`, and `HISTORY` records.
Queue and history records identify their attraction by ID.

A V2 backup records whether a ride is closed for inspection, who is inspecting
it, and the latest completed inspection. A restored ride remains closed until
its inspection is finished. A V1 ride loads open and retains its saved outcome
when available.

Part 7 demonstrates restoring an inspection in progress, finishing it after
loading, reading a V1 backup, and recovering valid records from a damaged file.
The demonstration removes its temporary backup files when it finishes.

## Expected output

The program prints a `[PASS]` line for each successful check. The final demonstration reports six service events in both the shared attendance counter and the visit histories. The order of worker messages may vary between runs.