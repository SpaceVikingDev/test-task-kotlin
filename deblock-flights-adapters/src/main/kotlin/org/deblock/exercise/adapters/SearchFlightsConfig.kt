package org.deblock.exercise.adapters

import org.deblock.exercise.adapters.shared.RequestId
import org.deblock.exercise.application.flight.ports.input.SearchFlightsPort
import org.deblock.exercise.application.flight.ports.output.RetrieveFlightsPort
import org.deblock.exercise.application.flight.usecase.SearchFlightsUseCase
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.task.SimpleAsyncTaskExecutor

@Configuration(proxyBeanMethods = false)
class SearchFlightsConfig {
    @Bean
    fun supplierExecutor() = SimpleAsyncTaskExecutor("supplier-").apply {
        setVirtualThreads(true)
        setTaskDecorator { task ->
            val id = RequestId.current
            if (id == null) task else Runnable { RequestId.withId(id, task::run) }
        }
    }

    @Bean
    fun searchFlights(suppliers: List<RetrieveFlightsPort>, supplierExecutor: SimpleAsyncTaskExecutor): SearchFlightsPort =
        SearchFlightsUseCase(suppliers = suppliers, executor = supplierExecutor)
}
