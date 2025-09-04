package com.worknest.service;



import com.worknest.model.Group;
import com.worknest.model.User;
import com.worknest.repository.GroupRepository;
import com.worknest.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Transactional

public class GroupService {

    private final GroupRepository groupRepo;
    private final UserRepository userRepo;
    public GroupService(GroupRepository groupRepo, UserRepository userRepo) {
        this.groupRepo = groupRepo;
        this.userRepo = userRepo;
    }

    /**
     * Create a group with given members
     */
    public Group createGroup(String name, List<Long> memberIds) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Group name is required");
        }
        if (memberIds == null || memberIds.isEmpty()) {
            throw new IllegalArgumentException("At least one member is required");
        }

        Set<User> members = new HashSet<>(userRepo.findAllById(memberIds));
        if (members.size() != memberIds.size()) {
            throw new IllegalArgumentException("Some users not found");
        }

        Group group = new Group();
        group.setName(name.trim());
        group.setMembers(members);

        return groupRepo.save(group);

    }

    /**
     * Get group by ID
     */
    public Group getById(Long id) {
        return groupRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Group not found with ID " + id));
    }

    /**
     * Get all groups
     */
    public List<Group> findAll() {
        return groupRepo.findAll();
    }

    /**
     * Delete group by ID
     */
    public void delete(Long id) {
        if (!groupRepo.existsById(id)) {
            throw new EntityNotFoundException("Group not found with ID " + id);
        }
        groupRepo.deleteById(id);
    }

    /**
     * Create a group based on role
     */
    public Group createGroupByRole(String role, String groupName) {
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role is required");
        }
        if (groupName == null || groupName.isBlank()) {
            throw new IllegalArgumentException("Group name is required");
        }

        List<User> usersWithRole = userRepo.findByRole(role);
        if (usersWithRole.isEmpty()) {
            throw new IllegalArgumentException("No users found with role: " + role);
        }

        Group group = new Group();
        group.setName(groupName.trim());
        group.setMembers(new HashSet<>(usersWithRole));

        return groupRepo.save(group);

    }
}
