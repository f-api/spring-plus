package org.example.expert.domain.todo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.expert.domain.comment.entity.Comment;
import org.example.expert.domain.common.entity.Timestamped;
import org.example.expert.domain.manager.entity.Manager;
import org.example.expert.domain.user.entity.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Todo 엔티티
 * - 생성한 사용자(user)를 기본 담당자(assignee)로 자동 지정
 * - 생성 시 생성자를 통해 managers 컬렉션에 생성자 본인을 Manager로 자동 등록
 */
@Getter
@Entity
@NoArgsConstructor
@Table(name = "todos")
public class Todo extends Timestamped {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String contents;
    private String weather;

    /**
     * 할 일을 생성한 유저
     * - null 금지
     * - 지연 로딩: 필요할 때만 로딩
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * 현재 담당자(Assignee)
     * - 기본적으로 생성자(user)로 자동 지정됨 (생성자 로직 참고)
     * - MERGE만 전파: 담당자 교체 시 병합만 전파하고, 불필요한 영속성 전파를 최소화
     */
    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.MERGE)
    @JoinColumn(name = "assignee_id", nullable = false)
    private User assignee;

    /**
     * 댓글 목록
     * - Todo 삭제 시 관련 댓글도 함께 삭제 (REMOVE 전파)
     * - mappedBy="todo": Comment.todo가 연관관계 주인
     */
    @OneToMany(mappedBy = "todo", cascade = CascadeType.REMOVE)
    private List<Comment> comments = new ArrayList<>();

    /**
     * 담당자(Manager) 목록
     * - 생성 시 생성자를 만든 유저를 자동으로 Manager로 추가
     * - PERSIST, REMOVE 전파:
     *   - Todo 저장 시 새로운 Manager 엔티티도 함께 저장
     *   - Todo 삭제 시 관련 Manager 엔티티도 함께 삭제
     * - mappedBy="todo": Manager.todo가 연관관계 주인
     */

    // TODO 할 일을 새로 저장할 시, 할 일을 생성한 유저는 담당자로 자동 등록되어야 합니다.
    @OneToMany(mappedBy = "todo", cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    private List<Manager> managers = new ArrayList<>();

    /**
     * 비즈니스 생성자
     * - 생성자(user)를 곧바로 담당자(assignee)로 설정
     * - managers 컬렉션에도 (user, this) 형태의 Manager를 추가하여 자동 등록
     *
     * 주의:
     * - 양방향 연관관계(Manager.todo, Manager.user)가 있다면
     *   헬퍼 메서드(addManager 등)를 통해 양쪽에 모두 세팅해 주는 것이 안전.
     */
    public Todo(String title, String contents, String weather, User user) {
        this.title = title;
        this.contents = contents;
        this.weather = weather;
        this.user = user;
        this.assignee = user;                                // 생성자 본인을 기본 담당자로 설정
        this.managers.add(new Manager(user, this));     // 생성자 본인을 Manager로 자동 등록
    }

    // JPA를 위한 기본 생성자
//    protected Todo() {}
}
