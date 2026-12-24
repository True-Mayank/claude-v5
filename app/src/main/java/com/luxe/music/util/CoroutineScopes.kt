package com.luxe.music.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asExecutor
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CoroutineScopes @Inject constructor() {
    val ioScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    val mainScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    val ioDispatcher = Dispatchers.IO
}