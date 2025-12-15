package com.audition.web;

import com.audition.model.AuditionComment;
import com.audition.model.AuditionPost;
import com.audition.service.AuditionService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuditionController {


    private final transient AuditionService auditionService;

    public AuditionController(final AuditionService auditionService) {
        this.auditionService = auditionService;
    }

    //  Add a query param that allows data filtering. filter by userId.
    @RequestMapping(value = "/posts", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody List<AuditionPost> getPosts(@RequestParam(required = false) final Integer userId) {
        // Logic that filters response data based on the query param
        //If no filter provided return everything
        return auditionService.getPosts(userId);
    }

    @RequestMapping(value = "/posts/{id}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody AuditionPost getPostsById(@PathVariable("id") final String postId) {
        // Input validation
        if (!postId.matches("\\d+")) {
            throw new IllegalArgumentException("Post Id must be numeric value");
        }
        return auditionService.getPostById(postId);
    }

    // Additional methods to return comments for each post.

    @RequestMapping(value = "/posts/comments", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public List<AuditionComment> getCommentsForPost(@RequestParam final int postId) {
        return auditionService.getCommentsForPost(postId);
    }

    @RequestMapping(value = "/posts/{postId}/comments", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public List<AuditionComment> getPostComments(@PathVariable final int postId) {
        return auditionService.getPostComments(postId);
    }


}
