package org.ming

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

//@EnableScheduling
@ConfigurationPropertiesScan("org.ming.mwiter.api.common.prop")
@SpringBootApplication
class MwiterApplication


fun main(args: Array<String>) {
    runApplication<MwiterApplication>(*args)
}
