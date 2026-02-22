package com.Myown.chatting_box.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.Myown.chatting_box.dto.ViewerDTO;
import com.Myown.chatting_box.entity.StatusView;

public interface StatusViewRepository extends JpaRepository<StatusView, Long>{


    boolean existsByStatusIdAndViewerId(Long statusId, Long viewerId);

    List<StatusView> findByStatusId(Long statusId);
    
    
    @Query("""
    		SELECT new com.Myown.chatting_box.dto.ViewerDTO(
    		    u.id, u.displayName, u.profileImage
    		)
    		FROM StatusView sv
    		JOIN User u ON sv.viewerId = u.id
    		WHERE sv.statusId = :statusId
    		""")
    		List<ViewerDTO> findViewersByStatusId(Long statusId);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM StatusView sv WHERE sv.statusId = :statusId")
    void deleteByStatusId(Long statusId);
    
}
