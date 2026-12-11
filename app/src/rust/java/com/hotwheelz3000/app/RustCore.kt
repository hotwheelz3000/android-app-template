package com.hotwheelz3000.app

import com.hotwheelz3000.core.coreVersion

/** Used when the app is built with the Rust core (rust/). */
object RustCore {
    fun version(): String? = coreVersion()
}
