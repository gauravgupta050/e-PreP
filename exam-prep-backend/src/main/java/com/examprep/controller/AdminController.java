package com.examprep.controller;

import com.examprep.dto.Dtos.*;
import com.examprep.exception.ApiException;
import com.examprep.model.*;
import com.examprep.repository.*;
import com.examprep.security.UserPrincipal;
import com.examprep.service.FileStorageService;
import com.examprep.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final FolderRepository folderRepo;
    private final CourseRepository courseRepo;
    private final ContentItemRepository contentRepo;
    private final UserRepository userRepo;
    private final FileStorageService storageService;
    private final QuizService quizService;

    public AdminController(FolderRepository folderRepo, CourseRepository courseRepo,
                           ContentItemRepository contentRepo, UserRepository userRepo,
                           FileStorageService storageService, QuizService quizService) {
        this.folderRepo = folderRepo;
        this.courseRepo = courseRepo;
        this.contentRepo = contentRepo;
        this.userRepo = userRepo;
        this.storageService = storageService;
        this.quizService = quizService;
    }

    @GetMapping("/folders")
    public List<FolderSummaryDto> allFolders() {
        return folderRepo.findByOrderByCourseIdAscDisplayOrderAscIdAsc().stream()
                .map(f -> new FolderSummaryDto(f.getId(), f.getName(), f.getDescription(),
                        f.getCourse().getId(), f.getCourse().getCode(),
                        f.getParent() == null ? null : f.getParent().getId()))
                .toList();
    }

    @PostMapping("/folders")
    public ResponseEntity<FolderSummaryDto> createFolder(@Valid @RequestBody CreateFolderRequest req) {
        Course course = courseRepo.findById(req.courseId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found."));
        Folder f = new Folder();
        f.setName(req.name().trim());
        f.setDescription(req.description());
        f.setCourse(course);
        if (req.parentId() != null) {
            Folder parent = folderRepo.findById(req.parentId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Parent folder not found."));
            f.setParent(parent);
        }
        f = folderRepo.save(f);
        return ResponseEntity.status(HttpStatus.CREATED).body(new FolderSummaryDto(
                f.getId(), f.getName(), f.getDescription(), course.getId(), course.getCode(),
                f.getParent() == null ? null : f.getParent().getId()));
    }

    @PostMapping(value = "/content", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadContent(
            @RequestParam Long folderId,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam ContentType contentType,
            @RequestParam AccessLevel accessLevel,
            @RequestParam(required = false) String videoUrl,
            @RequestParam(required = false) Integer durationMinutes,
            @RequestParam(required = false) MultipartFile file,
            @AuthenticationPrincipal UserPrincipal admin) {
        Folder folder = folderRepo.findById(folderId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Folder not found."));
        User uploader = userRepo.getReferenceById(admin.getId());

        ContentItem ci = new ContentItem();
        ci.setFolder(folder);
        ci.setCourse(folder.getCourse());
        ci.setTitle(title.trim());
        ci.setDescription(description);
        ci.setContentType(contentType);
        ci.setAccessLevel(accessLevel);
        ci.setVideoUrl(videoUrl);
        ci.setDurationMinutes(durationMinutes);
        ci.setUploadedBy(uploader);

        if (file != null && !file.isEmpty()) {
            FileStorageService.StoredFile sf = storageService.store(file);
            ci.setStoredFilename(sf.storedFilename());
            ci.setOriginalFilename(sf.originalFilename());
            ci.setMimeType(sf.mimeType());
            ci.setFileSizeBytes(sf.sizeBytes());
            ci.setSha256Checksum(sf.sha256());
        }
        ci = contentRepo.save(ci);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", ci.getId(), "title", ci.getTitle()));
    }

    @PostMapping("/content/{contentId}/questions")
    public ResponseEntity<Map<String, Object>> addQuestion(
            @PathVariable Long contentId,
            @Valid @RequestBody CreateQuestionRequest req) {
        QuizQuestion q = quizService.addQuestion(contentId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", q.getId(), "order", q.getQuestionOrder()));
    }

    @DeleteMapping("/content/{id}")
    public ResponseEntity<Void> deleteContent(@PathVariable Long id) {
        ContentItem ci = contentRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found."));
        storageService.deleteQuietly(ci.getStoredFilename());
        contentRepo.delete(ci);
        return ResponseEntity.noContent().build();
    }
}
