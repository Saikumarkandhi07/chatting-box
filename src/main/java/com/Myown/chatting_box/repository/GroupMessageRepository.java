package com.Myown.chatting_box.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Myown.chatting_box.entity.GroupMessage;

public interface GroupMessageRepository
        extends JpaRepository<GroupMessage, Long> {

    List<GroupMessage> findByGroupIdOrderByTimestampAsc(Long groupId);
    
    List<GroupMessage> findByGroupId(Long groupId); 
    
    void deleteByGroupId(Long groupId);
    
    
}
