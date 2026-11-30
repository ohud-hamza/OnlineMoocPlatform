package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Discussion;

import java.util.List;

public interface DiscussionService {

    Discussion getDiscussionById(Long id);

    List<Discussion> getAllDiscussions();

    List<Discussion> getDiscussionsByCourse(Long courseId);

    List<Discussion> getDiscussionsByAuthor(Long authorId);

    Discussion createDiscussion(Discussion discussion);

    Discussion updateDiscussion(
            Long id,
            Discussion updatedDiscussion);

    void deleteDiscussion(Long id);
}
