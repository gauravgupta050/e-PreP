package com.examprep.repository;
import com.examprep.model.ContentItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ContentItemRepository extends JpaRepository<ContentItem, Long> {
    List<ContentItem> findByFolderIdOrderByCreatedAtDesc(Long folderId);
}
