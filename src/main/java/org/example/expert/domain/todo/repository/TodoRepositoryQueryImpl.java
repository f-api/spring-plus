package org.example.expert.domain.todo.repository;

// Q클래스 임포트 및 선언
import static org.example.expert.domain.todo.entity.QTodo.todo;
import static org.example.expert.domain.user.entity.QUser.user;

import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.example.expert.domain.todo.entity.Todo;

import java.util.Optional;

// 스프링이 자동으로 연결(네이밍 규칙: Repository 인터페이스명 + Impl)
@RequiredArgsConstructor
public class TodoRepositoryQueryImpl implements TodoRepositoryQuery {

    // QueryDSL 쿼리 생성기 (빈으로 주입)
    private final JPAQueryFactory queryFactory;

    @Override
    public Optional<Todo> findByIdWithUser(Long todoId) {
        // select-from-join-where를 타입 세이프하게 작성
        Todo result = queryFactory
                .select(todo)
                .from(todo)
                .leftJoin(todo.user, user)  // todo.user를 user 별칭으로 조인
                .fetchJoin()                // N+1 방지: 연관 엔티티를 한 번에 로딩
                .where(todo.id.eq(todoId))  // 기본키 조건
                .fetchOne();                // 0 또는 1건 반환

        return Optional.ofNullable(result);
    }
}
