package org.example.expert.domain.todo.repository;

import static org.example.expert.domain.comment.entity.QComment.*;
import static org.example.expert.domain.manager.entity.QManager.*;
import static org.example.expert.domain.todo.entity.QTodo.*;
import static org.example.expert.domain.user.entity.QUser.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.example.expert.domain.todo.dto.response.TodoSearchResponse;
import org.example.expert.domain.todo.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPQLQueryFactory;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TodoRepositoryImpl implements TodoRepositoryCustom {
	private final JPQLQueryFactory queryFactory;

	@Override
	public Optional<Todo> findByIdWithUser(Long todoId) {
		Todo result = queryFactory.selectFrom(todo)
			.leftJoin(todo.user, user)
			.fetchJoin()
			.where(todo.id.eq(todoId))
			.fetchOne();

		return Optional.ofNullable(result);
	}

	@Override
	public Page<TodoSearchResponse> searchTodosByCondition(
		String title, String nickname, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable
	) {
		List<TodoSearchResponse> content = queryFactory.select(
				Projections.constructor(TodoSearchResponse.class, todo.title, manager.id.countDistinct(),
					comment.id.countDistinct()
				))
			.from(todo)
			.leftJoin(todo.managers, manager)
			.leftJoin(manager.user, user)
			.leftJoin(todo.comments, comment)
			.where(titleContains(title), nicknameContains(nickname),
				createdAfter(startDate), createdBefore(endDate))
			.groupBy(todo.id)
			.orderBy(todo.createdAt.desc())
			.offset(pageable.getOffset())
			.limit(pageable.getPageSize())
			.fetch();

		Long total = queryFactory
			.select(todo.countDistinct())
			.from(todo)
			.leftJoin(todo.managers, manager)
			.leftJoin(manager.user, user)
			.where(titleContains(title), nicknameContains(nickname),
				createdAfter(startDate), createdBefore(endDate))
			.fetchOne();

		return new PageImpl<>(content, pageable, total == null ? 0 : total);
	}

	private BooleanExpression titleContains(String keyword) {
		return keyword != null ? todo.title.contains(keyword) : null;
	}

	private BooleanExpression nicknameContains(String nickname) {
		return nickname != null ? manager.user.nickname.contains(nickname) : null;
	}

	private BooleanExpression createdAfter(LocalDateTime start) {
		return start != null ? todo.createdAt.goe(start) : null;
	}

	private BooleanExpression createdBefore(LocalDateTime end) {
		return end != null ? todo.createdAt.lt(end) : null;
	}
}
