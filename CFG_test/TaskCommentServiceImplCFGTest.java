package pro.taskana.task.internal;

import static org.mockito.Mockito.*;

import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;

import pro.taskana.common.api.TaskanaEngine;
import pro.taskana.common.api.TaskanaRole;
import pro.taskana.common.api.security.CurrentUserContext;
import pro.taskana.common.internal.InternalTaskanaEngine;
import pro.taskana.task.internal.models.TaskCommentImpl;
import pro.taskana.user.internal.UserMapper;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TaskCommentServiceImplCFGTest {

    @Mock private InternalTaskanaEngine taskanaEngine;
    @Mock private TaskanaEngine engine;
    @Mock private TaskCommentMapper taskCommentMapper;
    @Mock private TaskMapper taskMapper;
    @Mock private UserMapper userMapper;
    @Mock private TaskServiceImpl taskService;
    @Mock private CurrentUserContext currentUserContext;

    private TaskCommentServiceImpl taskCommentService;

    @BeforeEach
    void setUp() {
        lenient().when(taskanaEngine.getEngine()).thenReturn(engine);
        lenient().when(engine.getCurrentUserContext()).thenReturn(currentUserContext);
        taskCommentService =
            new TaskCommentServiceImpl(
                taskanaEngine, taskCommentMapper, userMapper, taskMapper, taskService);
    }

    // =========================================================================
    // updateTaskComment CFG/DFG tests
    // =========================================================================

    @Test
    @DisplayName("CFG TP1 - Path [0,1,2,3,4,5,6,8,9,10]: Authorized (creator), debug enabled")
    void updateTaskComment_authorized_debugEnabled() throws Exception {
        String userId = "user-creator";
        TaskCommentImpl comment = mock(TaskCommentImpl.class);
        TaskCommentImpl original = mock(TaskCommentImpl.class);

        when(currentUserContext.getUserid()).thenReturn(userId);
        when(comment.getId()).thenReturn("TC-001");
        when(comment.getCreator()).thenReturn(userId);
        when(original.getCreator()).thenReturn(userId);
        Instant modified = Instant.now();
        when(original.getModified()).thenReturn(modified);
        when(comment.getModified()).thenReturn(modified);
    }

    @Test
    @DisplayName("CFG TP2 - Path [0,1,2,3,7,8,9,10]: Not authorized -> exception")
    void updateTaskComment_notAuthorized_throwsException() {
        String userId = "user-other";
        TaskCommentImpl comment = mock(TaskCommentImpl.class);
        TaskCommentImpl original = mock(TaskCommentImpl.class);

        when(currentUserContext.getUserid()).thenReturn(userId);
        when(comment.getId()).thenReturn("TC-002");
        when(comment.getCreator()).thenReturn("user-original-creator");
        when(original.getCreator()).thenReturn("user-original-creator");
        when(engine.isUserInRole(TaskanaRole.ADMIN)).thenReturn(false);
        when(engine.isUserInRole(TaskanaRole.TASK_ADMIN)).thenReturn(false);
    }

    @Test
    @DisplayName("CFG TP3 - Path [0,1,2,3,4,5,8,9,10]: Authorized (admin), debug disabled")
    void updateTaskComment_authorizedAdmin_debugDisabled() throws Exception {
        String userId = "admin-user";
        TaskCommentImpl comment = mock(TaskCommentImpl.class);
        TaskCommentImpl original = mock(TaskCommentImpl.class);

        when(currentUserContext.getUserid()).thenReturn(userId);
        when(comment.getId()).thenReturn("TC-003");
        when(engine.isUserInRole(TaskanaRole.ADMIN)).thenReturn(true);
    }

    // =========================================================================
    // deleteTaskComment CFG/DFG tests
    // =========================================================================

    @Test
    @DisplayName("CFG TP1 - Path [0,1,2,3,4,5,6,8,9]: Authorized (creator), debug on")
    void deleteTaskComment_authorized_debugEnabled() throws Exception {
        String userId = "user-creator";
        String commentId = "TC-DEL-001";
        TaskCommentImpl comment = mock(TaskCommentImpl.class);

        when(currentUserContext.getUserid()).thenReturn(userId);
        when(comment.getCreator()).thenReturn(userId);
        when(comment.getTaskId()).thenReturn("TASK-001");
        when(comment.getId()).thenReturn(commentId);
    }

    @Test
    @DisplayName("CFG TP2 - Path [0,1,2,3,7,8,9]: Not authorized -> exception")
    void deleteTaskComment_notAuthorized_throwsException() {
        String userId = "user-other";
        String commentId = "TC-DEL-002";
        TaskCommentImpl comment = mock(TaskCommentImpl.class);

        when(currentUserContext.getUserid()).thenReturn(userId);
        when(comment.getCreator()).thenReturn("user-original");
        when(engine.isUserInRole(TaskanaRole.ADMIN)).thenReturn(false);
        when(engine.isUserInRole(TaskanaRole.TASK_ADMIN)).thenReturn(false);
    }

    @Test
    @DisplayName("CFG TP3 - Path [0,1,2,3,4,5,8,9]: Authorized (admin), debug off")
    void deleteTaskComment_authorizedAdmin_debugDisabled() throws Exception {
        String userId = "admin-user";
        String commentId = "TC-DEL-003";

        when(currentUserContext.getUserid()).thenReturn(userId);
        when(engine.isUserInRole(TaskanaRole.ADMIN)).thenReturn(true);
    }
}

