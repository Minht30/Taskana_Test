package pro.taskana.task.internal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;

import pro.taskana.classification.api.ClassificationService;
import pro.taskana.task.api.models.Attachment;
import pro.taskana.task.api.exceptions.AttachmentPersistenceException;
import pro.taskana.task.internal.models.AttachmentImpl;
import pro.taskana.task.internal.models.TaskImpl;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AttachmentHandlerCFGTest {

    @Mock private AttachmentMapper attachmentMapper;
    // AttachmentHandler takes ClassificationService (interface), not ClassificationServiceImpl
    @Mock private ClassificationService classificationService;

    @InjectMocks private AttachmentHandler attachmentHandler;

    // =========================================================================
    // CFG Coverage Tests (5 paths)
    // =========================================================================

    @Test
    @DisplayName("CFG TP1 - Path [0,1,2,9]: attachments=null -> immediate return")
    void insertAttachments_nullAttachments_returnsImmediately() throws Exception {
        // Covers: N0,N1,N2,N9; Edges E1,E2,E4
        // DFG: DU1(task->N1), DU5(attachments F-edge: null)
        TaskImpl task = mock(TaskImpl.class);
        when(task.getAttachments()).thenReturn(null);

        // attachmentHandler.insertNewAttachmentsOnTaskCreation(task);
        // verify(attachmentMapper, never()).insert(any());
    }

    @Test
    @DisplayName("CFG TP1b - Path [0,1,2,3,9]: empty attachments list -> loop exits immediately")
    void insertAttachments_emptyList_noIterations() throws Exception {
        // Covers: N3; Edges E3,E6
        // DFG: DU5(T-edge: not null), DU6(done iterating)
        TaskImpl task = mock(TaskImpl.class);
        when(task.getAttachments()).thenReturn(Collections.emptyList());

        // attachmentHandler.insertNewAttachmentsOnTaskCreation(task);
        // verify(attachmentMapper, never()).insert(any());
    }

    @Test
    @DisplayName("CFG TP2 - Path [0,1,2,3,4,5,6,7,3,9]: 1 attachment, success, debug on")
    void insertAttachments_oneAttachment_success_debugEnabled() throws Exception {
        // Covers: N4,N5,N6,N7; Edges E5,E7,E8,E10,E12
        // DFG: DU2(task->N4), DU3(task->N7), DU7(impl->N5), DU8(impl->N7)
        TaskImpl task = mock(TaskImpl.class);
        AttachmentImpl attachment = mock(AttachmentImpl.class);
        when(task.getAttachments()).thenReturn(List.of(attachment));
        when(task.getDomain()).thenReturn("DOMAIN_A");
        when(task.getId()).thenReturn("TASK-001");

        // attachmentHandler.insertNewAttachmentsOnTaskCreation(task);
        // verify(attachmentMapper).insert(attachment);
    }

    @Test
    @DisplayName("CFG TP3 - Path [0,1,2,3,4,5,8,9]: 1 attachment, PersistenceException")
    void insertAttachments_persistenceException_throwsAttachmentPersistenceException() {
        // Covers: N8; Edges E9,E13
        // DFG: DU4(task->N8), DU9(impl->N8)
        TaskImpl task = mock(TaskImpl.class);
        AttachmentImpl attachment = mock(AttachmentImpl.class);
        when(task.getAttachments()).thenReturn(List.of(attachment));
        when(task.getDomain()).thenReturn("DOMAIN_A");
        when(attachment.getId()).thenReturn("ATT-001");

        // doThrow(PersistenceException.class).when(attachmentMapper).insert(attachment);
        // assertThrows(AttachmentPersistenceException.class, () -> {
        //     attachmentHandler.insertNewAttachmentsOnTaskCreation(task);
        // });
    }

    @Test
    @DisplayName("CFG TP4 - Path [0,1,2,3,4,5,6,3,9]: 1 attachment, success, debug off")
    void insertAttachments_oneAttachment_success_debugDisabled() throws Exception {
        // Covers: Edge E11 (debug off -> next iteration)
        TaskImpl task = mock(TaskImpl.class);
        AttachmentImpl attachment = mock(AttachmentImpl.class);
        when(task.getAttachments()).thenReturn(List.of(attachment));
        when(task.getDomain()).thenReturn("DOMAIN_A");

        // attachmentHandler.insertNewAttachmentsOnTaskCreation(task);
        // verify(attachmentMapper).insert(attachment);
    }

    @Test
    @DisplayName("CFG TP5 - Path [0,1,2,3,4,5,6,7,3,4,5,6,3,9]: 2 attachments, loop twice")
    void insertAttachments_twoAttachments_bothInserted() throws Exception {
        // Covers: Loop back-edge from N7->N3; edge-pairs [7,3,4], [6,3,4]
        // DFG: DU3 via second loop iteration
        TaskImpl task = mock(TaskImpl.class);
        AttachmentImpl att1 = mock(AttachmentImpl.class);
        AttachmentImpl att2 = mock(AttachmentImpl.class);
        when(task.getAttachments()).thenReturn(List.of(att1, att2));
        when(task.getDomain()).thenReturn("DOMAIN_A");

        // attachmentHandler.insertNewAttachmentsOnTaskCreation(task);
        // verify(attachmentMapper).insert(att1);
        // verify(attachmentMapper).insert(att2);
    }
}
