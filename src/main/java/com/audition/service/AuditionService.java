package com.audition.service;

import com.audition.integration.AuditionIntegrationClient;
import com.audition.model.AuditionComment;
import com.audition.model.AuditionPost;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AuditionService {


    private final transient AuditionIntegrationClient auditionIntegrationClient;

    public AuditionService(final AuditionIntegrationClient auditionIntegrationClient) {
        this.auditionIntegrationClient = auditionIntegrationClient;
    }

    public List<AuditionPost> getPosts(final Integer userId) {
        final List<AuditionPost> posts = auditionIntegrationClient.getPosts();
        if (userId == null) {
            return posts;
        }

        return posts.stream().filter(
            post -> userId.equals(post.getUserId())).toList();
    }

    public AuditionPost getPostById(final String postId) {

        return auditionIntegrationClient.getPostById(postId);
    }

    // Return ONLY comments for a post
    public List<AuditionComment> getCommentsForPost(final int postId) {
        return auditionIntegrationClient.getCommentsForPost(postId);
    }

    // Return post + embedded comments
    public List<AuditionComment> getPostComments(final int postId) {
        return auditionIntegrationClient.getPostComments(postId);
    }
}
