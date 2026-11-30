package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Discussion;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.DiscussionRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.DiscussionService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DiscussionServiceImpl implements DiscussionService {

    private final DiscussionRepository discussionRepository;
    private final AuditLogService auditLogService;

    public DiscussionServiceImpl(
            DiscussionRepository discussionRepository,
            AuditLogService auditLogService) {
        this.discussionRepository = discussionRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public Discussion getDiscussionById(Long id) {
        return discussionRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Discussion not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Discussion> getAllDiscussions() {
        return discussionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Discussion> getDiscussionsByCourse(Long courseId) {
        return discussionRepository
                .findByCourseIdOrderByCreatedAtDesc(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Discussion> getDiscussionsByAuthor(Long authorId) {
        return discussionRepository.findByAuthorId(authorId);
    }

    @Override
    public Discussion createDiscussion(Discussion discussion) {
        Discussion savedDiscussion =
                discussionRepository.save(discussion);

        auditLogService.record(
                "DISCUSSION_CREATED",
                "Discussion",
                savedDiscussion.getId(),
                "course=" + savedDiscussion.getCourse().getId()
                        + ", author="
                        + savedDiscussion.getAuthor().getId()
                        + ", title=" + savedDiscussion.getTitle());

        return savedDiscussion;
    }

    @Override
    public Discussion updateDiscussion(
            Long id,
            Discussion updatedDiscussion) {
        Discussion existingDiscussion = getDiscussionById(id);

        existingDiscussion.setTitle(updatedDiscussion.getTitle());
        existingDiscussion.setContent(
                updatedDiscussion.getContent());

        Discussion savedDiscussion =
                discussionRepository.save(existingDiscussion);

        auditLogService.record(
                "DISCUSSION_UPDATED",
                "Discussion",
                savedDiscussion.getId(),
                "course=" + savedDiscussion.getCourse().getId()
                        + ", author="
                        + savedDiscussion.getAuthor().getId()
                        + ", title=" + savedDiscussion.getTitle());

        return savedDiscussion;
    }

    @Override
    public void deleteDiscussion(Long id) {
        Discussion discussion = getDiscussionById(id);

        String details = "course=" + discussion.getCourse().getId()
                + ", author="
                + discussion.getAuthor().getId()
                + ", title=" + discussion.getTitle();

        discussionRepository.delete(discussion);

        auditLogService.record(
                "DISCUSSION_DELETED",
                "Discussion",
                id,
                details);
    }
}
