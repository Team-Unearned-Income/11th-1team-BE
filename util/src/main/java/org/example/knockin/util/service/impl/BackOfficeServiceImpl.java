package org.example.knockin.util.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.knockin.agreement.dto.BoTermsDetailDto;
import org.example.knockin.agreement.dto.BoTermsDto;
import org.example.knockin.agreement.dto.BoTermsListDto;
import org.example.knockin.agreement.dto.BoTypeTermsDto;
import org.example.knockin.agreement.dto.BoTypeTermsListDto;
import org.example.knockin.agreement.event.AgreementBackOfficeEvents;
import org.example.knockin.alarm.event.NoticeBackOfficeEvents;
import org.example.knockin.board.dto.BoBoardDeleteDto;
import org.example.knockin.board.dto.BoBoardDetailDto;
import org.example.knockin.board.dto.BoBoardListDto;
import org.example.knockin.board.event.BoardBackOfficeEvents;
import org.example.knockin.declaration.dto.BoReportDoneListDto;
import org.example.knockin.declaration.dto.BoReportHiddenDto;
import org.example.knockin.declaration.dto.BoReportNoActionDto;
import org.example.knockin.declaration.dto.BoReportSuspendedDto;
import org.example.knockin.declaration.dto.BoReportWaitListDto;
import org.example.knockin.declaration.event.DeclarationBackOfficeEvents;
import org.example.knockin.inquiry.dto.BoInquiryDetailDto;
import org.example.knockin.inquiry.dto.BoInquiryListDto;
import org.example.knockin.inquiry.dto.BoInquiryReplyDto;
import org.example.knockin.inquiry.event.InquiryBackOfficeEvents;
import org.example.knockin.life.dto.BoLifeStylePatternDetailDto;
import org.example.knockin.life.dto.BoLifeStylePatternDto;
import org.example.knockin.life.dto.BoLifeStylePatternListDto;
import org.example.knockin.life.event.LifeBackOfficeEvents;
import org.example.knockin.member.dto.BoMemberAuthDto;
import org.example.knockin.member.dto.BoMemberCancelDto;
import org.example.knockin.member.dto.BoMemberDetailDto;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.member.dto.BoMemberUnCancelDto;
import org.example.knockin.member.event.MemberBackOfficeEvents;
import org.example.knockin.meta.dto.AppVersionListDto;
import org.example.knockin.meta.dto.AppVersionModifyDto;
import org.example.knockin.meta.dto.AppVersionSaveDto;
import org.example.knockin.meta.dto.AuthEmailDeleteDto;
import org.example.knockin.meta.dto.AuthEmailListDto;
import org.example.knockin.meta.dto.AuthEmailModifyDto;
import org.example.knockin.meta.dto.AuthEmailSaveDto;
import org.example.knockin.meta.dto.BoNoticeDetailDto;
import org.example.knockin.meta.dto.BoNoticeDto;
import org.example.knockin.meta.dto.BoNoticeListDto;
import org.example.knockin.meta.dto.FaqDeleteDto;
import org.example.knockin.meta.dto.FaqDto;
import org.example.knockin.meta.dto.FaqListDto;
import org.example.knockin.meta.dto.FaqModifyDto;
import org.example.knockin.meta.dto.FaqSaveDto;
import org.example.knockin.meta.event.MetaBackOfficeEvents;
import org.example.knockin.room.dto.BoRoomAddOptionDetailDto;
import org.example.knockin.room.dto.BoRoomAddOptionDto;
import org.example.knockin.room.dto.BoRoomAddOptionListDto;
import org.example.knockin.room.dto.BoRoomTypeDetailDto;
import org.example.knockin.room.dto.BoRoomTypeDto;
import org.example.knockin.room.dto.BoRoomTypeListDto;
import org.example.knockin.room.event.RoomBackOfficeEvents;
import org.example.knockin.verification.dto.BoVerificationApproveListDto;
import org.example.knockin.verification.dto.BoVerificationCancelListDto;
import org.example.knockin.verification.dto.BoVerificationDto;
import org.example.knockin.verification.dto.BoVerificationWaitingDetailDto;
import org.example.knockin.verification.dto.BoVerificationWaitingListDto;
import org.example.knockin.verification.event.VerificationBackOfficeEvents;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BackOfficeServiceImpl {
    private final ApplicationEventPublisher publisher;

    @Transactional
    public BoTermsDto.Response saveTerms(BoTermsDto.Request request) {
        return new AgreementBackOfficeEvents.SaveTerms(request).publish(publisher);
    }

    @Transactional
    public BoTermsDto.Response modifyTerms(BoTermsDto.Request request, Long termsId) {
        return new AgreementBackOfficeEvents.ModifyTerms(request, termsId).publish(publisher);
    }

    public BoTermsListDto.Response findTermsList(Pageable pageable, BoTermsListDto.Request request) {
        return new AgreementBackOfficeEvents.FindTermsList(pageable, request).publish(publisher);
    }

    public BoTermsDetailDto.Response findTerms(Long termsId) {
        return new AgreementBackOfficeEvents.FindTerms(termsId).publish(publisher);
    }

    @Transactional
    public BoTermsDto.Response deleteTerms(Long termsId) {
        return new AgreementBackOfficeEvents.DeleteTerms(termsId).publish(publisher);
    }

    @Transactional
    public BoTermsDto.Response modifyLastTerms(BoTermsDto.Request request, Long termsId) {
        return new AgreementBackOfficeEvents.ModifyLastTerms(request, termsId).publish(publisher);
    }

    @Transactional
    public BoRoomTypeDto.Response saveRoomType(BoRoomTypeDto.Request request, MultipartFile file) {
        return new RoomBackOfficeEvents.SaveRoomType(request, file).publish(publisher);
    }

    public BoRoomTypeListDto.Response findRoomTypeList(Pageable pageable) {
        return new RoomBackOfficeEvents.FindRoomTypeList(pageable).publish(publisher);
    }

    @Transactional
    public BoRoomTypeDto.Response modifyRoomType(BoRoomTypeDto.Request request, Long roomTypeId, MultipartFile file) {
        return new RoomBackOfficeEvents.ModifyRoomType(request, roomTypeId, file).publish(publisher);
    }

    @Transactional
    public BoRoomTypeDto.Response deleteRoomType(Long roomTypeId) {
        return new RoomBackOfficeEvents.DeleteRoomType(roomTypeId).publish(publisher);
    }

    public BoRoomTypeDetailDto.Response findRoomType(Long roomTypeId) {
        return new RoomBackOfficeEvents.FindRoomType(roomTypeId).publish(publisher);
    }

    @Transactional
    public BoLifeStylePatternDto.Response saveLifeStylePattern(BoLifeStylePatternDto.Request request, MultipartFile file) {
        return new LifeBackOfficeEvents.SaveLifeStylePattern(request, file).publish(publisher);
    }

    public BoLifeStylePatternListDto.Response findLifeStylePatternList(Pageable pageable) {
        return new LifeBackOfficeEvents.FindLifeStylePatternList(pageable).publish(publisher);
    }

    public BoLifeStylePatternDetailDto.Response findLifeStylePattern(Long patternId) {
        return new LifeBackOfficeEvents.FindLifeStylePattern(patternId).publish(publisher).orElse(null);
    }

    @Transactional
    public BoLifeStylePatternDto.Response modifyLifeStylePattern(BoLifeStylePatternDto.Request request, Long patternId, MultipartFile file) {
        return new LifeBackOfficeEvents.ModifyLifeStylePattern(request, patternId, file).publish(publisher);
    }

    @Transactional
    public BoLifeStylePatternDto.Response deleteLifeStylePattern(Long patternId) {
        return new LifeBackOfficeEvents.DeleteLifeStylePattern(patternId).publish(publisher);
    }

    public BoVerificationApproveListDto.Response findVerificationApproves(Pageable pageable) {
        return new VerificationBackOfficeEvents.FindVerificationApproves(pageable).publish(publisher);
    }

    public BoVerificationCancelListDto.Response findVerificationCancels(Pageable pageable) {
        return new VerificationBackOfficeEvents.FindVerificationCancels(pageable).publish(publisher);
    }

    public BoVerificationWaitingListDto.Response findVerificationsList(Pageable pageable) {
        return new VerificationBackOfficeEvents.FindVerificationsList(pageable).publish(publisher);
    }

    public BoVerificationWaitingDetailDto.Response findVerifications(Long id) {
        return new VerificationBackOfficeEvents.FindVerifications(id).publish(publisher);
    }

    @Transactional
    public BoVerificationDto.Response saveVerifications(Long id) {
        return new VerificationBackOfficeEvents.SaveVerifications(id).publish(publisher);
    }

    @Transactional
    public BoVerificationDto.Response deleteVerifications(Long id, String rejectReason) {
        return new VerificationBackOfficeEvents.DeleteVerifications(id, rejectReason).publish(publisher);
    }

    @Transactional
    public BoNoticeDto.Response saveNotice(BoNoticeDto.Request request, Long memberId) {
        return new NoticeBackOfficeEvents.SaveNotice(request, memberId).publish(publisher);
    }

    public BoNoticeListDto.Response findNoticeList(Pageable pageable) {
        return new NoticeBackOfficeEvents.FindNoticeList(pageable).publish(publisher);
    }

    public BoNoticeDetailDto.Response findNotice(Long id) {
        return new NoticeBackOfficeEvents.FindNotice(id).publish(publisher);
    }

    @Transactional
    public BoNoticeDto.Response modifyNotice(BoNoticeDto.Request request, Long id, Long memberId) {
        return new NoticeBackOfficeEvents.ModifyNotice(request, id, memberId).publish(publisher);
    }

    @Transactional
    public BoNoticeDto.Response deleteNotice(Long id, Long memberId) {
        return new NoticeBackOfficeEvents.DeleteNotice(id, memberId).publish(publisher);
    }

    @Transactional
    public BoInquiryReplyDto.Response saveInquiryReply(BoInquiryReplyDto.Request request, Long memberId) {
        return new InquiryBackOfficeEvents.SaveInquiryReply(request, memberId).publish(publisher);
    }

    public BoInquiryListDto.Response findInquirieList(Pageable pageable, BoInquiryListDto.Request request) {
        return new InquiryBackOfficeEvents.FindInquirieList(pageable, request).publish(publisher);
    }

    public BoInquiryDetailDto.Response findInquirie(Long id) {
        return new InquiryBackOfficeEvents.FindInquirie(id).publish(publisher);
    }

    @Transactional
    public FaqSaveDto.Response saveFaq(FaqSaveDto.Request request, Long memberId) {
        return new MetaBackOfficeEvents.SaveFaq(request, memberId).publish(publisher);
    }

    @Transactional
    public FaqModifyDto.Response modifyFaq(FaqModifyDto.Request request, Long memberId) {
        return new MetaBackOfficeEvents.ModifyFaq(request, memberId).publish(publisher);
    }

    @Transactional
    public FaqDeleteDto.Response deleteFaq(Long id, Long memberId) {
        return new MetaBackOfficeEvents.DeleteFaq(id, memberId).publish(publisher);
    }

    public FaqListDto.Response findFaqList(Pageable pageable) {
        return new MetaBackOfficeEvents.FindFaqList(pageable).publish(publisher);
    }

    public FaqDto.Response findFaq(Long id) {
        return new MetaBackOfficeEvents.FindFaq(id).publish(publisher);
    }

    public AppVersionListDto.Response findAppVersion(Pageable pageable) {
        return new MetaBackOfficeEvents.FindAppVersion(pageable).publish(publisher);
    }

    public AppVersionListDto.Response findAppIosVersion(Pageable pageable) {
        return new MetaBackOfficeEvents.FindAppIosVersion(pageable).publish(publisher);
    }

    public AppVersionListDto.Response findAppAndroidVersion(Pageable pageable) {
        return new MetaBackOfficeEvents.FindAppAndroidVersion(pageable).publish(publisher);
    }

    @Transactional
    public AppVersionSaveDto.Response saveAppVersion(AppVersionSaveDto.Request request) {
        return new MetaBackOfficeEvents.SaveAppVersion(request).publish(publisher);
    }

    @Transactional
    public AppVersionModifyDto.Response modifyAppVersion(AppVersionModifyDto.Request request) {
        return new MetaBackOfficeEvents.ModifyAppVersion(request).publish(publisher);
    }

    public AuthEmailListDto.Response findAuthEmailList() {
        return new MetaBackOfficeEvents.FindAuthEmailList().publish(publisher);
    }

    @Transactional
    public AuthEmailSaveDto.Response saveAuthEmail(AuthEmailSaveDto.Request request) {
        return new MetaBackOfficeEvents.SaveAuthEmail(request).publish(publisher);
    }

    @Transactional
    public AuthEmailModifyDto.Response modifyAuthEmail(AuthEmailModifyDto.Request request) {
        return new MetaBackOfficeEvents.ModifyAuthEmail(request).publish(publisher);
    }

    @Transactional
    public AuthEmailDeleteDto.Response deleteAuthEmail(Long id) {
        return new MetaBackOfficeEvents.DeleteAuthEmail(id).publish(publisher);
    }

    public BoMemberListDto.Response findMemberList(Pageable pageable, BoMemberListDto.Request request) {
        return new MemberBackOfficeEvents.FindMemberList(pageable, request).publish(publisher);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public BoMemberDetailDto.Response findMember(Long id) {
        return new MemberBackOfficeEvents.FindMember(id).publish(publisher).orElse(null);
    }

    @Transactional
    public BoMemberCancelDto.Response deleteMember(Long id, BoMemberCancelDto.Request request) {
        return new MemberBackOfficeEvents.DeleteMember(id, request).publish(publisher);
    }

    @Transactional
    public BoMemberUnCancelDto.Response unDeleteMember(Long id) {
        return new MemberBackOfficeEvents.UnDeleteMember(id).publish(publisher);
    }

    @Transactional
    public BoMemberAuthDto.Response authMember(Long id, BoMemberAuthDto.Request request) {
        return new MemberBackOfficeEvents.AuthMember(id, request).publish(publisher);
    }

    public BoReportWaitListDto.Response findReportWaitList(Pageable pageable) {
        return new DeclarationBackOfficeEvents.FindReportWaitList(pageable).publish(publisher);
    }

    public BoReportDoneListDto.Response findReportDoneList(Pageable pageable) {
        return new DeclarationBackOfficeEvents.FindReportDoneList(pageable).publish(publisher);
    }

    @Transactional
    public BoReportHiddenDto.Response reportHidden(BoReportHiddenDto.Request request) {
        return new DeclarationBackOfficeEvents.ReportHidden(request).publish(publisher);
    }

    @Transactional
    public BoReportNoActionDto.Response reportNoAction(BoReportNoActionDto.Request request) {
        return new DeclarationBackOfficeEvents.ReportNoAction(request).publish(publisher);
    }

    @Transactional
    public BoReportSuspendedDto.Response reportSuspended(BoReportSuspendedDto.Request request) {
        return new DeclarationBackOfficeEvents.ReportSuspended(request).publish(publisher);
    }

    public BoBoardListDto.Response findBoardList(Pageable pageable, BoBoardListDto.Request request) {
        return new BoardBackOfficeEvents.FindBoardList(pageable, request).publish(publisher);
    }

    public BoBoardDetailDto.Response findBoard(Long id) {
        return new BoardBackOfficeEvents.FindBoard(id).publish(publisher).orElse(null);
    }

    @Transactional
    public BoBoardDeleteDto.Response deleteBoard(Long id, BoBoardDeleteDto.Request request) {
        return new BoardBackOfficeEvents.DeleteBoard(id, request).publish(publisher);
    }

    @Transactional
    public BoBoardDeleteDto.Response recoverDeleteBoard(Long id) {
        return new BoardBackOfficeEvents.RecoverDeleteBoard(id).publish(publisher);
    }

    public BoTypeTermsListDto.Response findTypeTermsList() {
        return new AgreementBackOfficeEvents.FindTypeTermsList().publish(publisher);
    }

    @Transactional
    public BoTypeTermsDto.Response modifyTermType(Long termTypeId, BoTypeTermsDto.Request request) {
        return new AgreementBackOfficeEvents.ModifyTermType(termTypeId, request).publish(publisher);
    }

    @Transactional
    public BoTypeTermsDto.Response saveTermType(BoTypeTermsDto.Request request) {
        return new AgreementBackOfficeEvents.SaveTermType(request).publish(publisher);
    }

    @Transactional
    public BoTypeTermsDto.Response deleteTermType(Long termTypeId) {
        return new AgreementBackOfficeEvents.DeleteTermType(termTypeId).publish(publisher);
    }

    @Transactional
    public BoRoomAddOptionDto.Response saveRoomAddOptions(BoRoomAddOptionDto.Request request, MultipartFile file) {
        return new RoomBackOfficeEvents.SaveRoomAddOptions(request, file).publish(publisher);
    }

    public BoRoomAddOptionListDto.Response findRoomAddOptionsList(Pageable pageable) {
        return new RoomBackOfficeEvents.FindRoomAddOptionsList(pageable).publish(publisher);
    }

    @Transactional
    public BoRoomAddOptionDto.Response modifyRoomAddOptions(BoRoomAddOptionDto.Request request, Long id, MultipartFile file) {
        return new RoomBackOfficeEvents.ModifyRoomAddOptions(request, id, file).publish(publisher);
    }

    @Transactional
    public BoRoomAddOptionDto.Response deleteRoomAddOptions(Long id) {
        return new RoomBackOfficeEvents.DeleteRoomAddOptions(id).publish(publisher);
    }

    public BoRoomAddOptionDetailDto.Response findRoomAddOptions(Long id) {
        return new RoomBackOfficeEvents.FindRoomAddOptions(id).publish(publisher);
    }
}
