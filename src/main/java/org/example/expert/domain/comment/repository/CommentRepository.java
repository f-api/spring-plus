package org.example.expert.domain.comment.repository;

import org.example.expert.domain.comment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 댓글(Comment) 엔티티용 Spring Data JPA 리포지토리.
 *
 * 앞으로를 염두에:
 * - N+1 문제를 피하기 위해 댓글과 작성자(User)를 함께 로딩해야 하는 경우가 많습니다.
 * - 아래 메서드는 JOIN FETCH를 사용해 Comment와 연관된 User를 즉시 로딩합니다.
 * - 필요 시 @EntityGraph(attributePaths = "user") 로 대체하는 것도 고려할 수 있습니다.
 */
public interface CommentRepository extends JpaRepository<Comment, Long> {

    /**
     * 과거(비권장) 쿼리 예시:
     * - 단순 JOIN만 사용하면 기본적으로 User가 LAZY 로딩일 때
     *   댓글 목록을 순회하며 사용자 정보를 접근하는 시점에 N+1 쿼리가 발생할 수 있습니다.
     * - 주석으로만 남겨 둡니다.
     * */
//    @Query("SELECT c FROM Comment c JOIN c.user WHERE c.todo.id = :todoId")

    /**
     * 특정 TODO에 속한 댓글 목록을 작성자(User)까지 한 번에 조회합니다.
     *
     * 왜 JOIN FETCH?
     * - 댓글과 작성자를 즉시(fetch join) 함께 로딩하여 N+1 문제를 예방합니다.
     * - 컬렉션 페치 조인이 아닌 ToOne(User) 페치 조인이므로 페이징과도 충돌 가능성이 낮습니다.
     *
     * 성능 주의:
     * - 결과 집합이 매우 클 경우 네트워크/메모리 사용량이 증가할 수 있으니,
     *   필요한 경우 페이징 또는 DTO 프로젝션을 고려하세요.
     */
    @Query("""
            SELECT comment
            FROM Comment comment
            JOIN FETCH comment.user
            WHERE comment.todo.id = :todoId
            """)
    List<Comment> findByTodoIdWithUser(@Param("todoId") Long todoId);
}
