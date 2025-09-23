package org.example.expert.domain.todo.repository;

import org.example.expert.domain.todo.entity.Todo;
import java.util.Optional;

// 커스텀 리포지토리 인터페이스: QueryDSL로 구현할 메서드 시그니처만 선언
public interface TodoRepositoryQuery {

    // Todo + 연관 사용자(User) 즉시 로딩(fetch join) 조회
    Optional<Todo> findByIdWithUser(Long todoId);
}