package heart_link.application.mypage.service;

import heart_link.application.es.data.MemberProfileDocument;
import heart_link.application.es.service.MemberProfileEsService;
import heart_link.application.matching.repository.MemberProfileEsRepository;
import heart_link.application.member.repository.InterestRepository;
import heart_link.application.member.repository.MemberRepository;
import heart_link.application.member.repository.entity.MemberEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class MyPageServiceTest {


    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private InterestRepository interestRepository;

    @Autowired
    private MemberProfileEsService memberProfileEsService;
    @Autowired
    private MyPageService myPageService;

    @Autowired
    private MemberProfileEsRepository memberProfileEsRepository;


    @Test
    @Transactional
    void updateInterests_ShouldUpdateEsDocumentWithNewTags() {
        MemberEntity byId = memberRepository.findById(1L)
                .orElseThrow(null);

        List<String> interests = myPageService.getInterests(byId.getId());


        // when - 관심사를 '운동'으로 변경
        interests.set(0, "축구");
        myPageService.updateInterests(byId.getId(), interests);

        // then - Elasticsearch에 잘 저장되었는지 확인
        MemberProfileDocument document = memberProfileEsRepository.findById(byId.getId()).orElseThrow();

        String first = document.interests().get(0);
        assertThat(first.equals("축구"));
        assertThat(document.memberId()).isEqualTo(byId.getId());
    }

}