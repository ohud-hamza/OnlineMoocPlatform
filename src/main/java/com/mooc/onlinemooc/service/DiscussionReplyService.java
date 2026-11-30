package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.DiscussionReply;

import java.util.List;

public interface DiscussionReplyService {

    DiscussionReply getReplyById(Long id);

    List<DiscussionReply> getAllReplies();

    List<DiscussionReply> getRepliesByDiscussion(Long discussionId);

    List<DiscussionReply> getRepliesByAuthor(Long authorId);

    DiscussionReply createReply(DiscussionReply reply);

    DiscussionReply updateReply(
            Long id,
            DiscussionReply updatedReply);

    void deleteReply(Long id);
}
