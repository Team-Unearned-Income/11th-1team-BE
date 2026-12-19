package org.example.knockin.member.repository.impl;

import static org.example.knockin.member.entity.QBasicInformation.basicInformation;

import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.example.knockin.member.entity.BasicInformation;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.repository.BasicInformationRepositoryCustom;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class BasicInformationRepositoryImpl implements BasicInformationRepositoryCustom {
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public boolean isExsitBasicInformation(Member member) {
        Long result = jpaQueryFactory.select(basicInformation.id).from(basicInformation).where(basicInformation.member.eq(member)).fetchFirst();
        return result != null;
    }

    @Override
    public Optional<BasicInformation> findLatestBasicInformation(Long memberId) {
        return Optional.ofNullable(jpaQueryFactory
                .selectFrom(basicInformation)
                .where(basicInformation.member.id.eq(memberId))
                .orderBy(basicInformation.id.desc())
                .fetchFirst()
        );
    }

    @Override
    public List<Long> findMemberIdsByNameContaining(String name) {
        return jpaQueryFactory.select(basicInformation.member.id).distinct()
                .from(basicInformation)
                .where(basicInformation.name.contains(name))
                .fetch();
    }
}
