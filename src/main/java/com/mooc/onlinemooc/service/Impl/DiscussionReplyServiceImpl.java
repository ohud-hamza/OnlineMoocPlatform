package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.DiscussionReply;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.DiscussionReplyRepository;
import com.mooc.onlinemooc.service.DiscussionReplyService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DiscussionReplyServiceImpl
        implements DiscussionReplyService {

    private final DiscussionReplyRepository discussionReplyRepository;

    public DiscussionReplyServiceImpl(
            DiscussionReplyRepository discussionReplyRepository) {
        this.discussionReplyRepository = discussionReplyRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DiscussionReply getReplyById(Long id) {
        return discussionReplyRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Discussion reply not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiscussionReply> getAllReplies() {
        return discussionReplyRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiscussionReply> getRepliesByDiscussion(
            Long discussionId) {
        return discussionReplyRepository
                .findByDiscussionIdOrderByCreatedAtAsc(discussionId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiscussionReply> getRepliesByAuthor(Long authorId) {
        return discussionReplyRepository.findByAuthorId(authorId);
    }

    @Override
    public DiscussionReply createReply(DiscussionReply reply) {
        return discussionReplyRepository.save(reply);
    }

    @Override
    public DiscussionReply updateReply(
            Long id,
            DiscussionReply updatedReply) {
        DiscussionReply existingReply = getReplyById(id);

        existingReply.setContent(updatedReply.getContent());

        return discussionReplyRepository.save(existingReply);
    }

    @Override
    public void deleteReply(Long id) {
        DiscussionReply reply = getReplyById(id);
        discussionReplyRepository.delete(reply);
    }
}
