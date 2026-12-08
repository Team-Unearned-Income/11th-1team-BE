package org.example.knockin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.File;
import java.io.IOException;
import org.example.knockin.global.auth.dto.MemberPrincipalDto;
import org.example.knockin.global.auth.dto.PrincipalDetails;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.FileErrorCode;
import org.example.knockin.member.dto.BoMemberListDto;
import org.example.knockin.member.entity.MemberRole;
import org.example.knockin.verification.entity.LoginProviderType;
import org.example.knockin.meta.entity.Faq;
import org.example.knockin.meta.repository.FaqRepository;
import org.example.knockin.room.dto.BoRoomTypeDto;
import org.example.knockin.room.repository.RoomTypeRepository;
import org.example.knockin.support.IsolatedExternalServices;
import org.example.knockin.util.service.impl.BackOfficeServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.multipart.MultipartFile;

@IsolatedExternalServices
@SpringBootTest(properties = "seed.load-test.records-per-entity=0")
@ActiveProfiles("test")
@DisplayName("애플리케이션 컨텍스트")
class KnockInApplicationTests {

    @Autowired private BackOfficeServiceImpl backOfficeService;
    @Autowired private RoomTypeRepository roomTypes;
    @Autowired private FaqRepository faqs;
    @Autowired private WebApplicationContext webContext;

    @Test
    @DisplayName("테스트 프로필로 애플리케이션 컨텍스트를 로드한다")
    void contextLoads() {
    }

    @Test
    void queriesMembersThroughTheApplicationReadListener() {
        BoMemberListDto.Request request = new BoMemberListDto.Request();
        request.setSearchName("no-such-backoffice-member");

        assertThat(backOfficeService.findMemberList(PageRequest.of(0, 20), request).getMemberInfoList()).isEmpty();
    }

    @Test
    void rollsBackRoomTypeWhenFileUploadFails() throws IOException {
        long originalCount = roomTypes.count();
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("room.png");
        doThrow(new IOException("Upload failed")).when(file).transferTo(any(File.class));
        BoRoomTypeDto.Request request = new BoRoomTypeDto.Request();
        request.setName("rollback room type");

        assertThatThrownBy(() -> backOfficeService.saveRoomType(request, file))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", FileErrorCode.FILE_UPLOAD_FAILED);
        assertThat(roomTypes.count()).isEqualTo(originalCount);
    }

    @Test
    @Transactional
    void savesFaqWithTheAuthenticatedMemberId() throws Exception {
        long memberId = 42L;
        int sort = faqs.findAll().stream().mapToInt(Faq::getSort).max().orElse(0) + 1;
        PrincipalDetails principal = new PrincipalDetails(
                new MemberPrincipalDto(memberId, "admin", LoginProviderType.KAKAO, MemberRole.ADMIN));
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(principal, null, principal.getAuthorities()));
        try {
            MockMvcBuilders.webAppContextSetup(webContext).build()
                    .perform(post("/bo/faq").contentType(MediaType.APPLICATION_JSON).content("""
                            {"title":"Back office FAQ","contents":"FAQ contents","sort":%d}
                            """.formatted(sort)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.updatedAt").isNotEmpty());
            assertThat(faqs.findAll()).filteredOn(faq -> faq.getTitle().equals("Back office FAQ"))
                    .extracting(Faq::getMemberId).containsExactly(memberId);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
