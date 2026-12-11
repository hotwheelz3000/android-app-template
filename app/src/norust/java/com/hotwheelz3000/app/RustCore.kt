package com.hotwheelz3000.app

/** Used when the app is built without the Rust core (no rust/ folder). */
object RustCore {
    fun version(): String? = null
}
