package heart_link.presentation.notice.api;

import heart_link.application.notice.service.NoticeService;
import heart_link.presentation.notice.data.request.NoticeRequest;
import heart_link.presentation.notice.data.response.NoticeResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notices")
@RequiredArgsConstructor

public class NoticeRestController {

    private final NoticeService noticeService;

    // 공지사항 조회
    @GetMapping
    public ResponseEntity<List<NoticeResponse>> getNotices() {
        return ResponseEntity.ok(noticeService.getAllNotices());
    }
    // 공지사항 등록
    @PostMapping("/create")
    public ResponseEntity<Void> createNotice(
            @Valid @RequestBody NoticeRequest request
    ) {
        noticeService.createNotice(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    // 공지사항 디테일 조회
    @GetMapping("/{id}")
    public ResponseEntity<NoticeResponse> getNoticeById(@PathVariable Long id) {
        NoticeResponse response = noticeService.getNoticeById(id);
        return ResponseEntity.ok(response);
    }


    // 공지사항 수정
    @PatchMapping("/{id}/update")
    public ResponseEntity<Void> updateNotice(@PathVariable Long id, @Valid @RequestBody NoticeRequest request) {
        noticeService.updateNotice(id, request);
        return ResponseEntity.ok().build();
    }

    // 공지사항 삭제
    @PatchMapping("/{id}/delete")
    public ResponseEntity<Void> deleteNotice(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return ResponseEntity.noContent().build();
    }
}
