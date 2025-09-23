package org.example.expert.domain.todo.service;

import lombok.RequiredArgsConstructor;
import org.example.expert.client.WeatherClient;
import org.example.expert.domain.common.dto.AuthUser;
import org.example.expert.domain.common.exception.InvalidRequestException;
import org.example.expert.domain.todo.dto.request.TodoSaveRequest;
import org.example.expert.domain.todo.dto.response.TodoResponse;
import org.example.expert.domain.todo.dto.response.TodoSaveResponse;
import org.example.expert.domain.todo.entity.Todo;
import org.example.expert.domain.todo.repository.TodoRepository;
import org.example.expert.domain.user.dto.response.UserResponse;
import org.example.expert.domain.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service                            // 비즈니스 로직을 담는 스프링 서비스 컴포넌트임을 표시
@RequiredArgsConstructor            // final 필드에 대한 생성자를 Lombok이 자동 생성(의존성 주입 간결화)
//@Transactional(readOnly = true)   // 클래스 기본 트랜잭션 설정: 기본은 읽기 전용(쓰기 메서드는 개별적으로 @Transactional로 오버라이드)
public class TodoService {

    private final TodoRepository todoRepository;    // JPA 리포지토리 의존성(생성자 주입)
    private final WeatherClient weatherClient;      // 외부/내부 날씨 조회용 클라이언트(확장: 투두 생성 시 날씨정보 활용 등)

    /**
     * Todo 저장(쓰기 트랜잭션 필요)
     * - 클래스 기본이 readOnly=true이므로, 여기서는 명시적으로 readOnly=false 트랜잭션을 시작
     * - 예외 발생 시 롤백, 정상 완료 시 커밋
     */
    @Transactional                  // <-- 쓰기 작업이므로 readOnly=false가 적용됨(기본값)
    public TodoSaveResponse saveTodo(AuthUser authUser, TodoSaveRequest todoSaveRequest) {
        User user = User.fromAuthUser(authUser);        // 인증 정보(AuthUser)를 실제 도메인 사용자 엔티티로 변환(불변/유효성 확보 목적)

        String weather = weatherClient.getTodayWeather();

        // 요청 DTO를 이용해 Todo 엔티티 생성/검증/연관관계 설정 등
        Todo newTodo = new Todo(
                todoSaveRequest.getTitle(),
                todoSaveRequest.getContents(),
                weather,
                user
        );
        Todo savedTodo = todoRepository.save(newTodo);

        // 응답 DTO 조립 및 반환
        return new TodoSaveResponse(
                savedTodo.getId(),
                savedTodo.getTitle(),
                savedTodo.getContents(),
                weather,
                new UserResponse(user.getId(), user.getEmail())
        );
    }

    /**
     * Todo 목록 조회(페이지네이션)
     * - 읽기 전용 트랜잭션(스냅샷 일관성, 불필요한 더티체킹 방지)
     * - 1 기반 페이지 인덱스를 0 기반(PageRequest)으로 변환
     */

    /**
     * Todo 목록 페이징 + 조건 필터링
     *
     * @param page  클라이언트 기준 1-based 페이지 번호
     * @param size  페이지 크기
     * @param weather 날씨 필터(null 허용)
     * @param startDate modifiedAt 시작 범위(null 허용)
     * @param endDate   modifiedAt 종료 범위(null 허용)
     *
     * 내부적으로 PageRequest.of는 0-based 이므로 page-1로 보정합니다.
     */
    @Transactional(readOnly = true)
    public Page<TodoResponse> getTodos(
            int page,
            int size,
            String weather,
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {
        // 스프링 데이터 JPA의 페이지 요청 객체(클라이언트는 1페이지부터, 내부는 0부터 시작)
        Pageable pageable = PageRequest.of(page - 1, size);

        // 필요 시 정렬/검색 조건 추가
        // 조건부 조회 (필터 파라미터가 null이면 해당 조건은 무시됨)
        Page<Todo> todos = todoRepository.findByConditions(weather, startDate, endDate, pageable);

        // 엔티티 -> 응답 DTO 매핑
        return todos.map(todo -> new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getContents(),
                todo.getWeather(),
                new UserResponse(todo.getUser().getId(), todo.getUser().getEmail()),
                todo.getCreatedAt(),
                todo.getModifiedAt()
        ));
    }

    /**
     * 단일 Todo 상세 조회
     * - 읽기 전용 트랜잭션
     * - N+1 예방을 위해 사용자까지 함께 로딩(findByIdWithUser)
     * - 존재하지 않으면 예외 던짐
     */
    // TODO JPQL로 작성된 findByIdWithUser 를 QueryDSL로 변경합니다.
    // 조회 전용 트랜잭션: 플러시/더티체킹 비용 최소화
    @Transactional(readOnly = true)
    public TodoResponse getTodo(long todoId) {
        // 사용자 연관까지 즉시/조인 로딩하도록 커스텀 리포지토리의 QueryDSL 메서드 호출 (fetch join으로 User까지 즉시 로딩)
        Todo todo = todoRepository.findByIdWithUser(todoId)
                // 조회 실패 시 클라이언트에 전달할 의미 있는 메시지로 변환
                .orElseThrow(() -> new InvalidRequestException("Todo not found"));

        User user = todo.getUser();

        // 엔티티 -> DTO 변환
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getContents(),
                todo.getWeather(),
                new UserResponse(user.getId(), user.getEmail()),
                todo.getCreatedAt(),
                todo.getModifiedAt()
        );
    }
}
