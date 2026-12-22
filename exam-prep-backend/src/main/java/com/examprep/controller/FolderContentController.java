package com.examprep.controller;

import com.examprep.dto.Dtos.*;
import com.examprep.exception.ApiException;
import com.examprep.model.*;
import com.examprep.repository.*;
import com.examprep.security.UserPrincipal;
import com.examprep.service.FileStorageService;
import com.examprep.service.SubscriptionService;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;


@RestController
@RequestMapping("/api")
public class FolderContentController {
    private final FolderRepository folderRepo;
    private final ContentItemRepository contentRepo;
    private final QuizQuestionRepository questionRepo;
    private final QuizAttemptRepository attemptRepo;
    private final SubscriptionService subService;
    private final FileStorageService storageService;

    public FolderContentController(FolderRepository folderRepo, ContentItemRepository contentRepo,
                                   QuizQuestionRepository questionRepo, QuizAttemptRepository attemptRepo,
                                   SubscriptionService subService, FileStorageService storageService) {
        this.folderRepo = folderRepo;
        this.contentRepo = contentRepo;
        this.questionRepo = questionRepo;
        this.attemptRepo = attemptRepo;
        this.subService = subService;
        this.storageService = storageService;
    }

    @GetMapping("/folders/{folderId}")
    @Transactional(readOnly = true)
    public FolderViewDto getFolder(@PathVariable Long folderId, @AuthenticationPrincipal UserPrincipal user) {
        Folder f = folderRepo.findById(folderId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Folder not found."));

        boolean subscribed = subService.isSubscribedToCourse(user.getId(), f.getCourse().getId(), user.getRole());

        List<BreadcrumbDto> crumbs = new ArrayList<>();
        Folder cursor = f;
        while (cursor != null) {
            crumbs.add(new BreadcrumbDto(cursor.getId(), cursor.getName()));
            cursor = cursor.getParent();
        }
        Collections.reverse(crumbs);

        List<FolderSummaryDto> subs = folderRepo.findByParentIdOrderByDisplayOrderAscIdAsc(folderId).stream()
                .map(sf -> new FolderSummaryDto(sf.getId(), sf.getName(), sf.getDescription(),
                        sf.getCourse().getId(), sf.getCourse().getCode(), folderId))
                .toList();

        List<ContentItemDto> items = contentRepo.findByFolderIdOrderByCreatedAtDesc(folderId).stream()
                .map(ci -> toDto(ci, user, subscribed))
                .toList();

        FolderSummaryDto summary = new FolderSummaryDto(f.getId(), f.getName(), f.getDescription(),
                f.getCourse().getId(), f.getCourse().getCode(), f.getParent() == null ? null : f.getParent().getId());
        return new FolderViewDto(summary, crumbs, subscribed, subs, items);
    }

    @GetMapping("/content/{id}")
    @Transactional(readOnly = true)
    public ContentItemDto getContent(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        ContentItem ci = contentRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found."));
        boolean sub = subService.isSubscribedToCourse(user.getId(), ci.getCourse().getId(), user.getRole());
        return toDto(ci, user, sub);
    }

    @GetMapping("/content/{id}/file")
    public ResponseEntity<Resource> streamFile(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal user) {
        ContentItem ci = contentRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found."));
        if (ci.getAccessLevel() == AccessLevel.SUBSCRIPTION &&
                !subService.isSubscribedToCourse(user.getId(), ci.getCourse().getId(), user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Purchase " + ci.getCourse().getName() + " to access this file.");
        }
        if (ci.getStoredFilename() == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No file attached to this item.");
        }
        Resource res = storageService.load(ci.getStoredFilename());
        MediaType mt = ci.getMimeType() == null ? MediaType.APPLICATION_OCTET_STREAM : MediaType.parseMediaType(ci.getMimeType());
        return ResponseEntity.ok()
                .contentType(mt)
                .cacheControl(CacheControl.noStore().cachePrivate())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + ci.getOriginalFilename() + "\"")
                .header("X-Content-Type-Options", "nosniff")
                .body(res);
    }

    private ContentItemDto toDto(ContentItem ci, UserPrincipal user, boolean subscribed) {
        boolean accessible = ci.getAccessLevel() == AccessLevel.FREE || subscribed;
        int qCount = questionRepo.countByContentItemId(ci.getId());
        AttemptSummaryDto latest = attemptRepo
                .findTopByUserIdAndContentItemIdOrderByAttemptedAtDesc(user.getId(), ci.getId())
                .map(a -> new AttemptSummaryDto(a.getId(), a.getTotalQuestions(), a.getCorrectCount(),
                        a.getTotalMarks(), a.getMaxMarks(), a.getAttemptedAt()))
                .orElse(null);

        return new ContentItemDto(ci.getId(), ci.getFolder().getId(), ci.getCourse().getId(),
                ci.getCourse().getCode(), ci.getCourse().getName(), ci.getTitle(), ci.getDescription(),
                ci.getContentType(), ci.getAccessLevel(), accessible, ci.getStoredFilename() != null,
                accessible ? ci.getVideoUrl() : null, ci.getDurationMinutes(), qCount, latest, ci.getCreatedAt());
    }
}
