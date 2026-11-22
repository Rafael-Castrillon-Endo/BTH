package iio.github.rafaelcastrillonendo.bht_app.conversationM;

import java.util.List;
import java.util.Optional;

import iio.github.rafaelcastrillonendo.bht_app.conversation.dto.ConversationSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import iio.github.rafaelcastrillonendo.bht_app.conversationM.dto.MemberSummary;

public interface ConversationMemberRepository extends JpaRepository<ConversationMember, Long> {

    @Query("""
            SELECT COUNT(cm) FROM ConversationMember cm
            WHERE cm.conversation.id = :groupId
            """)
    Long countByGroupId(@Param("groupId") Long groupId);

    @Query("""
                SELECT new iio.github.rafaelcastrillonendo.bht_app.conversationM.dto.MemberSummary(u.id, u.username)
                FROM User u
                JOIN ConversationMember cm ON cm.user = u AND cm.conversation.id = :groupId
                ORDER BY u.username ASC
            """)
    List<MemberSummary> membersOfAConversation(@Param("groupId") Long groupId);

    //This is not useful since we have to know if the conversation is a group or isn't
    //boolean existsByConversationIdAndUserId(Long conversationId, Long userId);

    @Modifying(clearAutomatically = true)
    @Query("""
                DELETE FROM ConversationMember cm
                WHERE cm.user.id = :userId AND cm.conversation.id = :conversationId AND
                cm.conversation.id = (SELECT c.id FROM Conversation c WHERE c.id = :conversationId AND c.admin.id = :adminId AND c.isGroup = TRUE)
        """)
    int deleteMembership(@Param("conversationId") Long conversationId,
                                        @Param("userId") Long userId , @Param("adminId") Long adminId);

    @Modifying(clearAutomatically = true)
    @Query("""
            DELETE FROM ConversationMember cm
            WHERE cm.conversation.id = :conversationId AND cm.user.id = :userId
    """)
    int leaveConversation(@Param("conversationId") Long conversationId, @Param("userId") Long userId);

    @Query("""
        SELECT cm.user.id FROM ConversationMember cm
        JOIN Conversation c ON c = cm.conversation AND c.admin.id <> cm.user.id
        WHERE cm.conversation.id = :conversationId
        ORDER BY cm.joinedAt ASC
        LIMIT 1
    """)
    Optional<Long> findOldestNonAdminMemberId(@Param("conversationId") Long conversationId);

    @Query("""
        SELECT cm.user.id FROM ConversationMember cm
        WHERE  cm.conversation.id = :conversationId
    """)
    List<Long> findMemberUserIds(@Param("conversationId") Long conversationId);

    boolean existsByConversationIdAndUserId(Long conversationId,  Long userId);


}