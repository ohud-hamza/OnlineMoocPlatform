package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Announcement;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.AnnouncementRepository;
import com.mooc.onlinemooc.service.AnnouncementService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    public AnnouncementServiceImpl(
            AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Announcement getAnnouncementById(Long id) {
        return announcementRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Announcement not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Announcement> getAnnouncementsByCourse(
            Long courseId) {
        return announcementRepository
                .findByCourseIdOrderByCreatedAtDesc(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Announcement> getGlobalAnnouncements() {
        return announcementRepository
                .findByCourseIsNullOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Announcement> getAnnouncementsByAuthor(
            Long authorId) {
        return announcementRepository.findByAuthorId(authorId);
    }

    @Override
    public Announcement createAnnouncement(Announcement announcement) {
        return announcementRepository.save(announcement);
    }

    @Override
    public Announcement updateAnnouncement(
            Long id,
            Announcement updatedAnnouncement) {
        Announcement existingAnnouncement =
                getAnnouncementById(id);

        existingAnnouncement.setTitle(
                updatedAnnouncement.getTitle());
        existingAnnouncement.setContent(
                updatedAnnouncement.getContent());

        return announcementRepository.save(existingAnnouncement);
    }

    @Override
    public Announcement publishAnnouncement(Long id) {
        Announcement existingAnnouncement =
                getAnnouncementById(id);

        if (existingAnnouncement.getPublishedAt() == null) {
            existingAnnouncement.setPublishedAt(LocalDateTime.now());
        }

        return announcementRepository.save(existingAnnouncement);
    }

    @Override
    public void deleteAnnouncement(Long id) {
        Announcement announcement = getAnnouncementById(id);
        announcementRepository.delete(announcement);
    }
}
