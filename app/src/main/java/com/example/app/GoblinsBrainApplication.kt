package com.example.app

import android.app.Application

open class GoblinsBrainApplication : Application() {
    open val container: AppContainer by lazy { AppContainer(this) }
}
