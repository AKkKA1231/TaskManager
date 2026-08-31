package com.taskmaster.service;

import com.taskmaster.dto.AddTeamMemberRequest;
import com.taskmaster.dto.CreateTeamRequest;
import com.taskmaster.dto.TeamMemberResponse;
import com.taskmaster.dto.TeamResponse;
import com.taskmaster.entity.*;
import com.taskmaster.exception.BadRequestException;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.exception.UnauthorizedAccessException;
import com.taskmaster.repository.TeamMemberRepository;
import com.taskmaster.repository.TeamRepository;
import com.taskmaster.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;
    @Mock
    private TeamMemberRepository teamMemberRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TeamService teamService;

    private User owner;
    private User memberUser;
    private Team team;

    @BeforeEach
    void setUp() {
        owner = new User("owner", "owner@test.com", "hash", "Owner User");
        owner.setId(1L);

        memberUser = new User("member", "member@test.com", "hash", "Member User");
        memberUser.setId(2L);

        team = new Team("Core Team", "Engineering", owner);
        team.setId(10L);
    }

    @Nested
    @DisplayName("createTeam")
    class CreateTeamTests {

        @Test
        @DisplayName("creates team and adds owner as member")
        void createTeam_Success() {
            CreateTeamRequest req = new CreateTeamRequest();
            req.setName("Core Team");
            req.setDescription("Engineering");

            when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
            when(teamRepository.save(any(Team.class))).thenReturn(team);
            when(teamMemberRepository.findByTeamId(10L)).thenReturn(List.of(new TeamMember(team, owner, TeamRole.OWNER)));

            TeamResponse response = teamService.createTeam(req, 1L);

            assertThat(response).isNotNull();
            assertThat(response.getName()).isEqualTo("Core Team");
            verify(teamRepository).save(any(Team.class));
            verify(teamMemberRepository).save(any(TeamMember.class));
        }
    }

    @Nested
    @DisplayName("addMember")
    class AddMemberTests {

        @Test
        @DisplayName("owner can add new member")
        void addMember_Success() {
            AddTeamMemberRequest req = new AddTeamMemberRequest("member@test.com", TeamRole.MEMBER);
            TeamMember ownerMember = new TeamMember(team, owner, TeamRole.OWNER);

            when(teamRepository.findById(10L)).thenReturn(Optional.of(team));
            when(teamMemberRepository.findByTeamIdAndUserId(10L, 1L)).thenReturn(Optional.of(ownerMember));
            when(userRepository.findByUsernameOrEmail("member@test.com", "member@test.com")).thenReturn(Optional.of(memberUser));
            when(teamMemberRepository.existsByTeamIdAndUserId(10L, 2L)).thenReturn(false);
            when(teamMemberRepository.save(any(TeamMember.class))).thenReturn(new TeamMember(team, memberUser, TeamRole.MEMBER));

            TeamMemberResponse response = teamService.addMember(10L, req, 1L);

            assertThat(response).isNotNull();
            assertThat(response.getUser().getUsername()).isEqualTo("member");
            verify(teamMemberRepository).save(any(TeamMember.class));
        }

        @Test
        @DisplayName("throws BadRequestException when user already in team")
        void addMember_AlreadyExists_Throws() {
            AddTeamMemberRequest req = new AddTeamMemberRequest("member@test.com", TeamRole.MEMBER);
            TeamMember ownerMember = new TeamMember(team, owner, TeamRole.OWNER);

            when(teamRepository.findById(10L)).thenReturn(Optional.of(team));
            when(teamMemberRepository.findByTeamIdAndUserId(10L, 1L)).thenReturn(Optional.of(ownerMember));
            when(userRepository.findByUsernameOrEmail("member@test.com", "member@test.com")).thenReturn(Optional.of(memberUser));
            when(teamMemberRepository.existsByTeamIdAndUserId(10L, 2L)).thenReturn(true);

            assertThatThrownBy(() -> teamService.addMember(10L, req, 1L))
                    .isInstanceOf(BadRequestException.class);
        }
    }

    @Nested
    @DisplayName("removeMember")
    class RemoveMemberTests {

        @Test
        @DisplayName("owner cannot be removed")
        void removeMember_Owner_Throws() {
            TeamMember ownerMember = new TeamMember(team, owner, TeamRole.OWNER);

            when(teamRepository.existsById(10L)).thenReturn(true);
            when(teamMemberRepository.findByTeamIdAndUserId(10L, 1L)).thenReturn(Optional.of(ownerMember));

            assertThatThrownBy(() -> teamService.removeMember(10L, 1L, 1L))
                    .isInstanceOf(BadRequestException.class);
        }
    }
}
