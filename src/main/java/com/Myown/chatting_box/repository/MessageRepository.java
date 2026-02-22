package com.Myown.chatting_box.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.Myown.chatting_box.entity.Message;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    /* ================= CHAT HISTORY ================= */

    @Query("""
        SELECT m FROM Message m
        WHERE
          (m.senderId = :u1 AND m.receiverId = :u2)
          OR
          (m.senderId = :u2 AND m.receiverId = :u1)
        ORDER BY m.timestamp ASC
    """)
    List<Message> getChat(
            @Param("u1") Long u1,
            @Param("u2") Long u2
    );

    /* ================= MARK SEEN ================= */

    @Modifying
    @Transactional
    @Query("""
        UPDATE Message m
        SET m.status = 'SEEN'
        WHERE m.senderId = :senderId
          AND m.receiverId = :receiverId
          AND m.status <> 'SEEN'
    """)
    void markSeen(
            @Param("senderId") Long senderId,
            @Param("receiverId") Long receiverId
    );

    /* ================= DELETE FOR EVERYONE ================= */

    @Modifying
    @Transactional
    @Query("""
        UPDATE Message m
        SET m.message = 'This message was deleted',
            m.status = 'DELETED'
        WHERE m.id = :messageId
    """)
    void deleteForEveryone(@Param("messageId") Long messageId);
    
    
    /* ================= CHAT LIST USERS ================= */

    @Query("""
        SELECT DISTINCT
            CASE
                WHEN m.senderId = :userId THEN m.receiverId
                ELSE m.senderId
            END
        FROM Message m
        WHERE m.senderId = :userId OR m.receiverId = :userId
    """)
    List<Long> findChatUserIds(@Param("userId") Long userId);
    
    @Query("""
    		SELECT m FROM Message m
    		WHERE m.id IN (
    		    SELECT MAX(m2.id)
    		    FROM Message m2
    		    WHERE m2.senderId = :userId
    		       OR m2.receiverId = :userId
    		    GROUP BY
    		        CASE
    		            WHEN m2.senderId = :userId THEN m2.receiverId
    		            ELSE m2.senderId
    		        END
    		)
    		ORDER BY m.timestamp DESC
    		""")
    		List<Message> findLatestMessages(@Param("userId") Long userId);
    
    
    @Query("""
    		SELECT COUNT(m)
    		FROM Message m
    		WHERE m.senderId = :senderId
    		AND m.receiverId = :receiverId
    		AND m.status <> 'SEEN'
    		""")
    		Long countUnread(@Param("senderId") Long senderId,
    		                 @Param("receiverId") Long receiverId);
}
