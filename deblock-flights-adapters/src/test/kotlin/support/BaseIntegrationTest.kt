package support

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.okJson
import com.github.tomakehurst.wiremock.client.WireMock.post
import com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig
import org.junit.jupiter.api.BeforeEach
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.context.TestConstructor

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = ["management.server.port=0"])
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
abstract class BaseIntegrationTest {
    protected val search = "/flights?origin=LHR&destination=AMS&departureDate=2030-06-01" +
        "&returnDate=2030-06-05&numberOfPassengers=2"

    @BeforeEach
    fun resetSuppliers() = suppliers.resetAll()

    protected fun fixture(name: String): String = requireNotNull(javaClass.getResource("/$name.json")).readText()

    protected fun stubFlights(name: String, body: String = fixture(name)) {
        suppliers.stubFor(post("/$name").willReturn(okJson(body)))
    }

    companion object {
        val suppliers = WireMockServer(wireMockConfig().dynamicPort()).apply { start() }

        @JvmStatic
        @DynamicPropertySource
        fun supplierUrls(registry: DynamicPropertyRegistry) {
            registry.add("suppliers.crazy-air.url") { suppliers.baseUrl() + "/crazy-air" }
            registry.add("suppliers.tough-jet.url") { suppliers.baseUrl() + "/tough-jet" }
        }
    }
}
