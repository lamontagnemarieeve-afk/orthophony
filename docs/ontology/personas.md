# Personas (`persona.*` — `Draft`)

Who OrthophonApp serves, and the value each person should get from an **offline-first Android app**. Use this to judge any feature: name the persona it helps and the value it adds.

> **Status `Draft`.** Only statements with an `SRC-*` key are evidence-based. Persona needs are product hypotheses to validate with families and a qualified *orthophoniste*. These are roles, not real people: no names, ages or case details.

## Summary

| Concept ID | French Term (`fr`) | Core question | Value |
| :--- | :--- | :--- | :--- |
| `persona.person_in_care` | Personne accompagnée (patient) | *« Est-ce qu'on me comprend, et est-ce que je comprends ? »* | Better quality of life through better communication |
| `persona.caregiver` | Proche aidant | *« Comment puis-je aider, et est-ce que ça avance ? »* | Knowing how to help and why, and seeing progress |
| `persona.speech_therapist` | Orthophoniste | *« Où en est la personne, en un coup d'œil ? »* | Current status and progress at a glance, with the evidence behind it |

The current clinical scope ([`README.md`](README.md#current-clinical-scope)) is children with Down syndrome, so today the person in care is usually a child and the caregiver a parent or close relative.

## Science-based: references for caregivers and *orthophonistes*

The work is meant to be entirely science-based, so both personas should be able to see **why** the app does what it does. A reference is useful when it is reachable from the thing it explains (an exercise, a routine card, a progress view), not only from a developer document.

| | `persona.caregiver` | `persona.speech_therapist` |
| :--- | :--- | :--- |
| Question | *« Pourquoi faire ça avec mon enfant ? »* | *« Sur quoi repose cette activité ? »* |
| What is useful | One or two plain French sentences: what the evidence supports and how it applies at home | Full citation and DOI or link, the target it supports, its status (`Draft` or `Clinically Verified`) and the limits of the evidence |

- **Today:** [`sources.md`](sources.md) holds the references, in English, and each exercise round carries its `sourceRefs` in code. The app shows none of them.
- **Offline:** citations and summaries can ship inside the app. Opening the full article needs a network and leaves the app, so it needs a STRIDE analysis first.
- **Honesty:** never present a `Draft` item as established. Check each citation and plain-language summary against the original before families or clinicians see it.

## 1. `persona.person_in_care`

**Why orthophonie:** to communicate better, and through that to live better. ASHA states that the overall objective of speech-language services is to optimize the ability to communicate and swallow, thereby improving quality of life ([`SRC-ASHA-SOP`](sources.md#src-asha-sop)). Progress therefore matters in daily activities and participation, not only on exercise scores ([`SRC-ICF`](sources.md#src-icf)). Swallowing is outside this app's scope.

**Value through the app today**
- Independent practice of vocabulary (*Lexique*), descriptive language (*Qui est-ce ?*) and short-term memory for words (*Mémoire verbale*, `Draft` until an *orthophoniste* reviews it), without a network or an account.
- Images, written words and spoken audio together ([`profile.visual_strength`](concepts.md#4-pediatric-down-syndrome-phenotypic-anchors-profile)).
- Short sessions with non-punitive feedback.

**Gaps**
- Only three of six pillars are available.
- *Mémoire verbale* needs a French voice on the device and does not open without one.
- In-app success does not by itself show better communication in daily life; that depends on the caregiver bridge below.

## 2. `persona.caregiver`

**Need:** know what to do in everyday life to help, and get a sense that the effort is leading somewhere. Caregiver-implemented language strategies are supported by evidence ([`SRC-ROBERTS-2011`](sources.md#src-roberts-2011)). The wish to *see* progress is a product hypothesis.

**Value through the app today**
- An optional routine card after a session: *Quand, Montrer et dire, Attendre, Répondre* ([`carryover-prompts.md`](carryover-prompts.md), scripts still `Draft`).
- The *Profil* screen: first-try success per pillar over recent rounds, and the total number of rounds.
- Session length can be adjusted in *Paramètres*.
- References: not yet available in the app.

**Gaps**
- No view of change over time. Each round already stores a timestamp, but the app does not display it.
- A card cannot be reopened later from a list.
- A percentage alone does not say what got better, or what to do next.
- No plain-language explanation of why an activity or routine card helps.

## 3. `persona.speech_therapist`

**Need:** see the current status and recent progress quickly, for example at the start of an appointment. This is a product hypothesis.

**Value through the app today**
- The *Profil* radar chart and pillar cards, read on the family's device.
- Data stays on the device; no account or server to manage.
- References: not yet available in the app.

**Gaps**
- No trend and no date of last practice.
- No breakdown by target, theme or step type; only the pillar is recorded.
- The percentage is descriptive, not a clinical measure: it mixes step types, difficulty levels and the voice prototype.
- No way to check, inside the app, the evidence behind an activity.
- No export or remote access. One installation holds one person's data.

## What offline-first means for all three

- **Gives:** practice anywhere, and no patient data leaving the device.
- **Costs:** the caregiver and *orthophoniste* see progress only on that device, and evaluation data is not backed up, so it is lost with the app or the device.
- Any export, sync or sharing feature crosses a trust boundary and needs a STRIDE analysis first ([`AGENTS.md`](../../AGENTS.md)).

## Candidate next steps (not committed)

1. Caregiver and *orthophoniste*: an offline references view, reached from each exercise and routine card, built from the existing `sourceRefs`.
2. Caregiver and *orthophoniste*: show progress over time and the last practice date, from data already stored.
3. Caregiver: a place to reread the routine cards for what was practised.
4. *Orthophoniste*: record the target with each round (no personal data) to allow a finer breakdown.
5. *Orthophoniste*: a local summary to share, only after a STRIDE analysis.

## Decisions

- The child may see the *Profil* screen, for now.

## Open questions

- What does an *orthophoniste* actually need to see in the first minute?
- Which sign of progress is meaningful to caregivers without being discouraging on a plateau?
- Which format makes a reference useful to a caregiver: a short summary, or a summary plus the citation?
- How should adults, or people in care without a caregiver, change these personas if the scope widens?
