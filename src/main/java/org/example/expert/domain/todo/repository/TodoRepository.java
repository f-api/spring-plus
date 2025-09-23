package org.example.expert.domain.todo.repository;

import org.example.expert.domain.todo.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

public interface TodoRepository extends JpaRepository<Todo, Long>, TodoRepositoryQuery {

    @Query("SELECT t FROM Todo t LEFT JOIN FETCH t.user u ORDER BY t.modifiedAt DESC")
    Page<Todo> findAllByOrderByModifiedAtDesc(Pageable pageable);

//    @Query("SELECT t FROM Todo t " +
//            "LEFT JOIN t.user " +
//            "WHERE t.id = :todoId")
//    Optional<Todo> findByIdWithUser(@Param("todoId") Long todoId);

    // TODO Page<T>와 FETCH JOIN을 함께 사용할 때 일부 JPA 벤더에서 count 쿼리 생성/중복 이슈가 생길 수 있습니다.
    //  필요 시 @EntityGraph로 대체하거나, 목록과 count를 분리하는 방식도 고려하세요.
    /**
     * 조건부(옵션) 필터링 + 사용자 연관 로딩 + 최신순 정렬
     *
     * JPQL에서 파라미터가 null일 경우 해당 조건을 무시하도록 OR 비교를 사용했습니다.
     * - (:weather IS NULL OR t.weather = :weather)
     * - (:startDate IS NULL OR t.modifiedAt >= :startDate)
     * - (:endDate IS NULL OR t.modifiedAt <= :endDate)
     *
     * LEFT JOIN FETCH t.user:
     *  - N+1 문제를 피하기 위해 Todo와 연관된 사용자 정보를 함께 가져옵니다.
     *  - Page 반환 시 FETCH JOIN은 일부 JPA 구현에서 제약이 있으므로,
     *    사용할 JPA 구현체/버전에 따라 성능/동작을 확인하세요.
     *
     * 정렬: modifiedAt DESC
     */
        @Query("""
            SELECT t
            FROM Todo t
            LEFT JOIN FETCH t.user u
            WHERE (:weather IS NULL OR t.weather = :weather)
            AND (:startDate IS NULL OR t.modifiedAt >= :startDate)
            AND (:endDate IS NULL OR t.modifiedAt <= :endDate)
            ORDER BY t.modifiedAt DESC
            """)

//    @Query("SELECT t FROM Todo t JOIN FETCH t.user u "
//            + "WHERE (:weather IS NULL OR t.weather = :weather) "
//            + "AND (:startDate IS NULL OR t.modifiedAt >= :startDate) "
//            + "AND (:endDate IS NULL OR t.modifiedAt <= :endDate) "
//            + "ORDER BY t.modifiedAt DESC")

    Page<Todo> findByConditions(
            @Param("weather") String weather,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
}
