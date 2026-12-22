package com.examprep.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name = "content_items")
public class ContentItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "folder_id", nullable = false) private Folder folder;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "course_id", nullable = false) private Course course;
    @Column(nullable = false, length = 200) private String title;
    @Column(length = 1000) private String description;
    @Enumerated(EnumType.STRING) @Column(name = "content_type", nullable = false, length = 20) private ContentType contentType;
    @Enumerated(EnumType.STRING) @Column(name = "access_level", nullable = false, length = 20) private AccessLevel accessLevel;
    @Column(name = "stored_filename", length = 255) private String storedFilename;
    @Column(name = "original_filename", length = 255) private String originalFilename;
    @Column(name = "mime_type", length = 120) private String mimeType;
    @Column(name = "file_size_bytes", nullable = false) private long fileSizeBytes = 0L;
    @Column(name = "sha256_checksum", length = 64) private String sha256Checksum;
    @Column(name = "video_url", length = 500) private String videoUrl;
    @Column(name = "duration_minutes") private Integer durationMinutes;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "uploaded_by") private User uploadedBy;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public Folder getFolder() { return folder; }
    public void setFolder(Folder f) { this.folder = f; }
    public Course getCourse() { return course; }
    public void setCourse(Course c) { this.course = c; }
    public String getTitle() { return title; }
    public void setTitle(String t) { this.title = t; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public ContentType getContentType() { return contentType; }
    public void setContentType(ContentType t) { this.contentType = t; }
    public AccessLevel getAccessLevel() { return accessLevel; }
    public void setAccessLevel(AccessLevel a) { this.accessLevel = a; }
    public String getStoredFilename() { return storedFilename; }
    public void setStoredFilename(String s) { this.storedFilename = s; }
    public String getOriginalFilename() { return originalFilename; }
    public void setOriginalFilename(String o) { this.originalFilename = o; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String m) { this.mimeType = m; }
    public long getFileSizeBytes() { return fileSizeBytes; }
    public void setFileSizeBytes(long s) { this.fileSizeBytes = s; }
    public String getSha256Checksum() { return sha256Checksum; }
    public void setSha256Checksum(String c) { this.sha256Checksum = c; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String v) { this.videoUrl = v; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer m) { this.durationMinutes = m; }
    public User getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(User u) { this.uploadedBy = u; }
    public Instant getCreatedAt() { return createdAt; }
}
