# 0001. The phone and the panel are one project

Date: 2026-12-18 · Status: accepted

## Context

Argus starts on Android and an iPhone may come later. Its owner also wants to see everything on a large screen while
testing: the same image, the same lines and the charts. Compose Multiplatform is
[stable on Android, iOS and the desktop, and in beta on the web](https://kotlinlang.org/docs/multiplatform/supported-platforms.html).

## Decision

One Kotlin Multiplatform project with Compose. The phone and a Windows program are made from the same features. Every
shared module compiles for Android, the JVM and iOS from the first day, although the app for iOS comes later.

## Discarded alternatives

- **Only Android, and a panel apart.** The lines, the cards, the messages and the logic that repeats a recording would
  be written twice, and the two would stop agreeing.
- **A panel in the browser.** Compose for the web is in beta, and a page cannot listen to the phone: it needs a server.
- **iOS when its turn comes.** By then Android would be everywhere in the shared code.

## Consequences

- The logic is tested on the JVM, without a phone or an emulator.
- What belongs to a platform sits behind an interface, with one implementation in each.
- Windows checks that the code for iOS compiles. Building its app and running its tests needs a Mac.
- The panel is a program to install, not a link to open.
