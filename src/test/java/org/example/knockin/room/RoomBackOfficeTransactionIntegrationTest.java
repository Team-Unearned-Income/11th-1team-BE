package org.example.knockin.room;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.io.IOException;
import org.example.knockin.global.exception.BusinessException;
import org.example.knockin.global.exception.FileErrorCode;
import org.example.knockin.meta.repository.FileRepository;
import org.example.knockin.meta.service.FileUploadService;
import org.example.knockin.room.dto.BoRoomAddOptionDto;
import org.example.knockin.room.dto.BoRoomTypeDto;
import org.example.knockin.room.entity.RoomExtraOption;
import org.example.knockin.room.entity.RoomExtraOptionFile;
import org.example.knockin.room.entity.RoomType;
import org.example.knockin.room.entity.RoomTypeFile;
import org.example.knockin.room.repository.RoomExtraOptionFileRepository;
import org.example.knockin.room.repository.RoomExtraOptionRepository;
import org.example.knockin.room.repository.RoomTypeFileRepository;
import org.example.knockin.room.repository.RoomTypeRepository;
import org.example.knockin.room.service.impl.RoomBackOfficeService;
import org.example.knockin.support.IsolatedExternalServices;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@IsolatedExternalServices
@SpringBootTest(properties = "seed.load-test.records-per-entity=0")
@ActiveProfiles("test")
class RoomBackOfficeTransactionIntegrationTest {

    @Autowired private RoomBackOfficeService service;
    @Autowired private RoomTypeRepository roomTypes;
    @Autowired private RoomTypeFileRepository typeFiles;
    @Autowired private RoomExtraOptionRepository options;
    @Autowired private RoomExtraOptionFileRepository optionFiles;
    @Autowired private FileRepository files;
    @MockitoBean private FileUploadService fileUploadService;

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void rollsBackCreationWhenUploadFails(boolean option) throws IOException {
        when(fileUploadService.uploadImage(any())).thenThrow(new IOException("upload failed"));
        long count = option ? options.count() : roomTypes.count();

        assertThatThrownBy(() -> {
            if (option) {
                service.saveRoomAddOptions(optionRequest("new"), image());
            } else {
                service.saveRoomType(typeRequest("new"), image());
            }
        }).isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", FileErrorCode.FILE_UPLOAD_FAILED);

        assertThat(option ? options.count() : roomTypes.count()).isEqualTo(count);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void rollsBackModificationWhenUploadFails(boolean option) throws IOException {
        when(fileUploadService.uploadImage(any())).thenThrow(new IOException("upload failed"));
        Long id = option
                ? options.save(RoomExtraOption.builder().name("original").build()).getId()
                : roomTypes.save(RoomType.builder().name("original").build()).getId();

        assertThatThrownBy(() -> modify(option, id)).isInstanceOf(BusinessException.class);

        assertThat(option ? options.findById(id).orElseThrow().getName()
                : roomTypes.findById(id).orElseThrow().getName()).isEqualTo("original");
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void persistsReplacementOfExistingFile(boolean option) throws IOException {
        when(fileUploadService.uploadImage(any())).thenReturn("replacement.png");
        Long fileId;
        if (option) {
            RoomExtraOption entity = options.save(RoomExtraOption.builder().name("original").build());
            RoomExtraOptionFile link = optionFiles.save(RoomExtraOptionFile.builder()
                    .roomExtraOption(entity).fileId(-1L).build());
            modify(true, entity.getId());
            fileId = optionFiles.findById(link.getId()).orElseThrow().getFileId();
            assertThat(options.findById(entity.getId()).orElseThrow().getName()).isEqualTo("changed");
        } else {
            RoomType entity = roomTypes.save(RoomType.builder().name("original").build());
            RoomTypeFile link = typeFiles.save(RoomTypeFile.builder().roomType(entity).fileId(-1L).build());
            modify(false, entity.getId());
            fileId = typeFiles.findById(link.getId()).orElseThrow().getFileId();
            assertThat(roomTypes.findById(entity.getId()).orElseThrow().getName()).isEqualTo("changed");
        }
        assertThat(fileId).isNotEqualTo(-1L);
        assertThat(files.existsById(fileId)).isTrue();
    }

    private void modify(boolean option, Long id) {
        if (option) {
            service.modifyRoomAddOptions(optionRequest("changed"), id, image());
        } else {
            service.modifyRoomType(typeRequest("changed"), id, image());
        }
    }

    private BoRoomTypeDto.Request typeRequest(String name) {
        BoRoomTypeDto.Request request = new BoRoomTypeDto.Request();
        request.setName(name);
        return request;
    }

    private BoRoomAddOptionDto.Request optionRequest(String name) {
        BoRoomAddOptionDto.Request request = new BoRoomAddOptionDto.Request();
        request.setName(name);
        return request;
    }

    private MockMultipartFile image() {
        return new MockMultipartFile("file", "image.png", "image/png", new byte[] {1});
    }
}
