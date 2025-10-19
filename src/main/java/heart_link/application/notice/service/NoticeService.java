package heart_link.application.notice.service;

import heart_link.application.notice.enums.Status;
import heart_link.application.notice.repository.NoticeRepository;
import heart_link.application.notice.repository.entity.NoticeEntity;
import heart_link.presentation.notice.data.request.NoticeRequest;
import heart_link.presentation.notice.data.response.NoticeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // ⬅️ Spring 사용!

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // ⬅️ 클래스 기본은 조회 전용
public class NoticeService {

    private final NoticeRepository noticeRepository;

    @Transactional // ⬅️ 쓰기 작업만 readOnly 해제
    public void createNotice(NoticeRequest noticeReq) {
        noticeRepository.save(new NoticeEntity().toEntity(noticeReq));
    }

    public NoticeResponse getNoticeById(Long id) {
        NoticeEntity notice = noticeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 공지사항이 존재하지 않습니다."));
        return NoticeResponse.from(notice);
    }

    public List<NoticeResponse> getAllNotices() {
        return noticeRepository.findByStatus(Status.ACTIVE).stream()
                .map(NoticeResponse::from)
                .toList();
    }

    @Transactional // ⬅️ 쓰기 컨텍스트
    public void updateNotice(Long id, NoticeRequest request) {
        NoticeEntity notice = noticeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("공지사항을 찾을 수 없습니다."));

        notice.update(request.getTitle(), request.getContent());
    }

    @Transactional // ⬅️ 쓰기 컨텍스트
    public void deleteNotice(Long id) {
        NoticeEntity notice = noticeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("공지사항을 찾을 수 없습니다."));
        notice.delete();
    }
}
