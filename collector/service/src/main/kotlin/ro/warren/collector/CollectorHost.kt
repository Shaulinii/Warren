package ro.warren.collector

import ro.warren.model.ContentSink
import ro.warren.model.PlatformParser

/**
 * Ce îi dă aplicația serviciului de colectare. Clasa `Application` din `app` o implementează.
 *
 * Serviciul e pornit de sistem, nu de noi, deci nu îi putem da dependențele prin constructor.
 * Le ia de aici.
 */
interface CollectorHost {
    /** Parserele active, câte unul pe platformă. */
    val parsers: List<PlatformParser>

    /** Unde ajung postările citite. */
    val contentSink: ContentSink

    /** true → arborele fiecărui ecran citit apare în logcat, cu tag-ul [WarrenAccessibilityService.TAG_TREE]. */
    val dumpScreens: Boolean
}
