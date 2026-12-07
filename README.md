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

1. **People** — Create staff and visitors, validate IDs, and sort visitors by age.
2. **Inspections** — Inspect rides and toilets and check how each facility behaves while closed.
3. **Waiting lines** — Serve visitors in arrival order using a FIFO queue.
4. **Visit history** — Record repeat visits, find visitors by ID, and sort history without changing the original service order.
5. **Operating cycles** — Apply ride and show operating rules, serve visitors up to capacity, and update visit histories.
6. **Park management** — Register attractions and report service events and distinct visitors.
7. **Backup and restore** — Save park data to a UTF-8 file, restore it, and report malformed records.
8. **Concurrent operation** — Run attractions in parallel and verify the shared attendance count against their visit histories.

## Backup format and design

Each park snapshot is saved in a single UTF-8 tab-separated values (TSV) file. I chose one file so the attractions, operator assignments, waiting queues, and visit histories can be restored together from one snapshot. The order of visitors in each queue and visit history is preserved.

The first line is `THEME_PARK_V1`. The remaining lines contain `RIDE`, `SHOW`, `QUEUE`, or `HISTORY` records. Each queue entry and visit record uses the attraction ID to identify where it belongs. If a record is malformed, the loader reports the line number and continues reading.

Part 7 creates a separate damaged copy to demonstrate recovery. The program removes the temporary files when the demonstration finishes.

## Expected output

The program prints a `[PASS]` line for each successful check. The final demonstration reports six service events in both the shared attendance counter and the visit histories. The order of worker messages may vary between runs.