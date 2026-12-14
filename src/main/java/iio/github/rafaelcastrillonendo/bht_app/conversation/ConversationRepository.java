package iio.github.rafaelcastrillonendo.bht_app.conversation;

import java.util.List;
import java.util.Optional;

import iio.github.rafaelcastrillonendo.bht_app.conversation.dto.ConversationSummary;
import iio.github.rafaelcastrillonendo.bht_app.message.Message;
import iio.github.rafaelcastrillonendo.bht_app.user.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {


        //c.id, c.isGroup, c.name, ou.username, ms.content, ms.sentAt, su.username
        @Query("""

                SELECT new iio.github.rafaelcastrillonendo.bht_app.conversation.dto.ConversationSummary(
                        c.id, c.isGroup, c.name, ou.nickname, ms.content, ms.sentAt, su.nickname                      
                        ) FROM Conversation c
                        JOIN ConversationMember cm ON cm.conversation = c AND cm.user.id = :userId
                        LEFT JOIN ConversationMember ocm ON ocm.conversation = c AND ocm.user.id <> :userId AND c.isGroup = FALSE
                        LEFT JOIN User ou ON ou.id = ocm.user.id  
                        LEFT JOIN Message ms ON ms = c.lastMessage
                        LEFT JOIN User su ON su = ms.user
                        ORDER BY ms.sentAt DESC
                        NULLS LAST 
                        """)
        List<ConversationSummary> findAllByUserId(@Param("userId") Long userId);

        @Query("""
                        SELECT new iio.github.rafaelcastrillonendo.bht_app.conversation.dto.ConversationSummary(
                            c.id, true, c.name, CAST(null AS String), ms.content, ms.sentAt, su.nickname                      
                        ) FROM Conversation c
                        JOIN ConversationMember cm ON cm.user.id = :userId AND cm.conversation.id = c.id
                        LEFT JOIN Message ms ON ms.id = c.lastMessage.id
                        LEFT JOIN User su ON su.id = ms.user.id
                        WHERE c.isGroup = TRUE AND LOWER(c.name) LIKE LOWER(CONCAT('%',:conversationName,'%'))
                        """)
        List<ConversationSummary> findConversationsByName(@Param("conversationName") String conversationName,
                        @Param("userId") Long userId);

        @Query("""
                        SELECT c FROM Conversation c
                        JOIN ConversationMember cm ON cm.conversation = c
                        WHERE cm.user.id = :userId AND c.id = :conversationId
                        """)
        Optional<Conversation> findConversationByIdUser(@Param("userId") Long userId,
                        @Param("conversationId") Long conversationId);

        @Query("""
                        SELECT c FROM Conversation c
                        JOIN ConversationMember cm ON cm.conversation = c AND cm.user.id = :firstUserId
                        WHERE c.isGroup = FALSE AND
                        c.id IN (SELECT csm.conversation.id FROM ConversationMember csm WHERE csm.user.id = :secondUserId)
                        """)
        Optional<Conversation> findPrivateConversation(@Param("firstUserId") Long firstUserId,
                        @Param("secondUserId") Long secondUserId);

        //this is only for private conversations
        Optional<Conversation> findByUserLowIdAndUserHighId(Long userLowId, Long userHighId);

        boolean existsByIdAndIsGroup(Long userId, boolean groupId);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("""
            SELECT c FROM Conversation c WHERE c.id = :conversationId
        """)
        Optional<Conversation> findByIdForUpdate(@Param("conversationId") Long conversationId);

        @Modifying(clearAutomatically = true)
        @Query("""
            UPDATE Conversation c SET c.lastMessage = :message WHERE c.id = :conversationId
        """)
        void updateLastMessage(@Param("conversationId") Long conversationId, @Param("message") Message message);

        @Modifying(clearAutomatically = true)
        @Query("""
            UPDATE Conversation c SET c.admin = :newAdmin WHERE c.id = :conversationId
        """)
        void updateAdmin(@Param("conversationId") Long conversationId, @Param("newAdmin") User newAdmin);

        @Modifying(clearAutomatically = true)
        @Query("""
            DELETE FROM Conversation c WHERE c.id = :conversationId
        """)
        void deleteConversationById(@Param("conversationId") Long conversationId);

        @Query("""
            SELECT new iio.github.rafaelcastrillonendo.bht_app.conversation.dto.ConversationSummary(
                    c.id, c.isGroup, c.name, ou.nickname, ms.content, ms.sentAt, ums.nickname
                    ) FROM Conversation c
            JOIN ConversationMember acm ON acm.conversation.id = c.id AND acm.user.id = :userId
            JOIN ConversationMember cm ON cm.conversation.id = c.id AND cm.user.id <> :userId
            JOIN User ou ON ou.id = cm.user.id
            LEFT JOIN Message ms ON ms.id = c.lastMessage.id
            LEFT JOIN User ums ON ums.id = ms.user.id
            WHERE c.isGroup = FALSE AND LOWER(ou.nickname) LIKE LOWER(CONCAT('%',:conversationName,'%'))
        """)
        List<ConversationSummary> findPrivateConversationsByName(@Param("conversationName") String conversationName, @Param("userId") Long userId);

        @Modifying(flushAutomatically = true ,clearAutomatically = true)
        @Query("""
        UPDATE Conversation c
        SET c.name = :newName
        WHERE c.id = :conversationId AND c.admin.id = :adminId AND c.isGroup = TRUE
        """)
        int updateGroupName(@Param("adminId") Long adminId, @Param("conversationId") Long conversationId,
                                                      @Param("newName") String newName);

}
