package com.Myown.chatting_box.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.Myown.chatting_box.dto.CreateGroupRequest;
import com.Myown.chatting_box.entity.Group;
import com.Myown.chatting_box.entity.User;
import com.Myown.chatting_box.service.GroupService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/groups")
@CrossOrigin
public class GroupController {

    private final GroupService groupService;

    /* ================= CREATE GROUP ================= */

    @PostMapping("/create")
    public ResponseEntity<Group> createGroup(
            @RequestBody CreateGroupRequest request,
            Authentication authentication) {

        User me = (User) authentication.getPrincipal();

        Group group = groupService.createGroup(request, me.getId());

        return ResponseEntity.ok(group);
    }

    /* ================= MY GROUPS ================= */

    @GetMapping("/my")
    public ResponseEntity<List<Group>> getMyGroups(
            Authentication authentication) {

        User me = (User) authentication.getPrincipal();

        List<Group> groups = groupService.getGroupsForUser(me.getId());

        return ResponseEntity.ok(groups);
    }
    
    /* ================= RENAME GROUP ================= */

    @PutMapping("/{groupId}/rename")
    public ResponseEntity<Group> renameGroup(
            @PathVariable Long groupId,
            @RequestParam String name,
            Authentication authentication) {

        User me = (User) authentication.getPrincipal();

        Group updatedGroup = groupService.renameGroup(groupId, name, me.getId());

        return ResponseEntity.ok(updatedGroup);
    }
    
    /* ================= DELETE GROUP ================= */

    @DeleteMapping("/{groupId}")
    public ResponseEntity<String> deleteGroup(
            @PathVariable Long groupId,
            Authentication authentication) {

        User me = (User) authentication.getPrincipal();

        groupService.deleteGroup(groupId, me.getId());

        return ResponseEntity.ok("Group deleted successfully");
    }
}
