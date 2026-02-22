package com.Myown.chatting_box.service;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Myown.chatting_box.dto.CreateGroupRequest;
import com.Myown.chatting_box.entity.Group;
import com.Myown.chatting_box.entity.GroupMember;
import com.Myown.chatting_box.repository.GroupMemberRepository;
import com.Myown.chatting_box.repository.GroupMessageRepository;
import com.Myown.chatting_box.repository.GroupRepository;
import com.Myown.chatting_box.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final GroupMessageRepository groupMessageRepository;

    /* ================= CREATE GROUP ================= */

    public Group createGroup(CreateGroupRequest req, Long creatorId) {

        // 🔐 Validate creator (ACTIVE USER ONLY)
        userRepository.findByIdAndDeletedFalse(creatorId)
                .orElseThrow(() ->
                        new RuntimeException("Creator account deleted"));

        Group group = new Group();
        group.setName(req.getGroupName());
        group.setCreatedBy(creatorId);
        group.setCreatedAt(LocalDateTime.now());

        Group savedGroup = groupRepository.save(group);

        // ✅ Always add creator
        saveMemberIfNotExists(savedGroup.getId(), creatorId);

        // ✅ Add other ACTIVE members only
        for (Long userId : req.getMemberIds()) {

            if (userId.equals(creatorId)) continue;

            userRepository.findByIdAndDeletedFalse(userId)
                    .ifPresent(activeUser ->
                            saveMemberIfNotExists(
                                    savedGroup.getId(),
                                    activeUser.getId()
                            )
                    );
        }

        return savedGroup;
    }

    /* ================= SAFE MEMBER INSERT ================= */

    private void saveMemberIfNotExists(Long groupId, Long userId) {

        boolean exists =
                groupMemberRepository
                        .existsByGroupIdAndUserId(groupId, userId);

        if (!exists) {
            GroupMember member = new GroupMember();
            member.setGroupId(groupId);
            member.setUserId(userId);
            groupMemberRepository.save(member);
        }
    }

    /* ================= JWT → USER ID ================= */

    public Long getUserIdFromPrincipal(Principal principal) {

        if (principal == null) {
            throw new RuntimeException("Unauthorized");
        }

        String email = principal.getName();

        return userRepository
                .findByEmailAndDeletedFalse(email)
                .orElseThrow(() ->
                        new RuntimeException("Account deleted"))
                .getId();
    }

    /* ================= FETCH USER GROUPS ================= */

    public List<Group> getGroupsForUser(Long userId) {

        // 🔐 Block deleted users
        userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() ->
                        new RuntimeException("Account deleted"));

        List<GroupMember> members =
                groupMemberRepository.findByUserId(userId);

        List<Long> groupIds = members.stream()
                .map(GroupMember::getGroupId)
                .toList();

        return groupRepository.findAllById(groupIds);
    }
    
    public Group renameGroup(Long groupId, String newName, Long userId) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        Long creatorId = group.getCreatedBy();

        if (creatorId == null || !creatorId.equals(userId)) {
            throw new RuntimeException("Only group creator can rename this group");
        }

        if (newName == null || newName.trim().isEmpty()) {
            throw new RuntimeException("Group name cannot be empty");
        }

        group.setName(newName.trim());

        return groupRepository.save(group);
    }
    
    
    @Transactional
    public void deleteGroup(Long groupId, Long userId) {

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        if (group.getCreatedBy() != null &&
            group.getCreatedBy().equals(userId)) {

            groupMemberRepository.deleteByGroupId(groupId);
            groupMessageRepository.deleteByGroupId(groupId);
            groupRepository.delete(group);

        } else {

            groupMemberRepository
                    .deleteByGroupIdAndUserId(groupId, userId);
        }
    }
}
