package com.examprep.repository;
import com.examprep.model.Folder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface FolderRepository extends JpaRepository<Folder, Long> {
    List<Folder> findByParentIsNullOrderByDisplayOrderAscIdAsc();
    List<Folder> findByParentIdOrderByDisplayOrderAscIdAsc(Long parentId);
    List<Folder> findByOrderByCourseIdAscDisplayOrderAscIdAsc();
}
