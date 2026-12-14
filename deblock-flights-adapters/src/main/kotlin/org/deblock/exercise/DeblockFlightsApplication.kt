package org.deblock.exercise

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication(proxyBeanMethods = false)
@ConfigurationPropertiesScan
class DeblockFlightsApplication

fun main(args: Array<String>) {
    runApplication<DeblockFlightsApplication>(*args)
}
