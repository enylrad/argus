# 0003. Features are modules joined by one line

Date: 2026-12-18 · Status: accepted

## Context

Argus is for trying things: pieces will be added, changed and thrown away for a long time, mostly by AI assistants in
short sessions. Touching one must not require understanding the others. Nearly forty measures are already planned.

## Decision

- Each feature is a module with a manifest, `Feature`, that says everything it brings. `shared` lists them, one line
  each.
- A feature sees another only through its `contract/`.
- A measure is declared once, with its name, its unit and its range. The list, the charts, the recordings and the CSV
  come from that declaration.
- The core closes at the end of phase 3: then it only changes in `core/*` branches, with an ADR if its interface does.

## Discarded alternatives

- **One module with folders.** Only discipline stops a file from reaching inside another folder.
- **Layers for the whole app** (screens, rules, data). Every feature would touch all of them, and none could be removed.
- **A screen and a format for each measure.** Each new number would be work in five places.

## Consequences

- Removing a feature is deleting its module and its line.
- Something the manifest cannot say is a change of the core, discussed before it is written.
- There are more Gradle modules than one person strictly needs. `build-logic` keeps each of them short.
- The rules between modules are tests in `quality/`, because Gradle alone does not know them all.
