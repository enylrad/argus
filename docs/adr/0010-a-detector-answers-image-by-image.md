# 0010. A detector answers image by image

Date: 2026-12-19 · Status: accepted

## Context

A detector turns what is seen over time into a reading. The approved design was a function from a flow of observations
to a flow of readings. Writing the spec of the live screen showed three problems: a reading came out without the time of
its image; a detector could lose, join or delay images without anybody noticing; and each one had to know about
coroutines to do something as simple as counting.

## Decision

A detector is an object with one function: it gets one observation and answers with one reading. The session creates a
new one each time the camera is turned on and calls it once for each image, in order. What it remembers is inside it.

Everything that a feature shows of its readings goes with the detector, in an `Insight`: its card, its overlays and its
measures. A measure says which number of the reading it is, so one that nobody calculates cannot be declared.

## Discarded alternatives

- **From a flow to a flow.** It can do more, and that is the problem: what it must not do is allowed.
- **A measure and its number apart**, joined by an identifier. A mistake in one of them would be a number that never
  arrives.
- **Reading with the type of each feature in `Feature<Reading>`.** The type would reach every list of features.

## Consequences

- A test is a list of observations and the readings that are expected, without coroutines or waits.
- A detector always has something to answer, also that it does not know.
- What takes longer than an image, such as the models of identity and age, does not fit here. They already had a
  contract of their own, because they need the pixels of the face, and phase 5 writes it.
