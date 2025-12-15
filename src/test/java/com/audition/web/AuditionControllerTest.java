package com.audition.web;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.audition.common.logging.AuditionLogger;
import com.audition.model.AuditionPost;
import com.audition.service.AuditionService;
import com.audition.web.advice.ExceptionControllerAdvice;
import java.util.List;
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
    "PMD.JUnitTestContainsTooManyAsserts"
})
class AuditionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuditionService auditionService;

    @MockBean
    @SuppressWarnings("PMD.UnusedPrivateField")
    private AuditionLogger auditionLogger;


    @Test
    void filtersPostsByUserId() throws Exception {

        assertNotNull(mockMvc);

        final List<AuditionPost> posts =
            List.of(new AuditionPost(2, 1, "Title", "Body", null));

        when(auditionService.getPosts(2)).thenReturn(posts);

        mockMvc.perform(get("/posts").param("userId", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].userId").value(2))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].title").value("Title"))
            .andExpect(jsonPath("$[0].body").value("Body"));
    }

    @Test
    void postsInvalidIdReturnsBadRequest() throws Exception {

        assertNotNull(mockMvc);

        mockMvc.perform(get("/posts/abc"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.detail", is("Post Id must be numeric value")));

    }


}
