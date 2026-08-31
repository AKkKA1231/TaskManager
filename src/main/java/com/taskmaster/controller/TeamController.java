package com.taskmaster.controller;

import com.taskmaster.dto.*;
import com.taskmaster.security.UserPrincipal;
import com.taskmaster.service.TeamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * TeamController exposes REST endpoints for team/project collaboration.
 *
 * Endpoints:
 *   POST   /api/v1/teams                         — create team
 *   GET    /api/v1/teams                         — list my teams
 *   GET    /api/v1/teams/{id}                    — get team details + members
 *   POST   /api/v1/teams/{id}/members            — add member (OWNER/ADMIN)
 *   GET    /api/v1/teams/{id}/members            — list team members
 *   DELETE /api/v1/teams/{id}/members/{userId}   — remove member (OWNER/ADMIN)
 */
@RestController
@RequestMapping("/api/v1/teams")
@Tag(name = "Teams", description = "Team creation, membership management, and collaboration")
@SecurityRequirement(name = "bearerAuth")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    /**
     * Creates a new team. The authenticated user becomes the OWNER.
     */
    @PostMapping
    @Operation(summary = "Create a new team")
    public ResponseEntity<ApiResponse<TeamResponse>> createTeam(
            @Valid @RequestBody CreateTeamRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        TeamResponse team = teamService.createTeam(request, currentUser.getId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Team created successfully", team));
    }

    /**
     * Returns all teams the current user belongs to.
     */
    @GetMapping
    @Operation(summary = "List teams for the current user")
    public ResponseEntity<ApiResponse<List<TeamResponse>>> getMyTeams(
            @AuthenticationPrincipal UserPrincipal currentUser) {

        List<TeamResponse> teams = teamService.getMyTeams(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Teams retrieved", teams));
    }

    /**
     * Returns team details with its full member list.
     * Requester must be a member.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get team details with members")
    public ResponseEntity<ApiResponse<TeamResponse>> getTeamById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        TeamResponse team = teamService.getTeamById(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Team retrieved", team));
    }

    /**
     * Adds a user to the team by username or email.
     * Only OWNER or ADMIN can add members.
     */
    @PostMapping("/{id}/members")
    @Operation(summary = "Add a member to the team (OWNER/ADMIN only)")
    public ResponseEntity<ApiResponse<TeamMemberResponse>> addMember(
            @PathVariable Long id,
            @Valid @RequestBody AddTeamMemberRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        TeamMemberResponse member = teamService.addMember(id, request, currentUser.getId());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Member added successfully", member));
    }

    /**
     * Lists all members of a team. Requester must be a member.
     */
    @GetMapping("/{id}/members")
    @Operation(summary = "List all team members")
    public ResponseEntity<ApiResponse<List<TeamMemberResponse>>> getTeamMembers(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        List<TeamMemberResponse> members = teamService.getTeamMembers(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Team members retrieved", members));
    }

    /**
     * Removes a user from the team. Only OWNER or ADMIN can remove.
     * The OWNER cannot be removed.
     */
    @DeleteMapping("/{id}/members/{userId}")
    @Operation(summary = "Remove a member from the team (OWNER/ADMIN only)")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @PathVariable Long id,
            @PathVariable Long userId,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        teamService.removeMember(id, userId, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Member removed successfully"));
    }
}
