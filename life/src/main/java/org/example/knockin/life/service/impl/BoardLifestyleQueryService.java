package org.example.knockin.life.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.life.event.MemberBoardLifestyleQueryEvent;
import org.example.knockin.life.service.impl.MemberLifePatternService;
import org.example.knockin.life.service.impl.PreferenceConditionServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BoardLifestyleQueryService {
    private final MemberLifePatternService memberLifePatternService;
    private final PreferenceConditionServiceImpl preferenceConditionService;

    @Transactional(readOnly = true)
    public MemberBoardLifestyleQueryEvent.Details findDetails(Long memberId, boolean editForm) {
        if (editForm) {
            return new MemberBoardLifestyleQueryEvent.Details(
                    memberLifePatternService.findLifestyleRowsByMemberId(memberId),
                    preferenceConditionService.findConditionRowsByMemberId(memberId),
                    preferenceConditionService.findConditionWeightRowsByMemberId(memberId));
        } else {
            List<Long> ids = List.of(memberId);
            return new MemberBoardLifestyleQueryEvent.Details(
                    memberLifePatternService.findMatchingRowByMemberIdsIn(ids),
                    preferenceConditionService.findRowByMemberIdsIn(ids),
                    preferenceConditionService.findWeightRowByMemberIdsIn(ids));
        }
    }
}
