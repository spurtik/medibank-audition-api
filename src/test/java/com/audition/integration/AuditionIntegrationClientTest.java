package com.audition.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.audition.model.AuditionPost;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class AuditionIntegrationClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private AuditionIntegrationClient integrationClient;

    private static final String TITLE = "Title";


    @BeforeEach
    void setup() {
        integrationClient = new AuditionIntegrationClient(
            restTemplate,
            "http://example.com/posts"
        );
    }

    @Test
    void fetchPostsList() {
        final AuditionPost[] mockPostResponse = {
            new AuditionPost(1, 1, TITLE, "Body", null)
        };

        when(restTemplate.getForEntity(anyString(), eq(AuditionPost[].class)))
            .thenReturn(new ResponseEntity<>(mockPostResponse, HttpStatus.OK));

        final List<AuditionPost> responseResult = integrationClient.getPosts();

        assertEquals(1, responseResult.size());
        assertEquals(TITLE, responseResult.get(0).getTitle());
    }

    @Test
    void fetchPostsHandlesNullResponse() {
        when(restTemplate.getForEntity(anyString(), eq(AuditionPost[].class)))
            .thenReturn(new ResponseEntity<>(new AuditionPost[0], HttpStatus.OK));

        final List<AuditionPost> responseResult = integrationClient.getPosts();

        assertTrue(responseResult.isEmpty());
    }
}
