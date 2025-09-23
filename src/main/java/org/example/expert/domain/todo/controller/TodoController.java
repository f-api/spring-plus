package org.example.expert.domain.todo.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.expert.domain.common.annotation.Auth;
import org.example.expert.domain.common.dto.AuthUser;
import org.example.expert.domain.todo.dto.request.TodoSaveRequest;
import org.example.expert.domain.todo.dto.response.TodoResponse;
import org.example.expert.domain.todo.dto.response.TodoSaveResponse;
import org.example.expert.domain.todo.service.TodoService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @PostMapping("/todos")
    public ResponseEntity<TodoSaveResponse> saveTodo(
            @Auth AuthUser authUser,
            @Valid @RequestBody TodoSaveRequest todoSaveRequest
    ) {
        return ResponseEntity.ok(todoService.saveTodo(authUser, todoSaveRequest));
    }

    /**
     * Todo 목록 조회
     *
     * 필터 파라미터는 모두 선택(optional)입니다.
     * - page: 1부터 시작하는 페이지 번호(내부적으로 0-based로 변환)
     * - size: 페이지 크기
     * - weather: 날씨 조건(예: "SUNNY"). null이면 필터링하지 않음
     * - startDate: 수정일(modifiedAt) 시작 범위. null이면 하한 없음
     * - endDate: 수정일(modifiedAt) 종료 범위. null이면 상한 없음
     *
     * 정렬: modifiedAt 기준 내림차순
     */
    @GetMapping("/todos")
    public ResponseEntity<Page<TodoResponse>> getTodos(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String weather,
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate
    ) {
        // Service에서 페이징/필터링을 처리하여 응답
        return ResponseEntity.ok(todoService.getTodos(page, size, weather, startDate, endDate));
    }

    // 단건 조회
    @GetMapping("/todos/{todoId}")
    public ResponseEntity<TodoResponse> getTodo(
            @PathVariable long todoId
    ) {
        return ResponseEntity.ok(todoService.getTodo(todoId));
    }
}
