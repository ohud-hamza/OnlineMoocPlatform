package com.mooc.onlinemooc.service;

/**
 * Nags the students who still owe work. A reminder goes to every student who
 * holds a seat in the course of an assignment whose deadline falls inside the
 * window, and who has not handed that assignment in yet.
 */
public interface AssignmentReminderService {

    // The daily run, using the window from the configuration
    int sendDueSoonReminders();

    // A run over an explicit window, in hours, for anything else that wants
    // to reach the same students
    int sendDueSoonReminders(int withinHours);
}
