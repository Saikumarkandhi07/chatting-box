package com.Myown.chatting_box.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Myown.chatting_box.entity.Group;

public interface GroupRepository extends JpaRepository<Group, Long> {
	
}
