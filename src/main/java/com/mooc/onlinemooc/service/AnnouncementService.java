package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Announcement;

import java.util.List;

public interface AnnouncementService {

    Announcement getAnnouncementById(Long id);

    List<Announcement> getAllAnnouncements();

    List<Announcement> getAnnouncementsByCourse(Long courseId);

    List<Announcement> getGlobalAnnouncements();

    List<Announcement> getAnnouncementsByAuthor(Long authorId);

    Announcement createAnnouncement(Announcement announcement);

    Announcement updateAnnouncement(
            Long id,
            Announcement updatedAnnouncement);

    Announcement publishAnnouncement(Long id);

    void deleteAnnouncement(Long id);
}
