package com.audition;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import com.audition.common.logging.AuditionLogger;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
    "spring.autoconfigure.exclude=org.springframework.boot.actuate.autoconfigure.security.servlet.ManagementWebSecurityAutoConfiguration"
})
@AutoConfigureMockMvc(addFilters = false)
@SuppressWarnings({
    "PMD.SignatureDeclareThrowsException",
    "PMD.JUnitTestContainsTooManyAsserts"
})
class AuditionApplicationTests {

    // Implement unit test.
    @MockBean
    @SuppressWarnings("PMD.UnusedPrivateField")
    private AuditionLogger auditionLogger;

    @Test
    void contextLoads() {
        assertDoesNotThrow(() -> {
        });
    }

}
