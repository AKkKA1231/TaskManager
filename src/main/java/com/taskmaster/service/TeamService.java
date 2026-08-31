package com.taskmaster.service;

import com.taskmaster.dto.*;
import com.taskmaster.entity.*;
import com.taskmaster.exception.BadRequestException;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.exception.UnauthorizedAccessException;
import com.taskmaster.repository.TeamMemberRepository;
import com.taskmaster.repository.TeamRepository;
import com.taskmaster.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * TeamService handles all team and membership business logic.
 *
 * Operations:
 *  - Create team (creator auto-added as OWNER)
 *  - List teams for current user
 *  - Get team with members
 *  - Add member (OWNER/ADMIN only)
 *  - Remove member (OWNER/ADMIN only; cannot remove OWNER)
 */
@Service
@Transactional
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;

    public TeamService(TeamRepository teamRepository,
                       TeamMemberRepository teamMemberRepository,
                       UserRepository userRepository) {
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.userRepository = userRepository;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Creates a new team and automatically adds the creator as OWNER.
     */
    public TeamResponse createTeam(CreateTeamRequest request, Long creatorId) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", creatorId));

        Team team = new Team(request.getName(), request.getDescription(), creator);
        Team saved = teamRepository.save(team);

        // Auto-add creator as OWNER member
        TeamMember ownerMembership = new TeamMember(saved, creator, TeamRole.OWNER);
        teamMemberRepository.save(ownerMembership);

        List<TeamMemberResponse> members = teamMemberRepository.findByTeamId(saved.getId())
                .stream().map(TeamMemberResponse::new).collect(Collectors.toList());

        return new TeamResponse(saved, members);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Returns all teams the current user belongs to (as any role).
     */
    @Transactional(readOnly = true)
    public List<TeamResponse> getMyTeams(Long userId) {
        return teamRepository.findTeamsByUserId(userId)
                .stream()
                .map(team -> new TeamResponse(team, null))
                .collect(Collectors.toList());
    }

    /**
     * Returns a team with its full member list.
     * Requester must be a member of the team.
     */
    @Transactional(readOnly = true)
    public TeamResponse getTeamById(Long teamId, Long userId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team", "id", teamId));

        if (!teamMemberRepository.existsByTeamIdAndUserId(teamId, userId)) {
            throw new UnauthorizedAccessException("You are not a member of this team");
        }

        List<TeamMemberResponse> members = teamMemberRepository.findByTeamId(teamId)
                .stream().map(TeamMemberResponse::new).collect(Collectors.toList());

        return new TeamResponse(team, members);
    }

    /**
     * Returns just the member list for a team.
     * Requester must be a member.
     */
    @Transactional(readOnly = true)
    public List<TeamMemberResponse> getTeamMembers(Long teamId, Long userId) {
        if (!teamMemberRepository.existsByTeamIdAndUserId(teamId, userId)) {
            throw new UnauthorizedAccessException("You are not a member of this team");
        }
        return teamMemberRepository.findByTeamId(teamId)
                .stream().map(TeamMemberResponse::new).collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ADD MEMBER
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Adds a user to the team.
     * Only OWNER or ADMIN can add members.
     * The user is looked up by username or email.
     */
    public TeamMemberResponse addMember(Long teamId, AddTeamMemberRequest request, Long requesterId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team", "id", teamId));

        assertOwnerOrAdmin(teamId, requesterId);

        String identifier = request.getUsernameOrEmail();
        User userToAdd = userRepository.findByUsernameOrEmail(identifier, identifier)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User", "username/email", identifier));

        if (teamMemberRepository.existsByTeamIdAndUserId(teamId, userToAdd.getId())) {
            throw new BadRequestException(
                    "User '" + userToAdd.getUsername() + "' is already a member of this team");
        }

        TeamRole role = request.getRole() != null ? request.getRole() : TeamRole.MEMBER;
        TeamMember member = new TeamMember(team, userToAdd, role);
        TeamMember saved = teamMemberRepository.save(member);

        return new TeamMemberResponse(saved);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // REMOVE MEMBER
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Removes a user from the team.
     * Only OWNER or ADMIN can remove members.
     * The OWNER cannot be removed.
     */
    public void removeMember(Long teamId, Long targetUserId, Long requesterId) {
        if (!teamRepository.existsById(teamId)) {
            throw new ResourceNotFoundException("Team", "id", teamId);
        }

        assertOwnerOrAdmin(teamId, requesterId);

        TeamMember target = teamMemberRepository.findByTeamIdAndUserId(teamId, targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Team member", "userId", targetUserId));

        if (target.getRole() == TeamRole.OWNER) {
            throw new BadRequestException("The team owner cannot be removed from the team");
        }

        teamMemberRepository.deleteByTeamIdAndUserId(teamId, targetUserId);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Verifies that the given userId holds OWNER or ADMIN role in the team.
     * Throws UnauthorizedAccessException otherwise.
     */
    private void assertOwnerOrAdmin(Long teamId, Long userId) {
        TeamMember membership = teamMemberRepository.findByTeamIdAndUserId(teamId, userId)
                .orElseThrow(() -> new UnauthorizedAccessException(
                        "You are not a member of this team"));

        if (membership.getRole() != TeamRole.OWNER && membership.getRole() != TeamRole.ADMIN) {
            throw new UnauthorizedAccessException(
                    "Only team OWNER or ADMIN can perform this action");
        }
    }
}
