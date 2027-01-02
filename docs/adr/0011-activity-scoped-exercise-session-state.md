# 11. Exercise Session State Held in an Activity-Scoped ViewModel

Date: 2027-01-01

## Status

Accepted

## Context

The Exercises screen held its sessions in Compose `remember`. Rotation, dark mode, font scale and window resizing
recreate the activity, and crossing a width breakpoint moves the screen to another branch of the navigation shell.
Either one discarded the person's progress (`persona.person_in_care`). Looks picked once per session
([ADR 0010](0010-layered-guess-who-portraits.md)) would also have changed in the middle of a session.

A voice session contains what the person said, so how long it lives matters. The app persists no session data.

## Decision

We will hold the Exercises sub-route, the selected lexicon theme and the three Guess Who sessions as immutable state in
`ExercisesViewModel`, scoped to `MainActivity` and passed down as a parameter
([ADR 0007](0007-manual-composition-root.md)).

- Configuration changes and width changes keep the state. We will not use manifest `configChanges` for this.
- Leaving the Exercises tab discards it.
- Returning to the Guess Who mode picker discards the Guess Who sessions, which cannot be resumed from there.
- Nothing is persisted and `SavedStateHandle` is not used. After process death the Exercises tab opens at its overview.

Lexicon and Memory Span sessions will move in a later change.

## Consequences

- **Positive:** Progress, and the looks of a session, survive rotation, theme and font changes, and resizing.
- **Positive:** No new dependency: `ViewModel` and `viewModels()` arrive through `activity-compose`.
- **Negative / Trade-offs:** The last voice transcript of each round now outlives the screen, in memory only, until the
  user returns to the mode picker or leaves the tab, or the process ends.
- **Negative / Trade-offs:** The screen fading out on a tab change already shows the overview.
- **Negative / Trade-offs:** Until Lexicon and Memory Span move, a configuration or width change keeps their screen open
  but starts a new session.
- **Neutral:** The speech recognizer is still recreated with the screen, so listening stops and its debug data clears.
