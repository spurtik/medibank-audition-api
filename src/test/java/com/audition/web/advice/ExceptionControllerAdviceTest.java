package com.audition.web.advice;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.audition.common.logging.AuditionLogger;
import com.audition.service.AuditionService;
import com.audition.web.AuditionController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuditionController.class)
@Import(ExceptionControllerAdvice.class)
@AutoConfigureMockMvc(addFilters = false)
@SuppressWarnings({
    "PMD.SignatureDeclareThrowsException",
    "PMD.JUnitTestContainsTooManyAsserts",
    "PMD.UnusedPrivateField"
})
class ExceptionControllerAdviceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuditionService auditionService;

    @MockBean
    private AuditionLogger auditionLogger;


    @Test
    void handlesRuntimeException() throws Exception {

        assertNotNull(mockMvc);

        when(auditionService.getPosts(null))
            .thenThrow(new RuntimeException("Unable to fetch Audition posts"));

        mockMvc.perform(get("/posts"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.detail").value("Unable to fetch Audition posts"))
            .andExpect(jsonPath("$.title").value("API Error Occurred"))
            .andExpect(jsonPath("$.status").value(500));
    }
}
