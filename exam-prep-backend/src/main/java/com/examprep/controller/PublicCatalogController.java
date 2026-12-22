package com.examprep.controller;

import com.examprep.dto.Dtos.ExamCardDto;
import com.examprep.model.Folder;
import com.examprep.repository.FolderRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/public")
public class PublicCatalogController {
    private final FolderRepository folderRepository;

    public PublicCatalogController(FolderRepository folderRepository) {
        this.folderRepository = folderRepository;
    }

    @GetMapping("/exams")
    public List<ExamCardDto> examCards() {
        return folderRepository.findByParentIsNullOrderByDisplayOrderAscIdAsc().stream()
                .map(f -> new ExamCardDto(
                        f.getId(), f.getCourse().getId(), f.getCourse().getCode(),
                        f.getName(), f.getDescription(), f.getCourse().getPricePaise(), f.getCourse().getCurrency()))
                .toList();
    }
}
