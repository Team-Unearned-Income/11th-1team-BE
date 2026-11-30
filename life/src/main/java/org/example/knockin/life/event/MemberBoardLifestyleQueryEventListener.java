package org.example.knockin.life.event;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.life.service.impl.MemberLifePatternService;
import org.example.knockin.life.service.impl.PreferenceConditionServiceImpl;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberBoardLifestyleQueryEventListener {
    private final MemberLifePatternService memberLifePatternService;
    private final PreferenceConditionServiceImpl preferenceConditionService;

    @EventListener
    public void handle(MemberBoardLifestyleQueryEvent event) {
        Long memberId = event.getMemberId();
        if (event.isEditForm()) {
            event.complete(new MemberBoardLifestyleQueryEvent.Details(
                    memberLifePatternService.findLifestyleRowsByMemberId(memberId),
                    preferenceConditionService.findConditionRowsByMemberId(memberId),
                    preferenceConditionService.findConditionWeightRowsByMemberId(memberId)));
        } else {
            List<Long> ids = List.of(memberId);
            event.complete(new MemberBoardLifestyleQueryEvent.Details(
                    memberLifePatternService.findMatchingRowByMemberIdsIn(ids),
                    preferenceConditionService.findRowByMemberIdsIn(ids),
                    preferenceConditionService.findWeightRowByMemberIdsIn(ids)));
        }
    }
}
