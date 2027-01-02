# 10. Layered Guess Who Portraits Composed from Part Pools

Date: 2027-01-01

## Status

Accepted

## Context

Each Guess Who (*Qui est-ce ?*) character was painted from one fixed vector drawable, which the app flags as
`DesignIssue.FIXED_STIMULI_NO_VARIABILITY`. The ontology principle
[`design.variability_interleaving`](../ontology/concepts.md) asks to vary surface features such as illustrations once
initial accuracy is established, and names memorising one picture instead of the concept as the anti-pattern. It cites
[`SRC-MAAS-2008`](../ontology/sources.md#src-maas-2008) (principles of motor learning in motor speech treatment) and
[`SRC-SODERSTROM-2015`](../ontology/sources.md#src-soderstrom-2015) (learning versus performance). Neither source tests
portrait variation in a game like this one. Clues, distractors and the SVO grammar depend on each character's traits,
so variation must not change them. The app is offline-first and adds no dependency for artwork.

## Decision

We will compose each portrait from vector layers stacked back to front (background, long hair back, shirt, face, hair
front, glasses, hat) and draw the variable parts from pools:

- Pools cover hair shape, glasses and hat, with three styles per part, counting the original artwork.
- One set of alternate looks is chosen per session, for the receptive, describe and voice modes.
- As in the lexicon exercise, alternate looks follow accuracy. A session starts with the familiar (original) looks.
  The whole board shows the alternate set only when the previous round was answered correctly on the first try and no
  step-down is active; otherwise it shows the familiar looks. Characters do not repeat within a session, so the previous
  round stands in for the lexicon's per-word history. This timing is a `Draft` engineering preset.
- Name, background colour, shirt colour, face, gender, hair colour, hair length (feminine long, masculine short) and
  whether the character wears glasses or a hat stay fixed per character.

The change is delivered in steps. The first splits the existing artwork into layers with no visible change; the pools
and their picker follow.

## Consequences

- **Positive:** A new style applies to every character with that trait, instead of redrawing the cast.
- **Positive:** A character stays recognisable within a session through name, colours and fixed traits.
- **Negative / Trade-offs:** Every style must align on the shared 96 x 96 viewport and be checked against the other
  layers.
- **Negative / Trade-offs:** A glasses or hat style is one drawable. A short hair style needs one drawable per hair
  colour, and a long one needs two per colour (back and front).
- **Negative / Trade-offs:** A child who rarely answers on the first try mostly sees the familiar looks.
- **Neutral:** Until the pools exist, portraits look as before and the design flag remains.
