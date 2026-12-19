package es.enylrad.argus.core.feature

import kotlin.jvm.JvmInline

/** The version of the app that is running, such as `0.1.0-dev`. The graph of each app provides its own. */
@JvmInline
value class AppVersion(val name: String)
