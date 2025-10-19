package heart_link.presentation.admin.api;

import heart_link.application.admin.repository.entity.AdminEntity;
import heart_link.application.admin.service.AdminMemberService;
import heart_link.application.admin.service.AdminService;
import heart_link.application.report.repository.entity.ReportEntity;
import heart_link.application.report.service.ReportService;
import heart_link.infrastructure.provider.JwtProvider;
import heart_link.infrastructure.util.CookieUtil;
import heart_link.infrastructure.util.JwtUtil;
import heart_link.presentation.admin.data.request.AdminLoginRequest;
import heart_link.presentation.admin.data.request.MemberBanRequest;
import heart_link.presentation.admin.data.response.AdminMemberResponse;
import heart_link.presentation.admin.data.response.AdminUserItem;
import heart_link.presentation.admin.data.response.BanHistoryResponse;
import heart_link.presentation.report.data.response.ReportListItem;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminRestController {

    private final AdminService adminService;
    private final JwtProvider jwtProvider;
    private final AdminMemberService adminMemberService;
    private final CookieUtil cookieUtil;
    private final JwtUtil jwtUtil;
    private final ReportService reportService;

    // ✅ 1. 관리자 로그인 (role만 포함된 accessToken 발급)
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AdminLoginRequest request
    ) {
        // 이메일/비밀번호 인증
        AdminEntity adminEntity = adminService.authenticate(request.getEmail(), request.getPassword());
        // role 기반 토큰 생성
        String token = jwtProvider.generateAdminToken(adminEntity); // role만 포함된 JWT

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookieUtil.addAdminCookie(token).toString())
                .body(Map.of("message", "관리자 로그인 성공"));
    }




    // ✅ 3. 로그아웃 (선택 – 쿠키 삭제)
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookieUtil.deleteAdminToken(response).toString())
                .build();
    }

    @GetMapping("/users")
    public ResponseEntity<Page<AdminMemberResponse>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(adminMemberService.getMemberList(page, size));
    }



    @GetMapping("/check")
    public ResponseEntity<Map<String, Object>> checkAdminRole(HttpServletRequest request) {
        String token = jwtProvider.resolveToken(request);

        if (token == null || !jwtProvider.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("isAdmin", false));
        }

        String role = jwtProvider.getAdminRole(token);  // 이 함수 아래에서 설명
        boolean isAdmin = role != null && (role.equals("MANAGER") || role.equals("SUPER_ADMIN"));

        return ResponseEntity.ok(Map.of("isAdmin", isAdmin));
    }

    // ✅ 밴
    @PatchMapping("/members/{memberId}/ban")
    public ResponseEntity<?> banMember(
            @PathVariable Long memberId,
            @Valid @RequestBody MemberBanRequest memberBanRequest,
            HttpServletRequest request
    ) {
        String token = jwtProvider.resolveToken(request);
        Long adminId = jwtUtil.extractAdminId(token);

        adminMemberService.banMember(memberId, adminId, memberBanRequest.getReason(), memberBanRequest.getUntil());
        return ResponseEntity.ok("BAN_OK");
    }

    // ✅ 밴 해제
    @PatchMapping("/members/{memberId}/unban")
    public ResponseEntity<?> unbanMember(
            @PathVariable Long memberId,
            HttpServletRequest request
    ) {
        String token = jwtProvider.resolveToken(request);
        Long adminId = jwtUtil.extractAdminId(token);

        adminMemberService.unbanMember(memberId, adminId);
        return ResponseEntity.ok("UNBAN_OK");
    }

    /** 유저 밴 히스토리 조회 (UserBanInfoModal에서 사용) */
    @GetMapping("/members/{memberId}/ban-history")
    public ResponseEntity<List<BanHistoryResponse>> getBanHistory(
            @PathVariable Long memberId
    ) {
        return ResponseEntity.ok(adminMemberService.getBanHistory(memberId));
    }

    @GetMapping("/reports")
    public ResponseEntity<List<ReportEntity>> getReports() {
        return ResponseEntity.ok(reportService.getReports());
    }

    @GetMapping("/reports/{memberId}")
    public ResponseEntity<List<ReportListItem>> getReportByMemberId(
            @PathVariable Long memberId
    ) {
        return ResponseEntity.ok(reportService.getAllReportByMemberId(memberId));
    }


    @PatchMapping("reports/{id}/accept")
    public ReportListItem accept(@PathVariable Long id) {
        return reportService.accept(id);
    }

    @PatchMapping("reports/{id}/reject")
    public ReportListItem reject(@PathVariable Long id) {
        return reportService.reject(id);
    }

    @GetMapping("/userReportInfo")
    public ResponseEntity<Page<AdminUserItem>> listUsers(
            @PageableDefault(sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(adminMemberService.listUsers(pageable));
    }
}
