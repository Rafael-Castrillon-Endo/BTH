package iio.github.rafaelcastrillonendo.bht_app.invitation;

import iio.github.rafaelcastrillonendo.bht_app.conversation.Conversation;
import iio.github.rafaelcastrillonendo.bht_app.conversation.ConversationRepository;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.ConversationMember;
import iio.github.rafaelcastrillonendo.bht_app.conversationM.ConversationMemberRepository;
import iio.github.rafaelcastrillonendo.bht_app.enums.InvitationStatus;
import iio.github.rafaelcastrillonendo.bht_app.exception.BadRequestException;
import iio.github.rafaelcastrillonendo.bht_app.exception.NotFoundException;
import iio.github.rafaelcastrillonendo.bht_app.invitation.dto.InvitationSummary;
import iio.github.rafaelcastrillonendo.bht_app.invitation.dto.RespondInvitationRequest;
import iio.github.rafaelcastrillonendo.bht_app.invitation.dto.SendInvitationRequest;
import iio.github.rafaelcastrillonendo.bht_app.user.User;
import iio.github.rafaelcastrillonendo.bht_app.user.UserRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/*
 * Unit tests: the repositories are fake (mocks), so no database is needed.
 * We only test the rules written inside InvitationServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
class InvitationServiceImplTest {

    // Fake repositories: they return nothing unless we tell them what to answer
    @Mock InvitationRepository invitationRepository;
    @Mock ConversationRepository conversationRepository;
    @Mock ConversationMemberRepository conversationMemberRepository;
    @Mock UserRepository userRepository;

    // The REAL service, built with the four mocks above
    @InjectMocks InvitationServiceImpl invitationService;

    // ---------- helpers to build test data ----------

    private static final Long INVITER_ID = 1L;
    private static final Long INVITED_ID = 2L;
    private static final Long GROUP_ID = 10L;
    private static final Long INVITATION_ID = 100L;

    private User user(Long id, String username) {
        User user = new User(username, username, "hash");
        ReflectionTestUtils.setField(user, "id", id); // User has no setId, the DB normally assigns it
        return user;
    }

    private Conversation group(Long id, User admin) {
        Conversation conversation = new Conversation("Study group", true, admin);
        ReflectionTestUtils.setField(conversation, "id", id);
        return conversation;
    }

    // ======================================================================
    @Nested
    class SendInvitation {

        @Test
        void cannotInviteYourself() {
            // Arrange
            SendInvitationRequest request = new SendInvitationRequest(GROUP_ID, INVITER_ID);

            // Act + Assert
            assertThrows(BadRequestException.class,
                    () -> invitationService.sendInvitation(INVITER_ID, request));
            verify(invitationRepository, never()).save(any());
        }

        @Test
        void cannotInviteToPrivateConversation() {
            // Arrange
            User inviter = user(INVITER_ID, "alice");
            Conversation privateChat = new Conversation(null, false, INVITER_ID, INVITED_ID);
            ReflectionTestUtils.setField(privateChat, "id", GROUP_ID);

            when(userRepository.findById(INVITER_ID)).thenReturn(Optional.of(inviter));
            when(userRepository.existsById(INVITED_ID)).thenReturn(true);
            when(conversationRepository.findById(GROUP_ID)).thenReturn(Optional.of(privateChat));

            // Act + Assert
            assertThrows(BadRequestException.class,
                    () -> invitationService.sendInvitation(INVITER_ID, new SendInvitationRequest(GROUP_ID, INVITED_ID)));
            verify(invitationRepository, never()).save(any());
        }

        @Test
        void nonMemberCannotInvite() {
            // Arrange
            User inviter = user(INVITER_ID, "alice");
            when(userRepository.findById(INVITER_ID)).thenReturn(Optional.of(inviter));
            when(userRepository.existsById(INVITED_ID)).thenReturn(true);
            when(conversationRepository.findById(GROUP_ID)).thenReturn(Optional.of(group(GROUP_ID, inviter)));
            // the inviter is NOT a member of the group
            when(conversationMemberRepository.existsByConversationIdAndUserId(GROUP_ID, INVITER_ID)).thenReturn(false);

            // Act + Assert
            assertThrows(BadRequestException.class,
                    () -> invitationService.sendInvitation(INVITER_ID, new SendInvitationRequest(GROUP_ID, INVITED_ID)));
            verify(invitationRepository, never()).save(any());
        }

        @Test
        void validInvitationIsSaved() {
            // Arrange
            User inviter = user(INVITER_ID, "alice");
            User invited = user(INVITED_ID, "bob");
            when(userRepository.findById(INVITER_ID)).thenReturn(Optional.of(inviter));
            when(userRepository.existsById(INVITED_ID)).thenReturn(true);
            when(conversationRepository.findById(GROUP_ID)).thenReturn(Optional.of(group(GROUP_ID, inviter)));
            when(conversationMemberRepository.existsByConversationIdAndUserId(GROUP_ID, INVITER_ID)).thenReturn(true);
            when(conversationMemberRepository.existsByConversationIdAndUserId(GROUP_ID, INVITED_ID)).thenReturn(false);
            when(invitationRepository.existsByConversationIdAndInvitedUserIdAndStatus(
                    GROUP_ID, INVITED_ID, InvitationStatus.PENDING)).thenReturn(false);
            when(userRepository.getReferenceById(INVITED_ID)).thenReturn(invited);
            // save(...) just gives back the same object it received
            when(invitationRepository.save(any(Invitation.class))).thenAnswer(call -> call.getArgument(0));

            // Act
            InvitationSummary result =
                    invitationService.sendInvitation(INVITER_ID, new SendInvitationRequest(GROUP_ID, INVITED_ID));

            // Assert: capture the Invitation passed to save(...) and inspect it
            ArgumentCaptor<Invitation> captor = ArgumentCaptor.forClass(Invitation.class);
            verify(invitationRepository).save(captor.capture());
            Invitation saved = captor.getValue();

            assertEquals(GROUP_ID, saved.getConversation().getId());
            assertEquals(INVITER_ID, saved.getInviterUser().getId());
            assertEquals(INVITED_ID, saved.getInvitedUser().getId());
            assertEquals(InvitationStatus.PENDING, saved.getStatus());

            assertEquals(GROUP_ID, result.conversationId());
            assertEquals("alice", result.inviterUsername());
        }
    }

    // ======================================================================
    @Nested
    class RespondToInvitation {

        @Test
        void respondingWithPendingIsRejected() {
            RespondInvitationRequest request =
                    new RespondInvitationRequest(INVITATION_ID, GROUP_ID, InvitationStatus.PENDING);

            assertThrows(BadRequestException.class,
                    () -> invitationService.respondToInvitation(INVITED_ID, request));
            verify(invitationRepository, never()).respond(any(), any(), any());
        }

        @Test
        void invitationOfAnotherUserIsNotFound() {
            when(conversationRepository.findByIdForUpdate(GROUP_ID))
                    .thenReturn(Optional.of(group(GROUP_ID, user(INVITER_ID, "alice"))));
            // the invitation does not belong to this user/conversation
            when(invitationRepository.existsByIdAndConversationIdAndInvitedUserId(INVITATION_ID, GROUP_ID, INVITED_ID))
                    .thenReturn(false);

            assertThrows(NotFoundException.class,
                    () -> invitationService.respondToInvitation(INVITED_ID,
                            new RespondInvitationRequest(INVITATION_ID, GROUP_ID, InvitationStatus.ACCEPTED)));
            verify(conversationMemberRepository, never()).save(any());
        }

        @Test
        void alreadyAnsweredInvitationIsRejected() {
            when(conversationRepository.findByIdForUpdate(GROUP_ID))
                    .thenReturn(Optional.of(group(GROUP_ID, user(INVITER_ID, "alice"))));
            when(invitationRepository.existsByIdAndConversationIdAndInvitedUserId(INVITATION_ID, GROUP_ID, INVITED_ID))
                    .thenReturn(true);
            // respond(...) updated 0 rows: it was no longer PENDING
            when(invitationRepository.respond(INVITATION_ID, INVITED_ID, InvitationStatus.ACCEPTED)).thenReturn(0);

            assertThrows(BadRequestException.class,
                    () -> invitationService.respondToInvitation(INVITED_ID,
                            new RespondInvitationRequest(INVITATION_ID, GROUP_ID, InvitationStatus.ACCEPTED)));
            verify(conversationMemberRepository, never()).save(any());
        }

        @Test
        void acceptingAddsTheUserAsMember() {
            when(conversationRepository.findByIdForUpdate(GROUP_ID))
                    .thenReturn(Optional.of(group(GROUP_ID, user(INVITER_ID, "alice"))));
            when(invitationRepository.existsByIdAndConversationIdAndInvitedUserId(INVITATION_ID, GROUP_ID, INVITED_ID))
                    .thenReturn(true);
            when(invitationRepository.respond(INVITATION_ID, INVITED_ID, InvitationStatus.ACCEPTED)).thenReturn(1);
            when(conversationMemberRepository.existsByConversationIdAndUserId(GROUP_ID, INVITED_ID)).thenReturn(false);

            invitationService.respondToInvitation(INVITED_ID,
                    new RespondInvitationRequest(INVITATION_ID, GROUP_ID, InvitationStatus.ACCEPTED));

            verify(conversationMemberRepository).save(any(ConversationMember.class));
        }

        @Test
        void decliningDoesNotAddTheUser() {
            when(conversationRepository.findByIdForUpdate(GROUP_ID))
                    .thenReturn(Optional.of(group(GROUP_ID, user(INVITER_ID, "alice"))));
            when(invitationRepository.existsByIdAndConversationIdAndInvitedUserId(INVITATION_ID, GROUP_ID, INVITED_ID))
                    .thenReturn(true);
            when(invitationRepository.respond(INVITATION_ID, INVITED_ID, InvitationStatus.DECLINED)).thenReturn(1);

            invitationService.respondToInvitation(INVITED_ID,
                    new RespondInvitationRequest(INVITATION_ID, GROUP_ID, InvitationStatus.DECLINED));

            verify(conversationMemberRepository, never()).save(any());
        }
    }
}
