package heart_link.application.report.repository;

import heart_link.application.report.enums.ReportStatus;
import heart_link.application.report.repository.entity.ReportEntity;
import heart_link.presentation.report.data.response.ReportListItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReportRepository extends JpaRepository<ReportEntity, Long> {


    @Query("""
              select r.memberId as memberId,
                     sum(case when r.status = heart_link.application.report.enums.ReportStatus.ACCEPTED then 1 else 0 end) as acc,
                     sum(case when r.status = heart_link.application.report.enums.ReportStatus.PENDING  then 1 else 0 end) as pend
              from ReportEntity r
              where r.memberId in :ids
              group by r.memberId
            """)
    List<CountsRow> countAcceptedAndPendingByMemberIds(@Param("ids") List<Long> ids);

    interface CountsRow {
        Long getMemberId();

        Long getAcc();

        Long getPend();
    }

    @Query("""
              select new heart_link.presentation.report.data.response.ReportListItem(
                r.id,
                r.status,
                r.reportType,
                r.memberId, reporter.name,
                r.targetId, target.name,
                r.chatroomId,
                r.content,
                r.createdAt,
                r.reportedAt
              )
              from ReportEntity r
              left join heart_link.application.member.repository.entity.MemberEntity reporter
                   on reporter.id = r.memberId
              left join heart_link.application.member.repository.entity.MemberEntity target
                   on target.id = r.targetId
              where r.memberId = :memberId
              order by r.id desc
            """)
    List<ReportListItem> findListWithName(@Param("memberId") Long memberId);


    // 단건 상세가 필요하면 id로도 동일 패턴 사용 가능
    @Query("""
                select new heart_link.presentation.report.data.response.ReportListItem(
                    r.id,
                    r.status,
                    r.reportType,
                    r.memberId, reporter.name,
                    r.targetId, target.name,
                    r.chatroomId,
                    r.content,
                    r.createdAt,
                    r.reportedAt
                )
                from ReportEntity r
                left join heart_link.application.member.repository.entity.MemberEntity reporter
                    on reporter.id = r.memberId
                left join heart_link.application.member.repository.entity.MemberEntity target
                    on target.id   = r.targetId
                where r.id = :id
            """)
    ReportListItem findDetailWithNames(@Param("id") Long id);

    long countByTargetIdAndStatus(Long targetId, ReportStatus status);


}


