package com.rendreal.artifex;

import com.rendreal.artifex.api.TenantManagementApi;
import com.rendreal.artifex.invoker.ApiClient;
import com.rendreal.artifex.model.CreateDesignRequest;
import com.rendreal.artifex.model.Design;
import com.rendreal.artifex.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.core.SpringVersion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * One call through the generated client, built as a consumer should: one {@link ApiClient} on the consumer's
 * {@link RestTemplate}, configured once with a supplier of OAuth2 access tokens. The client is always compiled against
 * Spring 6.2; the tests run on Spring 6.2 by default and on Spring 7 with {@code -Pspring7}, so they check that the
 * released bytecode (headers, authentication, Jackson in both directions) works on both.
 */
class ApiClientSmokeTest {

    private static final String BASE_PATH = "https://360.example";

    /**
     * Guards the {@code spring7} property: if the Spring jars on the test classpath weren't swapped, the other test
     * would pass on the wrong Spring.
     */
    @Test
    void runsOnTheExpectedSpring() {
        assertThat(SpringVersion.getVersion()).isEqualTo(System.getProperty("expectedSpringVersion"));
    }

    @Test
    void createDesignRequestAndResponse() {
        final RestTemplate restTemplate = new RestTemplate();
        final MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        final ApiClient apiClient = new ApiClient(restTemplate);
        apiClient.setBasePath(BASE_PATH);
        apiClient.setBearerToken(() -> "token");

        server.expect(requestTo(BASE_PATH + "/api/tenants/tenant-1/designs"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer token"))
                .andExpect(jsonPath("$.product.productType").value("BUSINESS_CARDS"))
                .andExpect(jsonPath("$.metadata.orderId").value("order-1"))
                .andRespond(withSuccess("""
                        {"id": "design-1", "tenantId": "tenant-1", "createdAt": "2026-12-08T09:30:00Z"}
                        """, MediaType.APPLICATION_JSON));

        final CreateDesignRequest request = new CreateDesignRequest()
                .product(new Product().productType(Product.ProductTypeEnum.BUSINESS_CARDS))
                .metadata(new LinkedHashMap<>(Map.of("orderId", "order-1")));

        final Design design = new TenantManagementApi(apiClient).createDesign("tenant-1", request);

        server.verify();
        assertThat(design.getId()).isEqualTo("design-1");
        assertThat(design.getTenantId()).isEqualTo("tenant-1");
        assertThat(design.getCreatedAt()).isNotNull();
    }
}
