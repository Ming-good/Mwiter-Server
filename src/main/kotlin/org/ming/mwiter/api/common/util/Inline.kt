package org.ming.mwiter.api.common.util

import mu.KotlinLogging

inline fun <reified T> T.log() = KotlinLogging.logger(T::class.java.simpleName)
