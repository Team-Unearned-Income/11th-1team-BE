package org.example.knockin.life.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.knockin.life.dto.ModifyProfileLifeStyleDto;
import org.example.knockin.life.service.impl.MemberLifePatternService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LifestyleUpdateService {
    private final MemberLifePatternService memberLifePatternService;

    @Transactional
    public boolean saveLifestyle(Long memberId, List<Long> lifestyleIds) {
        return !memberLifePatternService.saveMemberLifePatterns(memberId, lifestyleIds).isEmpty();
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public boolean modifyLifestyle(ModifyProfileLifeStyleDto.Request request, Long memberId) {
        memberLifePatternService.modifyLifeStyle(request, memberId);
        memberLifePatternService.modifyLifeStyleLog(memberId);
        return true;
    }

    public boolean hasLifestyle(Long memberId) {
        return memberLifePatternService.isExistsLifeStyle(memberId);
    }
}
