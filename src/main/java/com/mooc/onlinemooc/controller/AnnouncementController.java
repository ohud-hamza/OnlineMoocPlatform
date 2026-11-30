package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Announcement;
import com.mooc.onlinemooc.service.AnnouncementService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(
            AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    // Get all announcements
    @GetMapping
    public ResponseEntity<List<Announcement>> getAllAnnouncements() {
        return ResponseEntity.ok(
                announcementService.getAllAnnouncements());
    }

    // Get announcement by ID
    @GetMapping("/{id}")
    public ResponseEntity<Announcement> getAnnouncementById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                announcementService.getAnnouncementById(id));
    }

    // Get all announcements of a course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Announcement>> getAnnouncementsByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                announcementService.getAnnouncementsByCourse(
                        courseId));
    }

    // Get all global announcements (not tied to a course)
    @GetMapping("/global")
    public ResponseEntity<List<Announcement>> getGlobalAnnouncements() {
        return ResponseEntity.ok(
                announcementService.getGlobalAnnouncements());
    }

    // Get all announcements written by an author
    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<Announcement>> getAnnouncementsByAuthor(
            @PathVariable Long authorId) {
        return ResponseEntity.ok(
                announcementService.getAnnouncementsByAuthor(
                        authorId));
    }

    // Create an announcement
    @PostMapping
    public ResponseEntity<Announcement> createAnnouncement(
            @RequestBody Announcement announcement) {
        Announcement createdAnnouncement =
                announcementService.createAnnouncement(announcement);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdAnnouncement);
    }

    // Update an announcement
    @PutMapping("/{id}")
    public ResponseEntity<Announcement> updateAnnouncement(
            @PathVariable Long id,
            @RequestBody Announcement announcement) {
        return ResponseEntity.ok(
                announcementService.updateAnnouncement(
                        id, announcement));
    }

    // Publish an announcement
    @PutMapping("/{id}/publish")
    public ResponseEntity<Announcement> publishAnnouncement(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                announcementService.publishAnnouncement(id));
    }

    // Delete an announcement
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnnouncement(
            @PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.noContent().build();
    }
}
