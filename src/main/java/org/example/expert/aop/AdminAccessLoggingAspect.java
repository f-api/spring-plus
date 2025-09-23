package org.example.expert.aop;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AdminAccessLoggingAspect {

    // 현재 요청 컨텍스트에 접근하기 위해 주입되는 HttpServletRequest
    private final HttpServletRequest request;

    // TODO - `UserAdminController` 클래스의 `changeUserRole()` 메소드가 실행 전 동작해야해요.
    // TODO - `AdminAccessLoggingAspect` 클래스에 있는 AOP가 개발 의도에 맞도록 코드를 수정해주세요.

    // 참고 : UserAdminController.changeUserRole(..) 메소드가 "실행된 이후"에 동작
    //
    // - execution(* ...UserAdminController.changeUserRole(..))
    //   : 반환타입 무관(*), 패키지/클래스 경로 일치, 메소드명 changeUserRole,
    //     파라미터 시그니처 무관(..) 인 포인트컷 표현식
    //
    // ⚠ 의도가 "실행 전" 로그라면 @After 대신 @Before 어노테이션을 사용

    // TODO @After 대신 @Before
    @Before("execution(* org.example.expert.domain.user.controller.UserAdminController.changeUserRole(..))")
    public void logAfterChangeUserRole(JoinPoint joinPoint) {

        // 인증/인가 필터나 인터셉터에서 미리 넣어둔 userId를 꺼냅니다.
        // 없을 수 있으므로 NPE를 피하려고 String.valueOf(...) 사용
        String userId = String.valueOf(request.getAttribute("userId"));

        // 요청 URL (예: /api/admin/users/{id}/role)
        String requestUrl = request.getRequestURI();
        LocalDateTime requestTime = LocalDateTime.now();

        log.info("Admin Access Log - User ID: {}, Request Time: {}, Request URL: {}, Method: {}",
                userId, requestTime, requestUrl, joinPoint.getSignature().getName());

        // 실제 로깅 예시 (로거는 클래스 필드로 주입/정의되어 있다고 가정)
        // log.info("[ADMIN-ACCESS] method={} userId={} url={}",
        //          joinPoint.getSignature().toShortString(), userId, requestUrl);

        // 참고:
        // - joinPoint.getSignature()로 어떤 메소드가 호출되었는지 확인 가능
        // - 추가로 request.getMethod()로 HTTP 메소드(GET/POST/PUT 등)도 수집 가능
        // - 필요 시 예외 여부/소요시간 등을 Around 어드바이스로 확장 가능
    }
}
