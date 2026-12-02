package org.example.knockin.util.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.agreement.event.MemberAgreementEvent;
import org.example.knockin.verification.dto.MyVerificationListDto;
import org.example.knockin.verification.event.MemberVerificationListQueryEvent;
import org.example.knockin.board.dto.MyBoardListDto;
import org.example.knockin.board.event.MemberBoardListQueryEvent;
import org.example.knockin.member.dto.ModifyProfileAllDto;
import org.example.knockin.member.dto.ModifyProfileBasicDto;
import org.example.knockin.member.dto.ProfileVisibilityDto;
import org.example.knockin.member.dto.SaveProfileAllDto;
import org.example.knockin.member.dto.SaveProfileBasicDto;
import org.example.knockin.member.entity.BasicInformationFile;
import org.example.knockin.member.service.impl.BasicInformationServiceImpl;
import org.example.knockin.member.service.impl.MemberPrivacyServiceImpl;
import org.example.knockin.member.service.impl.MemberServiceImpl;
import org.example.knockin.meta.event.ProfileImageSaveEvent;
import org.example.knockin.member.entity.BasicInformation;
import org.example.knockin.member.entity.Member;
import org.example.knockin.member.entity.MemberPrivacy;
import org.example.knockin.member.entity.MemberPrivacyType;
import org.example.knockin.global.exception.AuthErrorCode;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.OnBoardErrorCode;
import org.example.knockin.life.event.MemberLifestyleEvent;
import org.example.knockin.life.event.MemberPreferencesEvent;
import org.example.knockin.life.dto.ModifyPreferencesAllDto;
import org.example.knockin.life.dto.ModifyPreferencesConditionsDto;
import org.example.knockin.life.dto.ModifyPreferencesLifeStyleDto;
import org.example.knockin.life.dto.ModifyProfileLifeStyleDto;
import org.example.knockin.life.dto.MyPreferencesAllDto;
import org.example.knockin.life.dto.MyProfileAllDto;
import org.example.knockin.life.dto.SavePreferencesAllDto;
import org.example.knockin.life.dto.SavePreferencesConditionsDto;
import org.example.knockin.life.dto.SavePreferencesLifeStyleDto;
import org.example.knockin.life.dto.SaveProfileLifeStyleDto;
import org.example.knockin.mate.event.MemberHasRoommateQueryEvent;
import org.example.knockin.room.dto.ModifyProfileRoomInfoDto;
import org.example.knockin.room.dto.SaveProfileRoomInfoDto;
import org.example.knockin.room.event.MemberRoomProfileEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OnBoardingServiceImpl {
    private final BasicInformationServiceImpl basicInformationService;
    private final MemberServiceImpl memberService;
    private final MemberPrivacyServiceImpl memberPrivacyService;
    private final ApplicationEventPublisher eventPublisher;

    private String resolveName(String name) {
        if (StringUtils.hasText(name)) {
            return name;
        }
        return "유저_" + UUID.randomUUID().toString().substring(0, 6);
    }

    @Transactional
    public BasicInformation saveBasicInfo(SaveProfileBasicDto.Request request, Member member) {
        String resolvedName = StringUtils.hasText(member.getName()) ? member.getName() : resolveName(request.getName());
        String resolvedEmail = StringUtils.hasText(member.getEmail()) ? member.getEmail() : request.getEmail();

        List<BasicInformation> existing = basicInformationService.findByMember(member);
        if (!existing.isEmpty()) {
            BasicInformation basicInformation = existing.getFirst();
            ModifyProfileBasicDto.Request modifyRequest = ModifyProfileBasicDto.Request.builder()
                    .name(resolvedName)
                    .birth(request.getBirth())
                    .gender(request.getGender())
                    .email(resolvedEmail)
                    .build();
            basicInformation.modifyBasicInformation(modifyRequest);
            return basicInformation;
        }
        BasicInformation basicInformation = BasicInformation.builder().member(member).name(resolvedName).birth(request.getBirth()).gender(request.getGender()).email(resolvedEmail).build();
        return basicInformationService.save(basicInformation);
    }

    @Transactional
    public SaveProfileBasicDto.Response saveBasicInfoLogic(SaveProfileBasicDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));
        if(ObjectUtils.isEmpty(saveBasicInfo(request, member))) throw new BusinessException(OnBoardErrorCode.ONBOARD_BASIC_SAVE_ERROR);
        if (!new MemberAgreementEvent.Save(memberId, request.getTerms()).publish(eventPublisher)) {
            throw new BusinessException(OnBoardErrorCode.ONBOARD_TERM_SAVE_ERROR);
        }
        saveOrUpdateState(member);
        return SaveProfileBasicDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public SaveProfileLifeStyleDto.Response saveLifeStyleLogic(SaveProfileLifeStyleDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));
        if (!new MemberLifestyleEvent.Save(memberId, request.getLifestyles()).publish(eventPublisher)) {
            throw new BusinessException(OnBoardErrorCode.ONBOARD_LIFE_STYLE_SAVE_ERROR);
        }
        saveOrUpdateState(member);
        return SaveProfileLifeStyleDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public SaveProfileRoomInfoDto.Response saveRoomInfoLogic(SaveProfileRoomInfoDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));
        if (!new MemberRoomProfileEvent.Save(memberId, request).publish(eventPublisher)) {
            throw new BusinessException(OnBoardErrorCode.ONBOARD_ROOM_INFO_SAVE_ERROR);
        }
        saveOrUpdateState(member);
        return SaveProfileRoomInfoDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public SaveProfileAllDto.Response saveAll(SaveProfileAllDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));

        SaveProfileBasicDto.Request basicRequest = SaveProfileBasicDto.Request.builder()
                .name(request.getName())
                .birth(request.getBirth())
                .gender(request.getGender())
                .email(request.getEmail())
                .terms(request.getTerms())
                .build();

        SaveProfileLifeStyleDto.Request lifeStyleRequest = SaveProfileLifeStyleDto.Request.builder()
                .lifestyles(request.getLifestyles())
                .build();

        SaveProfileRoomInfoDto.Request roomInfoRequest = SaveProfileRoomInfoDto.Request.builder()
                .type(request.getType())
                .minDeposit(request.getMinDeposit())
                .maxDeposit(request.getMaxDeposit())
                .minMounthRent(request.getMinMounthRent())
                .maxMounthRent(request.getMaxMounthRent())
                .comeEnableAt(request.getComeEnableAt())
                .region(request.getRegion())
                .roomProfile(request.getRoomProfile())
                .deposit(request.getDeposit())
                .mounthRent(request.getMounthRent())
                .isComeableAtNegotiable(request.isComeableAtNegotiable())
                .build();

        if(ObjectUtils.isEmpty(saveBasicInfo(basicRequest, member))) throw new BusinessException(OnBoardErrorCode.ONBOARD_BASIC_SAVE_ERROR);
        if (!new MemberAgreementEvent.Save(memberId, basicRequest.getTerms()).publish(eventPublisher)) {
            throw new BusinessException(OnBoardErrorCode.ONBOARD_TERM_SAVE_ERROR);
        }
        if (!new MemberLifestyleEvent.Save(memberId, lifeStyleRequest.getLifestyles()).publish(eventPublisher)) {
            throw new BusinessException(OnBoardErrorCode.ONBOARD_LIFE_STYLE_SAVE_ERROR);
        }
        if (!new MemberRoomProfileEvent.Save(memberId, roomInfoRequest).publish(eventPublisher)) {
            throw new BusinessException(OnBoardErrorCode.ONBOARD_ROOM_INFO_SAVE_ERROR);
        }
        saveOrUpdateState(member);

        return SaveProfileAllDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public void modifyBasicInfo(ModifyProfileBasicDto.Request request, Member member) {
        BasicInformation basicInformation = basicInformationService.findByMember(member).getFirst();
        basicInformation.modifyBasicInformation(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public void modifyBasicInfo(ModifyProfileBasicDto.Request request, Member member, MultipartFile file) {
        BasicInformation basicInformation = basicInformationService.findByMember(member).getFirst();
        basicInformation.modifyBasicInformation(request);

        if (file != null && !file.isEmpty()) {
            Long fileId = new ProfileImageSaveEvent(file).publish(eventPublisher);
            BasicInformationFile basicInformationFile = basicInformationService.findBasicInformationFile(basicInformation);
            if (basicInformationFile != null) {
                basicInformationFile.modifyFile(fileId);
            } else {
                basicInformationService.save(BasicInformationFile.builder()
                        .fileId(fileId)
                        .basicInformation(basicInformation)
                        .build());
            }
        }
    }

    @Transactional
    public ModifyProfileBasicDto.Response modifyBasicInfoLogic(ModifyProfileBasicDto.Request request, Long memberId, MultipartFile file) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));

        modifyBasicInfo(request, member, file);
        new MemberAgreementEvent.Modify(memberId, request.getTerms()).publish(eventPublisher);

        return ModifyProfileBasicDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public ModifyProfileLifeStyleDto.Response modifyLifeStyleLogic(ModifyProfileLifeStyleDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));
        new MemberLifestyleEvent.Modify(member.getId(), request).publish(eventPublisher);
        return ModifyProfileLifeStyleDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public ModifyProfileRoomInfoDto.Response modifyRoomInfoLogic(ModifyProfileRoomInfoDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));
        new MemberRoomProfileEvent.Modify(member.getId(), request).publish(eventPublisher);
        return ModifyProfileRoomInfoDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public ModifyProfileAllDto.Response modifyAll(ModifyProfileAllDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));

        ModifyProfileBasicDto.Request basicRequest = ModifyProfileBasicDto.Request.builder()
                .name(request.getName())
                .birth(request.getBirth())
                .gender(request.getGender())
                .email(request.getEmail())
                .terms(request.getTerms())
                .build();

        List<ModifyProfileLifeStyleDto.Request.LifeStyleInfo> mappedLifestyles = request.getLifestyles().stream()
                .map(info -> {
                    ModifyProfileLifeStyleDto.Request.LifeStyleInfo targetInfo = new ModifyProfileLifeStyleDto.Request.LifeStyleInfo();
                    targetInfo.setId(info.getId());
                    targetInfo.setLifestyleId(info.getLifestyleId());
                    return targetInfo;
                }).toList();

        ModifyProfileLifeStyleDto.Request lifeStyleRequest = ModifyProfileLifeStyleDto.Request.builder()
                .lifestyles(mappedLifestyles)
                .build();

        ModifyProfileRoomInfoDto.Request roomInfoRequest = ModifyProfileRoomInfoDto.Request.builder()
                .type(request.getType())
                .minDeposit(request.getMinDeposit())
                .maxDeposit(request.getMaxDeposit())
                .minMounthRent(request.getMinMounthRent())
                .maxMounthRent(request.getMaxMounthRent())
                .comeEnableAt(request.getComeEnableAt())
                .isComeableAtNegotiable(request.isComeableAtNegotiable())
                .region(request.getRegion())
                .roomProfile(request.getRoomProfile())
                .deposit(request.getDeposit())
                .mounthRent(request.getMounthRent())
                .build();

        modifyBasicInfo(basicRequest, member);
        new MemberAgreementEvent.Modify(memberId, basicRequest.getTerms()).publish(eventPublisher);
        new MemberLifestyleEvent.Modify(member.getId(), lifeStyleRequest).publish(eventPublisher);
        new MemberRoomProfileEvent.Modify(member.getId(), roomInfoRequest).publish(eventPublisher);

        return ModifyProfileAllDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public List<Long> savePreferenceLifeStyle(SavePreferencesLifeStyleDto.Request request, Member member) {
        return new MemberPreferencesEvent.SaveLifestyle(member.getId(), request.getLifestyles()).publish(eventPublisher);
    }

    @Transactional
    public List<Long> savePreferenceLifeStyleLog(SavePreferencesLifeStyleDto.Request request, Member member) {
        return new MemberPreferencesEvent.SaveLifestyleLog(member.getId(), request.getLifestyles()).publish(eventPublisher);
    }

    @Transactional
    public SavePreferencesLifeStyleDto.Response savePreferenceLifeStyleLogic(SavePreferencesLifeStyleDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));

        if(savePreferenceLifeStyle(request, member).isEmpty()) throw new BusinessException(OnBoardErrorCode.ONBOARD_PREFERENCE_STEP1_SAVE_ERROR);
        if(savePreferenceLifeStyleLog(request, member).isEmpty()) throw new BusinessException(OnBoardErrorCode.ONBOARD_PREFERENCE_STEP1_LOG_SAVE_ERROR);

        return SavePreferencesLifeStyleDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public List<Long>  savePreferenceCondition(SavePreferencesConditionsDto.Request request, Member member) {
        return new MemberPreferencesEvent.SaveConditions(member.getId(), request.getConditions()).publish(eventPublisher);
    }

    @Transactional
    public List<Long>  savePreferenceConditionLog(SavePreferencesConditionsDto.Request request, Member member) {
        return new MemberPreferencesEvent.SaveConditionsLog(member.getId(), request.getConditions()).publish(eventPublisher);
    }

    @Transactional
    public SavePreferencesConditionsDto.Response savePreferenceConditionLogic(SavePreferencesConditionsDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));

        if(savePreferenceCondition(request, member).isEmpty()) throw new BusinessException(OnBoardErrorCode.ONBOARD_PREFERENCE_STEP2_SAVE_ERROR);
        if(savePreferenceConditionLog(request, member).isEmpty()) throw new BusinessException(OnBoardErrorCode.ONBOARD_PREFERENCE_STEP2_LOG_SAVE_ERROR);

        return SavePreferencesConditionsDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public SavePreferencesAllDto.Response savePreferenceAll(SavePreferencesAllDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));

        SavePreferencesLifeStyleDto.Request lifeStyleRequest = new SavePreferencesLifeStyleDto.Request(request.getLifestyles());
        SavePreferencesConditionsDto.Request conditionRequest = new SavePreferencesConditionsDto.Request(request.getConditions());

        if(savePreferenceLifeStyle(lifeStyleRequest, member).isEmpty()) throw new BusinessException(OnBoardErrorCode.ONBOARD_PREFERENCE_STEP1_SAVE_ERROR);
        if(savePreferenceLifeStyleLog(lifeStyleRequest, member).isEmpty()) throw new BusinessException(OnBoardErrorCode.ONBOARD_PREFERENCE_STEP1_LOG_SAVE_ERROR);
        if(savePreferenceCondition(conditionRequest, member).isEmpty()) throw new BusinessException(OnBoardErrorCode.ONBOARD_PREFERENCE_STEP2_SAVE_ERROR);
        if(savePreferenceConditionLog(conditionRequest, member).isEmpty()) throw new BusinessException(OnBoardErrorCode.ONBOARD_PREFERENCE_STEP2_LOG_SAVE_ERROR);

        return SavePreferencesAllDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public ModifyPreferencesLifeStyleDto.Response modifyPreLifeStyleLogic(ModifyPreferencesLifeStyleDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));

        new MemberPreferencesEvent.ModifyLifestyle(member.getId(), request).publish(eventPublisher);

        return ModifyPreferencesLifeStyleDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public ModifyPreferencesConditionsDto.Response modifyPreConditionLogic(ModifyPreferencesConditionsDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));

        new MemberPreferencesEvent.ModifyConditions(member.getId(), request.getConditions()).publish(eventPublisher);

        return ModifyPreferencesConditionsDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    @Transactional
    public ModifyPreferencesAllDto.Response modifyPreAll(ModifyPreferencesAllDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));

        ModifyPreferencesLifeStyleDto.Request lifeStyleRequest = ModifyPreferencesLifeStyleDto.Request.builder().lifestyles(request.getLifestyles()).build();
        ModifyPreferencesConditionsDto.Request conditionRequest = ModifyPreferencesConditionsDto.Request.builder().conditions(request.getConditions()).build();

        new MemberPreferencesEvent.ModifyLifestyle(member.getId(), lifeStyleRequest).publish(eventPublisher);
        new MemberPreferencesEvent.ModifyConditions(member.getId(), conditionRequest.getConditions()).publish(eventPublisher);

        return ModifyPreferencesAllDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public MyProfileAllDto.Response findProfileAll(Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));
        return memberService.findProfileAll(member);
    }

    public MyPreferencesAllDto.Response findPreAll(Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));
        return memberService.findPreAll(member);
    }

    @Transactional
    public ProfileVisibilityDto.Response changeProfileStatus(ProfileVisibilityDto.Request request, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));

        if (new MemberHasRoommateQueryEvent(member.getId()).publish(eventPublisher)) {
            throw new BusinessException(OnBoardErrorCode.ONBOARD_PROFILE_STATE_CHANGE_ERROR);
        }
        memberPrivacyService.findByMemberId(memberId).getFirst().changeState(request.getStatus());

        return ProfileVisibilityDto.Response.builder().updatedAt(LocalDateTime.now()).build();
    }

    public MyBoardListDto.Response findMyBoardList(Pageable pageable, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));
        return MyBoardListDto.Response.builder()
                .boards(new MemberBoardListQueryEvent(pageable, member).publish(eventPublisher)).build();
    }

    @Transactional
    public void saveOrUpdateState(Member member) {
        MemberPrivacyType targetType = isOnboarding(member) ? MemberPrivacyType.PUBLIC : MemberPrivacyType.PRIVATE;

        List<MemberPrivacy> privacyList = memberPrivacyService.findByMember(member);
        if (!privacyList.isEmpty()) {
            privacyList.getFirst().changeState(targetType);
        }
        else {
            memberPrivacyService.save(MemberPrivacy.builder().member(member).type(targetType).build());
        }
    }

    private boolean isOnboarding(Member member) {
        Long memberId = member.getId();

        return new MemberRoomProfileEvent.Exists(memberId).publish(eventPublisher)
                & new MemberLifestyleEvent.Exists(memberId).publish(eventPublisher)
                & basicInformationService.existsMemberId(memberId);
    }

    public MyProfileAllDto.Response.UserInfo findProfileInfo(Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));
        return memberService.findProfileInfo(member);
    }

    public MyVerificationListDto.Response findVerificationList(Pageable pageable, Long memberId) {
        Member member = memberService.findById(memberId).orElseThrow(() -> new BusinessException(AuthErrorCode.MEMBER_NOT_FOUND));
        return new MemberVerificationListQueryEvent(pageable, member.getId()).publish(eventPublisher);
    }
}
