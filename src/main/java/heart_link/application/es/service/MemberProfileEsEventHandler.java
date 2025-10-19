package heart_link.application.es.service;

import heart_link.application.es.data.MemberProfileDocument;
import heart_link.application.es.data.MemberSignedUpEvent;
import heart_link.application.matching.repository.MemberProfileEsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class MemberProfileEsEventHandler {

    private final MemberProfileEsRepository memberProfileEsRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(MemberSignedUpEvent event) {
        MemberProfileDocument document = MemberProfileDocument.from(
                event.member(),
                event.interestTags(),
                event.location(),
                event.savedImages()
        );
        memberProfileEsRepository.save(document);
    }

}
