package org.ming.mwiter.api.common.util

import org.springframework.data.redis.core.RedisOperations
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.core.SessionCallback


inline fun <T> RedisTemplate<String, String>.executeTransaction(
    crossinline process: (RedisOperations<String, String>) -> Unit
): List<Any>? {
    return this.execute(object: SessionCallback<List<Any>> {
        override fun <K : Any?, V : Any?> execute(operations: RedisOperations<K?, V?>): List<Any>? {
            val ops = operations as RedisOperations<String, String>
            ops.multi()
            process(ops)
            return ops.exec()
        }
    })
}