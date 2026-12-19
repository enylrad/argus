# 0007. Metro joins the pieces

Date: 2026-12-18 · Status: superseded by 0008

## Context

Each feature builds its own parts and needs some from the core. If one is missing, it has to be known when compiling, on
Android, on the JVM and on iOS.

## Decision

[Metro](https://zacsweers.github.io/metro/latest/), a compiler plugin that writes the code that joins the pieces.
[A dependency that is missing is an error](https://zacsweers.github.io/metro/latest/validation-and-error-reporting/) of
the compilation.

## Discarded alternatives

- **Koin.** It joins the pieces when the app runs. Its
  [compiler plugin](https://insert-koin.io/docs/intro/koin-compiler-plugin) finds what is missing when compiling, but it
  is checked with Kotlin up to 2.4.20, and Argus starts with 2.5.0.
- **Hilt.** Only for Android.
- **By hand.** One object with everything grows with each feature, and whoever receives it can use anything.

## Consequences

- Each version of Metro [works with some versions of Kotlin](https://zacsweers.github.io/metro/latest/compatibility/):
  2.5.0 needs Metro 1.6.0. Kotlin is not raised until Metro supports the new one.
- Each class receives only what it uses, so a test builds it without Metro.
- Leaving Metro would mean rewriting how the pieces are joined, not the pieces.
