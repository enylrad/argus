# 0008. Koin joins the pieces

Date: 2026-12-19 · Status: accepted

## Context

[ADR 0007](0007-metro-joins-the-pieces.md) chose Metro, and left Koin out because its compiler plugin was not checked
with Kotlin 2.5.0. [Version 1.3.0-Beta1](https://github.com/InsertKoinIO/koin-compiler-plugin/releases/tag/1.3.0-Beta1),
of 2026-12-08, is. What has to be true does not change: a piece that is missing is known when compiling.

Koin is preferred for three reasons:

- The owner already uses it in other projects: one way of doing it, already known.
- It comes with what Argus may need later, for [Compose, its view models and Navigation
  3](https://insert-koin.io/docs/reference/koin-compose/compose).
- More people work on it: [174](https://github.com/InsertKoinIO/koin/graphs/contributors) since 2017, and
  [77](https://github.com/ZacSweers/metro/graphs/contributors) on Metro since 2024.

## Decision

Koin, with its [compiler plugin](https://insert-koin.io/docs/intro/koin-compiler-plugin) and its annotations. It joins
the pieces when the app starts, and the plugin [looks at the whole
graph](https://insert-koin.io/docs/reference/koin-compiler/compile-safety) when each app is compiled.

## Discarded alternatives

- **Staying with Metro.** It works and nothing in it failed, but it has none of the three advantages above.
- **Koin without its plugin.** It is stable and does not depend on the version of Kotlin, but what is missing is found
  by a test or by whoever opens the app, and each feature would be named in the code besides its line in Gradle.
- **Hilt.** Only for Android.
- **By hand.** One object with everything grows with each feature, and whoever receives it can use anything.

## Consequences

- The plugin is a beta, and younger than Metro: it started in February of 2026 and 11 people have worked on it. Kotlin
  is not raised until the plugin supports the new one, as with Metro.
- The Android plugin is not raised to 9.5.1: its R8 [fails on the code that Koin
  generates](https://github.com/InsertKoinIO/koin-compiler-plugin/issues/153).
- A feature announces itself with four annotations instead of one, and Koin leaves out one that lacks any of them
  without a word. A test in `quality/` refuses it.
- Koin can be asked for anything from anywhere. Another test lets the features and the core use only its annotations, so
  each class still receives what it uses, and a test builds it without Koin.
- An iOS framework that exports several modules [does not link
  yet](https://github.com/InsertKoinIO/koin-compiler-plugin/issues/149). It has to be looked at before there is an app
  for the iPhone.
- Leaving Koin would mean rewriting how the pieces are joined, not the pieces, as leaving Metro did.
