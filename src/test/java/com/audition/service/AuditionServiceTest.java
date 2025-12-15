package com.audition.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.audition.integration.AuditionIntegrationClient;
import com.audition.model.AuditionComment;
import com.audition.model.AuditionPost;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@SuppressWarnings({
    "PMD.NonStaticFieldInTest",
    "PMD.SingularField",
    "PMD.FieldDeclarationsShouldBeAtStartOfClass"
})
@ExtendWith(MockitoExtension.class)
class AuditionServiceTest {

    @Mock
    private AuditionIntegrationClient integrationClient;

    @InjectMocks
    private AuditionService auditionService;

    private static final String TITLE = "Title";

    @Test
    void filtersPostsById() {
        final List<AuditionPost> posts = List.of(
            new AuditionPost(1, 1, "A", "B", null),
            new AuditionPost(2, 2, "C", "D", null)
        );

        when(integrationClient.getPosts()).thenReturn(posts);

        final List<AuditionPost> result = auditionService.getPosts(1);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getId());
    }

    @Test
    void returnsAllPostsWhenUserIdIsNull() {
        final List<AuditionPost> posts = List.of(
            new AuditionPost(1, 1, "A", "B", null),
            new AuditionPost(2, 2, "C", "D", null)
        );

        when(integrationClient.getPosts()).thenReturn(posts);

        final List<AuditionPost> result = auditionService.getPosts(null);

        assertEquals(2, result.size());
    }

    @Test
    void returnsPostById() {
        final AuditionPost post = new AuditionPost(1, 1, TITLE, "Body", null);

        when(integrationClient.getPostById("1")).thenReturn(post);

        final AuditionPost result = auditionService.getPostById("1");

        assertEquals(TITLE, result.getTitle());
        assertEquals(1, result.getId());
    }

    @Test
    void returnsCommentsForPost() {
        final List<AuditionComment> comments = List.of(
            new AuditionComment(1, 1, "Name", "Email", "Comment")
        );

        when(integrationClient.getCommentsForPost(1)).thenReturn(comments);

        final List<AuditionComment> result = auditionService.getCommentsForPost(1);

        assertEquals(1, result.size());
        assertEquals("Comment", result.get(0).getBody());
    }

    @Test
    void returnsPostComments() {
        final AuditionComment post = new AuditionComment(1, 1, TITLE, "Body", null);

        when(integrationClient.getPostComments(1)).thenReturn(Collections.singletonList(post));

        final List<AuditionComment> result = auditionService.getPostComments(1);

        assertEquals(TITLE, result.get(0).getName());
        assertEquals(1, result.get(0).getId());
    }
}
