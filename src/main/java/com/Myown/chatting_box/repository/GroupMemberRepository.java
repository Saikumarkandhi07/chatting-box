package com.Myown.chatting_box.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Myown.chatting_box.entity.GroupMember;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {

	List<GroupMember> findByUserId(Long userId);

	boolean existsByGroupIdAndUserId(Long groupId, Long userId);

	List<GroupMember> findByGroupId(Long groupId);
	
	void deleteByGroupId(Long groupId);
	
	void deleteByGroupIdAndUserId(Long groupId, Long userId);
	
}
