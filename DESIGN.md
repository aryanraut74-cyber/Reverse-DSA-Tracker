# DSA Reverse Tracker — Design System & Architecture

## 1. Scope & Rules
- **Steps 1–6 only (Step 0 excluded everywhere):**
  - **Main Track (Steps 1, 2, 3, 5):** 83 questions
  - **Weekend Track (Step 6):** 21 questions across 8 ordered topics
  - **Optional Repair (Step 4):** 19 questions across 7 DP families (gated by 3 diagnostic questions)
  - **Total Questions:** 123
  - **Playlists:** 15 video series with per-lecture completion checklists (no `-1` / `+1` counters)
- **Spaced Repetition (Blank-Editor Recall):**
  - Solving Day 0 auto-schedules `+2d` (Gold) and `+2w` (Periwinkle) reviews.
  - Both `JAVA` and `CPP` blank-editor Notepad attempts are supported and saved under:
    `C:\DSA-Practice\<step>\LC<number>\{java|cpp}\Day{0|2|14}.{java|cpp}`

## 2. Matte Carbon-Obsidian Color Tokens
| Token | Hex | Usage |
|---|---|---|
| `--bg-canvas` | `#0a0a0c` | Main page canvas |
| `--bg-sidebar` | `#0e0e11` | Fixed 240px left sidebar & right drawers |
| `--bg-card` | `#121216` | Elevated cards, tables, panels |
| `--bg-elevated` | `#18181d` | Hover states, inputs, nested tiles |
| `--border-subtle` | `#23232a` | 1px hairline borders |
| `--text-primary` | `#f4f4f6` | Headings, primary values |
| `--text-secondary` | `#8e8e98` | Subtitles, metadata, labels |
| `--accent-violet` | `#8b5cf6` | Active nav, primary CTA (`Take Reminder`, `Save Note`, `Checklist Open`) |
| `--accent-mint` | `#2dd4bf` | Day 0 solved, checked lectures, Easy badges, progress bars, status dot |
| `--accent-gold` | `#eab308` | `+2d` reminders, Medium badges, warning/deferral callouts |
| `--accent-periwinkle` | `#60a5fa` | `+2w` reminders, Weekend Step 6 badges |
| `--accent-coral` | `#f43f5e` | Hard difficulty badges |

## 3. Layout & Shared Chrome
- **Left Sidebar (`240px` fixed):**
  - Brand: `DSA Reverse Tracker` / `Steps 1–6 · Step 0 Excluded`
  - Navigation links:
    1. `Main Track (1, 2, 3, 5)` (`83`) → `index.html`
    2. `Weekend Track (Step 6)` (`21`) → `step6.html`
    3. `Optional Repair (Step 4)` (`19`) → `step4.html`
    4. `Review Calendar` (`ON`) → `calendar.html`
    5. `All Questions` (`123`) → `all.html`
    6. `Playlists` (`15`) → `playlists.html`
    7. `Export JSON Backup` (`API`) → `/api/export/json`
- **Top Header:**
  - Page title + concise subtitle
  - Right-aligned status pill with mint dot: `<label> · Spring Boot + TiDB Cloud` on every page.

## 4. Reference Screens (`design-refs/`)
- `01-main-track.png` — Main Track (Steps 1, 2, 3, 5)
- `02-step6-weekend.png` — Weekend Track (Step 6)
- `03-step4-optional.png` — Optional Repair (Step 4)
- `04-calendar.png` — Spaced-Repetition Review Calendar
- `05-all-questions.png` — All Questions Master Filter Table (123)
- `06-playlists.png` — Playlists & Per-Lecture Checklist Drawer
