package com.audition.integration;

import com.audition.common.exception.SystemException;
import com.audition.model.AuditionComment;
import com.audition.model.AuditionPost;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class AuditionIntegrationClient {


    private final transient RestTemplate restTemplate;
    private final transient String postsEndPoint;


    public AuditionIntegrationClient(final RestTemplate restTemplate,
        @Value("${external.api.posts}") final String postsEndPoint) {
        this.restTemplate = restTemplate;
        this.postsEndPoint = postsEndPoint;
    }

    public List<AuditionPost> getPosts() {
        //  Make RestTemplate call to get Posts
        final ResponseEntity<AuditionPost[]> responsePosts = restTemplate.getForEntity(postsEndPoint + "/posts",
            AuditionPost[].class);

        final AuditionPost[] postResults = responsePosts.getBody();

        //Null-Safe return
        if (postResults == null) {
            return Collections.emptyList();
        }
        return Arrays.asList(postResults);
    }


    public AuditionPost getPostById(final String id) {
        //  Get post by post ID call.
        final String postByIdUrl = postsEndPoint + "/posts/" + id;
        try {
            final ResponseEntity<AuditionPost> responsePostById = restTemplate.getForEntity(postByIdUrl,
                AuditionPost.class);
            return responsePostById.getBody();
        } catch (final HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new SystemException(
                    "Cannot find a Post with id " + id,
                    "Resource Not Found",
                    404, e
                );
            }

            throw new SystemException(
                "Error calling external API",
                "External API error: " + e.getMessage(),
                e.getStatusCode().value(),
                e
            );
        }
    }

    // GET comments for a post.
    public List<AuditionComment> getPostComments(final int postId) {
        final String url = postsEndPoint + "/posts/" + postId + "/comments";
        final ResponseEntity<AuditionComment[]> response =
            restTemplate.getForEntity(url, AuditionComment[].class);
        return Arrays.asList(Objects.requireNonNullElse(response.getBody(), new AuditionComment[0]));
    }

    //GET comments for a particular Post.
    public List<AuditionComment> getCommentsForPost(final int postId) {
        final String url = postsEndPoint + "/comments?postId=" + postId;
        final ResponseEntity<AuditionComment[]> response =
            restTemplate.getForEntity(url, AuditionComment[].class);
        return Arrays.asList(Objects.requireNonNullElse(response.getBody(), new AuditionComment[0]));
    }

}
