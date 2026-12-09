package com.devconnect.DevConnect.model;

/**
 * Lifecycle state of a project. Stored as a string in the "projects" table.
 */
public enum ProjectStatus {
    PLANNED,
    IN_PROGRESS,
    COMPLETED,
    ON_HOLD
}
