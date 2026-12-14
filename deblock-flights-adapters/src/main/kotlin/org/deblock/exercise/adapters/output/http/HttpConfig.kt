package org.deblock.exercise.adapters.output.http

import org.deblock.exercise.adapters.shared.RequestId
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.web.client.RestClient
import java.net.http.HttpClient

@Configuration(proxyBeanMethods = false)
class HttpConfig(private val properties: SupplierProperties) {
    @Bean
    fun crazyAirRestClient(builder: RestClient.Builder): RestClient =
        client(builder = builder, endpoint = properties.crazyAir)

    @Bean
    fun toughJetRestClient(builder: RestClient.Builder): RestClient =
        client(builder = builder, endpoint = properties.toughJet)

    private fun client(builder: RestClient.Builder, endpoint: SupplierProperties.Endpoint): RestClient {
        val client = HttpClient.newBuilder().connectTimeout(endpoint.connectTimeout).build()
        val factory = JdkClientHttpRequestFactory(client).apply { setReadTimeout(endpoint.readTimeout) }
        return builder.baseUrl(endpoint.url.toString())
            .requestFactory(factory)
            .requestInterceptor { request, body, execution ->
                RequestId.current?.let { request.headers.set(RequestId.HEADER, it) }
                execution.execute(request, body)
            }
            .build()
    }
}
