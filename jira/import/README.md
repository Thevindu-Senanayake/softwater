# Jira CSV import: the 63 tasks not yet in Jira

Generated 2026-11-17 from `jira/tasks/*.md` and `jira/plan.csv` (PLAN-3) after the review pass (G-85..G-87).
SW-99..SW-174 (76 tasks) are already in Jira, so 76 + 63 = 139, every task of `specs/task-dag.csv`.

## Files

| File | Rows | Use |
|---|---|---|
| ~~`sw-tasks-pilot-2.csv`~~ | BILL-25, CUST-11 | imported 2026-11-18 as SW-175, SW-176 and verified; file removed |
| `sw-tasks-batch2-58.csv` | 58 | import this one now |
| (no CSV) | BILL-13, BILL-28, TM-02 | their briefs contain a backslash, which Jira's CSV wiki import can't keep. Claude creates them over the API |

Pilot findings, already handled: (1) the importer divides Original Estimate by 60, so batch 2 carries the value x60 and Claude checks it after import; (2) a backslash inside code shows up as the literal text `&#92;`, so tasks with a backslash go through the API.

Every Description holds the full brief, converted to Jira wiki markup with no text dropped or shortened. The converter checks each one: the plain text of the wiki equals the plain text of the brief. The Description has the header (task id, tier, sprint, projected due, estimate, blocked-by/blocks ids, spec sections, contracts, schema files) followed by the whole brief: Goal, Read first, Preconditions, Files, Behaviour, Interfaces, Acceptance, Tests, Out of scope, Assumptions, Rules for the implementer, Subtasks table. The longest one is 13,234 characters; Jira's limit is 32,767.

All 63 are tier 2 (post-RC projection), so each carries the labels `tier-2-post-rc` and `projected`, plus `task-<id>`, which is used to find the issue keys after the import.

## Columns and mapping

