package com.mydoc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration",
        "management.health.db.enabled=false"
})
@AutoConfigureMockMvc(addFilters = false)
@Import(ApiResponseContractTest.FailingControllerConfig.class)
class ApiResponseContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void securityConfigIsScannedFromGatewayConfigPackage() throws Exception {
        Class<?> securityConfig = Class.forName("com.mydoc.gateway.config.SecurityConfig");
        assertThat(applicationContext.getBean(securityConfig)).isNotNull();
    }

    @Test
    void rootEndpointReturnsUnifiedSuccessResult() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data.service").value("my-doc-backend"))
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.service").doesNotExist());
    }

    @Test
    void thrownExceptionIsWrappedAsFailureResult() throws Exception {
        mockMvc.perform(get("/__test/failure"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(not(0)))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.data").value(nullValue()));
    }

    @Test
    void actuatorHealthKeepsSpringDefaultFormat() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.code").doesNotExist());
    }

    @Test
    void openApiDocumentKeepsFrameworkFormat() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.code").doesNotExist());
    }

    @Test
    void unknownPathKeepsFrameworkNotFoundFormat() throws Exception {
        mockMvc.perform(get("/__does_not_exist"))
                .andExpect(status().isNotFound());
    }

    @TestConfiguration
    static class FailingControllerConfig {

        @Bean
        FailingController failingController() {
            return new FailingController();
        }
    }

    @RestController
    static class FailingController {

        @GetMapping("/__test/failure")
        String fail() {
            throw new IllegalStateException("boom");
        }
    }
}
