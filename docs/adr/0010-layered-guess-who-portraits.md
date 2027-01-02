# 10. Layered Guess Who Portraits Composed from Part Pools

Date: 2027-01-01

## Status

Accepted

## Context

Each Guess Who (*Qui est-ce ?*) character was painted from one fixed vector drawable. A child can then learn one picture
("this drawing is Emma, who has glasses") instead of the concept the clue names, which the app flags as
`DesignIssue.FIXED_STIMULI_NO_VARIABILITY`. Clues, distractors and the SVO grammar depend on each character's traits,
so variation must not change them. The app is offline-first and adds no dependency for artwork.

## Decision

We will compose each portrait from vector layers stacked back to front (background, long hair back, shirt, face, hair
front, glasses, hat) and draw the variable parts from pools:

- Pools cover hair shape, glasses and hat, with three styles per part, counting the original artwork.
- Looks are chosen once per session, not per round, and apply to the receptive, describe and voice modes.
- Name, background colour, shirt colour, face, gender, hair colour, hair length (feminine long, masculine short) and
  whether the character wears glasses or a hat stay fixed per character.

The change is delivered in steps. The first splits the existing artwork into layers with no visible change; the pools
and their picker follow.

## Consequences

- **Positive:** A new style is one drawable that applies to every character with that trait, instead of a redrawn cast.
- **Positive:** A character stays recognisable within a session through name, colours and fixed traits.
- **Negative / Trade-offs:** Every style must align on the shared 96 x 96 viewport and be checked against the other
  layers. Hair needs one drawable per hair colour and shape.
- **Neutral:** Until the pools exist, portraits look as before and the design flag remains.