| CSV column | Map to Jira field | Values |
|---|---|---|
| Summary | Summary | `<ID>: <summary>` |
| Issue Type | Issue Type | `Task` |
| Description | Description | Jira wiki markup |
| Parent | Parent | epic key SW-2..SW-10 |
| Labels (7 columns, same header) | Labels (map every one) | e.g. `v2-rewrite`, module, `tier-2-post-rc`, `projected`, `task-pi-20` |
| Due date | Due date | `yyyy-MM-dd` (projected finish) |
| Sprint | Sprint | sprint **id**: S9=11, S10=12, S11=13, S12=14, S13=15, S14=16, S15=17, S16=18, S17=19 (board 3) |
| Original Estimate | Original Estimate | days x 28800 x 60 (compensates the importer's /60; 1 d shows as 1d in Jira) |

## Steps

1. In Jira: Filters > View all work items (issue search) > `•••` > Import work items from CSV. Admins can also use Settings > System > External system import > CSV.
2. Choose `sw-tasks-pilot-2.csv`. Settings: encoding UTF-8, delimiter `,`, date format `yyyy-MM-dd`, project Softwater - ERP (SW).
3. Map the fields as in the table above, including all seven Labels columns. Do not let the importer create new values for Issue Type, Sprint or Parent.
4. Run it. Then open the two issues and check:
   - headings, tables, bullet lists and the `{noformat}` rules block render;
   - code spans show `{orgId}`, `*IT`, `'\n'` and `--tests` literally, with no stray backslashes;
   - the parent epic (BILL-25: SW-7; CUST-11: SW-5), sprint and due date (BILL-25: S14, 2027-02-16; CUST-11: S10, 2027-01-19) and labels are set.
5. Batch 2: import `sw-tasks-batch2-58.csv` the same way (load the saved `BulkCreate-configuration-*.txt`, check the Labels row maps to Labels, untick "Map field value"). Expect 58 created.

## After the import (done by Claude over the API, not by CSV)

- Read the new keys with JQL `project = SW AND labels = task-<id>`, then add them to `jira/keys.csv`.
- Create the 281 subtasks under their tasks. This is a second CSV with Parent set to the real task keys, so it can only be built after this import.
- Create the "Blocks" links for every `depends_on` edge, plus the subtask link "T0-SPIKE-C blocks PI-01.2".
- Refresh the 20 stale descriptions of issues already pushed: V1-01, V1-02, T0-SPIKE-D, T0-SPIKE-E, PI-01, PI-02, T0-SPIKE-C, PI-03, TF-1, BILL-01, INV-1, PI-04, CUST-1, PI-06, TM-01, PI-07, TM-00, PI-11, LG-3, PI-13.
- Done: the old SW-11..SW-98 were deleted (checked 2026-11-19: no issue between SW-10 and SW-99; project SW holds 430 issues = 10 epics + 139 tasks + 281 subtasks).

## Regenerating

Run these from the session scratchpad `jira/` folder:

```
node gen.js                       # payloads from the briefs
node mkcsv.js <out.csv> [IDs...]  # convert + self-check (no IDs = all remaining)
node verifycsv.js <out.csv>       # independent parse and field check
```

## Step 3 (2026-11-18): subtasks

All 139 tasks are in Jira (keys in `jira/keys.csv`) and the 519 Blocks links between tasks are created and verified (none missing, none extra).

The importer accepts at most 250 rows per CSV, so the 281 subtasks are split into two files. No task's subtasks are split across them:

| File | Rows | Parent tasks |
|---|---|---|
| `sw-subtasks-part1.csv` | 143 | 52 |
| `sw-subtasks-part2.csv` | 138 | 46 |

Import part 1, then part 2, the same way as the tasks (the same saved configuration works for both):

| CSV column | Map to Jira field |
|---|---|
| Summary | Summary (`PI-01.1: ...`) |
| Issue Type | Issue Type (`Subtask`) |
| Description | Description (wiki: order, parent, acceptance check) |
| Parent | Parent (the real task key, e.g. SW-109) |
| Labels (8 columns) | Labels, map every one (`task-<id>`, `subtask-<id>-<n>`, tier labels) |
| Due date | Due date (`yyyy-MM-dd`, the parent's due date) |
| Original Estimate | Original Estimate (value x60, same importer quirk as batch 2) |

There is no Sprint column: Jira puts a subtask in its parent's sprint automatically. Expect 143 then 138 created (281 in total), 0 errors. After the import Claude checks every subtask and adds the one subtask link, T0-SPIKE-C blocks PI-01.2.

## Status (2026-11-18)

- 281 subtasks imported (SW-296 onward) and checked field by field: 0 mismatches. Key map: `jira/subtask-keys.csv`.
- Link T0-SPIKE-C (SW-103) blocks PI-01.2 (SW-303) created and read back.
- The 21 stale descriptions (the 20 listed above plus PI-10) were rewritten from the current briefs.
- Final check of all 139 tasks against the briefs: key, summary, type, parent epic, sprint, due date, labels and description text all match. CUST-19 (SW-293) had lost an underscore in the wiki import (a code span followed by a letter: `` `user_id`s ``) and was rewritten in markdown.
- Estimates follow one rule, so no day is counted twice: a task with subtasks has no estimate of its own and its subtasks carry the days (Jira's Σ Original Estimate on the task adds them up); a task without subtasks carries its own estimate. Checked in Jira: 98 tasks with subtasks have none of their own, and the 41 without subtasks each equal `estimate_days` of their brief.
- v1 coverage re-audit (G-88): v1 `POST /:orgId/expense` is now a recorded decision (spec 04 D-BIL-13), `reset-previous-bill-due-amount` is labelled DECIDED (D-BIL-05), and the migration skips expense rows without a matching voucher with `ERROR EXPENSE_VOUCHER_MISSING` (spec 07 A-MIG-21). TM-06B (SW-266) description rewritten from the brief and read back.
- Read-back (2026-11-19): all 281 subtasks match their briefs in description text, parent and sprint (each in its parent task's sprint); the 10 epics match `jira/epics.yml` (summary, due) and their tier-1/tier-2 task lists equal `jira/plan.csv`, covering all 139 tasks. Both checkers were negative-tested with planted errors.
