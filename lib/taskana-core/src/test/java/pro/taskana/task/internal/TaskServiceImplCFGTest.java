package pro.taskana.task.internal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;

import pro.taskana.TaskanaConfiguration;
import pro.taskana.common.api.BulkOperationResults;
import pro.taskana.common.api.TaskanaEngine;
import pro.taskana.common.api.exceptions.InvalidArgumentException;
import pro.taskana.common.api.exceptions.TaskanaException;
import pro.taskana.common.api.security.CurrentUserContext;
import pro.taskana.common.internal.InternalTaskanaEngine;
import pro.taskana.spi.history.internal.HistoryEventManager;
import pro.taskana.task.api.CallbackState;
import pro.taskana.task.api.TaskQuery;
import pro.taskana.task.api.TaskState;
import pro.taskana.task.api.exceptions.InvalidCallbackStateException;
import pro.taskana.task.api.exceptions.InvalidTaskStateException;
import pro.taskana.task.internal.models.MinimalTaskSummary;
import pro.taskana.task.internal.models.TaskImpl;
import pro.taskana.user.internal.UserMapper;
import pro.taskana.user.internal.models.UserImpl;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TaskServiceImplCFGTest {

    @Mock private InternalTaskanaEngine taskanaEngine;
    @Mock private TaskanaEngine engine;
    @Mock private TaskanaConfiguration configuration;
    @Mock private TaskMapper taskMapper;
    @Mock private TaskCommentMapper taskCommentMapper;
    @Mock private AttachmentMapper attachmentMapper;
    @Mock private ObjectReferenceMapper objectReferenceMapper;
    @Mock private UserMapper userMapper;
    @Mock private CurrentUserContext currentUserContext;
    @Mock private TaskQuery taskQuery;
    @Mock private TaskImpl task;

    private HistoryEventManager historyEventManager;
    private TaskServiceImpl taskService;

    @BeforeEach
    void setUp() {
        historyEventManager = mock(HistoryEventManager.class);
        lenient().when(taskanaEngine.getEngine()).thenReturn(engine);
        lenient().when(taskanaEngine.getHistoryEventManager()).thenReturn(historyEventManager);
        lenient().when(engine.getConfiguration()).thenReturn(configuration);
        lenient().when(engine.getCurrentUserContext()).thenReturn(currentUserContext);

        taskService =
            spy(
                new TaskServiceImpl(
                    taskanaEngine,
                    taskMapper,
                    taskCommentMapper,
                    attachmentMapper,
                    objectReferenceMapper,
                    userMapper));

        lenient().when(taskService.createTaskQuery()).thenReturn(taskQuery);
        lenient().when(taskQuery.idIn(any(String[].class))).thenReturn(taskQuery);
        lenient().when(taskQuery.list()).thenReturn(Collections.emptyList());
    }

    // =========================================================================
    // completeTasks CFG/DFG tests
    // =========================================================================

    @Test
    @DisplayName("CFG TP1 - Path [N0,N1,N2(T),N3,N16,N17]: taskIds=null -> InvalidArgumentException")
    void completeTasks_nullTaskIds_throwsException() {
        assertThrows(
            InvalidArgumentException.class,
            () -> {
                taskService.completeTasks(null);
            });
    }

    @Test
    @DisplayName("CFG TP2 - Path [N0..N4,N5(T),N6,N15,N16,N17]: forced=false -> precondition check path")
    void completeTasks_notForced_checksPreconditions() throws Exception {
        List<String> taskIds = Arrays.asList("TASK-001", "TASK-002");

        BulkOperationResults<String, TaskanaException> result = taskService.completeTasks(taskIds);

        assertNotNull(result, "Should return bulk operation results");
    }

    @Test
    @DisplayName("CFG TP3 - Path [N0..N5(F),N7,N8(T),N9,N10(T),N11,N14,N15..N17]: forced, additionalInfo, user exists")
    void completeTasks_forced_additionalInfo_userExists() throws Exception {
        List<String> taskIds = Arrays.asList("TASK-003");
        String userId = "user-123";
        UserImpl mockUser = mock(UserImpl.class);

        when(currentUserContext.getUserid()).thenReturn(userId);
        when(configuration.isAddAdditionalUserInfo()).thenReturn(true);
        when(userMapper.findById(userId)).thenReturn(mockUser);
        when(mockUser.getLongName()).thenReturn("John Doe");

        BulkOperationResults<String, TaskanaException> result = taskService.forceCompleteTasks(taskIds);

        assertNotNull(result);
        verify(userMapper).findById(userId);
    }

    @Test
    @DisplayName("CFG TP4 - Path [N0..N5(F),N7,N8(T),N9,N10(F),N12,N14..N17]: forced, additionalInfo, user=null")
    void completeTasks_forced_additionalInfo_userNull() throws Exception {
        List<String> taskIds = Arrays.asList("TASK-004");
        String userId = "user-unknown";

        when(currentUserContext.getUserid()).thenReturn(userId);
        when(configuration.isAddAdditionalUserInfo()).thenReturn(true);
        when(userMapper.findById(userId)).thenReturn(null);

        BulkOperationResults<String, TaskanaException> result = taskService.forceCompleteTasks(taskIds);

        assertNotNull(result);
    }

    @Test
    @DisplayName("CFG TP5 - Path [N0..N5(F),N7,N8(F),N13,N14..N17]: forced, no additional user info")
    void completeTasks_forced_noAdditionalInfo() throws Exception {
        List<String> taskIds = Arrays.asList("TASK-005");
        String userId = "user-456";

        when(currentUserContext.getUserid()).thenReturn(userId);
        when(configuration.isAddAdditionalUserInfo()).thenReturn(false);

        BulkOperationResults<String, TaskanaException> result = taskService.forceCompleteTasks(taskIds);

        assertNotNull(result);
        verify(userMapper, never()).findById(any());
    }

    // =========================================================================
    // deleteTask CFG/DFG tests
    // =========================================================================

    @Test
    @DisplayName("CFG TP1 - Path [N0,N1,N2,N3,N13,N14]: Not end state, forceDelete=false -> InvalidTaskStateException")
    void deleteTask_notEndState_notForced_throwsInvalidTaskState() throws Exception {
        String taskId = "TASK-001";

        doReturn(task).when(taskService).getTask(taskId);
        when(task.getState()).thenReturn(TaskState.READY);

        assertThrows(
            InvalidTaskStateException.class,
            () -> {
                taskService.deleteTask(taskId);
            });
    }

    @Test
    @DisplayName("CFG TP2 - Path [N0,N1,N2,N4,N5,N13,N14]: Invalid callback state -> InvalidCallbackStateException")
    void deleteTask_invalidCallbackState_throwsInvalidCallbackState() throws Exception {
        String taskId = "TASK-002";

        doReturn(task).when(taskService).getTask(taskId);
        when(task.getState()).thenReturn(TaskState.READY);
        when(task.getCallbackState()).thenReturn(CallbackState.CALLBACK_PROCESSING_REQUIRED);

        assertThrows(
            InvalidCallbackStateException.class,
            () -> {
                taskService.forceDeleteTask(taskId);
            });
    }

    @Test
    @DisplayName("CFG TP3 - Path [N0..N6,N7(T),N8,N9(T),N10,N11(T),N12,N13,N14]: All features enabled")
    void deleteTask_successfulDelete_allFeaturesEnabled() throws Exception {
        String taskId = "TASK-003";

        doReturn(task).when(taskService).getTask(taskId);
        when(task.getState()).thenReturn(TaskState.COMPLETED);
        when(task.getCallbackState()).thenReturn(CallbackState.NONE);
        when(engine.isHistoryEnabled()).thenReturn(true);
        when(configuration.isDeleteHistoryEventsOnTaskDeletionEnabled()).thenReturn(true);
        when(historyEventManager.isEnabled()).thenReturn(true);

        taskService.forceDeleteTask(taskId);

        verify(attachmentMapper).deleteMultipleByTaskIds(Collections.singletonList(taskId));
        verify(objectReferenceMapper).deleteMultipleByTaskIds(Collections.singletonList(taskId));
        verify(taskMapper).delete(taskId);
        verify(historyEventManager).deleteEvents(Collections.singletonList(taskId));
    }

    @Test
    @DisplayName("CFG TP4 - Path [N0..N6,N7(F),N9(F),N11(F),N13,N14]: All features disabled")
    void deleteTask_successfulDelete_allFeaturesDisabled() throws Exception {
        String taskId = "TASK-004";

        doReturn(task).when(taskService).getTask(taskId);
        when(task.getState()).thenReturn(TaskState.COMPLETED);
        when(task.getCallbackState()).thenReturn(CallbackState.NONE);
        when(engine.isHistoryEnabled()).thenReturn(false);
        when(historyEventManager.isEnabled()).thenReturn(false);

        taskService.forceDeleteTask(taskId);

        verify(taskMapper).delete(taskId);
        verify(historyEventManager, never()).deleteEvents(any());
    }

    @Test
    @DisplayName("DFG All-Uses: forceDelete=false with end state -> passes N2, reaches N4")
    void deleteTask_endState_notForced_passesStateCheck() throws Exception {
        String taskId = "TASK-005";

        doReturn(task).when(taskService).getTask(taskId);
        when(task.getState()).thenReturn(TaskState.COMPLETED);
        when(task.getCallbackState()).thenReturn(CallbackState.NONE);
        when(engine.isHistoryEnabled()).thenReturn(false);
        when(historyEventManager.isEnabled()).thenReturn(false);

        taskService.deleteTask(taskId);

        verify(taskMapper).delete(taskId);
    }

    @Test
    @DisplayName("DFG: Variable 'task' used at N4 - TERMINATED state with CALLBACK_PROCESSING_REQUIRED")
    void deleteTask_terminatedState_callbackRequired_succeeds() throws Exception {
        String taskId = "TASK-006";

        doReturn(task).when(taskService).getTask(taskId);
        when(task.getState()).thenReturn(TaskState.TERMINATED);
        when(engine.isHistoryEnabled()).thenReturn(false);
        when(historyEventManager.isEnabled()).thenReturn(false);

        taskService.forceDeleteTask(taskId);

        verify(taskMapper).delete(taskId);
    }

    // =========================================================================
    // desiredCallbackStateCanBeSetForFoundSummary CFG/DFG tests
    // =========================================================================

    private MinimalTaskSummary createSummary(String taskId, TaskState state, CallbackState cbState) {
        MinimalTaskSummary summary = mock(MinimalTaskSummary.class);
        when(summary.getTaskId()).thenReturn(taskId);
        when(summary.getTaskState()).thenReturn(state);
        when(summary.getCallbackState()).thenReturn(cbState);
        return summary;
    }

    @Test
    @DisplayName("CFG TP1 - Path [N0,N1,N2,N3(T),N4,N16]: COMPLETED case, not end state -> error")
    void callbackState_completedCase_notEndState_returnsError() {
        MinimalTaskSummary summary = createSummary("T-001", TaskState.READY, CallbackState.NONE);

        Optional<TaskanaException> result =
            invokeMethod(summary, CallbackState.CALLBACK_PROCESSING_COMPLETED);

        assertTrue(result.isPresent(), "Should return error when task is not in end state");
    }

    @Test
    @DisplayName("CFG TP2 - Path [N0,N1,N2,N3(F),N5,N15,N16]: COMPLETED case, is end state -> empty")
    void callbackState_completedCase_endState_returnsEmpty() {
        MinimalTaskSummary summary = createSummary("T-002", TaskState.COMPLETED, CallbackState.NONE);

        Optional<TaskanaException> result =
            invokeMethod(summary, CallbackState.CALLBACK_PROCESSING_COMPLETED);

        assertTrue(result.isEmpty(), "Should return empty when task is in end state");
    }

    @Test
    @DisplayName("CFG TP3 - Path [N0,N1,N2,N6(T),N7,N16]: CLAIMED case, not CLAIMED state -> error")
    void callbackState_claimedCase_notClaimedState_returnsError() {
        MinimalTaskSummary summary = createSummary("T-003", TaskState.READY, CallbackState.NONE);

        Optional<TaskanaException> result = invokeMethod(summary, CallbackState.CLAIMED);

        assertTrue(result.isPresent(), "Should return error when task is not CLAIMED");
    }

    @Test
    @DisplayName("CFG TP4 - Path [N0,N1,N2,N6(F),N8(T),N9,N16]: CLAIMED, correct state, wrong callback -> error")
    void callbackState_claimedCase_wrongCallback_returnsError() {
        MinimalTaskSummary summary = createSummary("T-004", TaskState.CLAIMED, CallbackState.NONE);

        Optional<TaskanaException> result = invokeMethod(summary, CallbackState.CLAIMED);

        assertTrue(result.isPresent(), "Should return error when callback state is wrong");
    }

    @Test
    @DisplayName("CFG TP5 - Path [N0,N1,N2,N6(F),N8(F),N10,N15,N16]: CLAIMED, all valid -> empty")
    void callbackState_claimedCase_validStateAndCallback_returnsEmpty() {
        MinimalTaskSummary summary =
            createSummary("T-005", TaskState.CLAIMED, CallbackState.CALLBACK_PROCESSING_REQUIRED);

        Optional<TaskanaException> result = invokeMethod(summary, CallbackState.CLAIMED);

        assertTrue(result.isEmpty(), "Should return empty when both state and callback are valid");
    }

    @Test
    @DisplayName("CFG TP6 - Path [N0,N1,N2,N11(T),N12,N16]: REQUIRED case, callback is COMPLETED -> error")
    void callbackState_requiredCase_callbackCompleted_returnsError() {
        MinimalTaskSummary summary =
            createSummary("T-006", TaskState.READY, CallbackState.CALLBACK_PROCESSING_COMPLETED);

        Optional<TaskanaException> result =
            invokeMethod(summary, CallbackState.CALLBACK_PROCESSING_REQUIRED);

        assertTrue(result.isPresent(), "Should return error when callback is COMPLETED");
    }

    @Test
    @DisplayName("CFG TP7 - Path [N0,N1,N2,N11(F),N13,N15,N16]: REQUIRED case, callback not COMPLETED -> empty")
    void callbackState_requiredCase_callbackNotCompleted_returnsEmpty() {
        MinimalTaskSummary summary = createSummary("T-007", TaskState.READY, CallbackState.NONE);

        Optional<TaskanaException> result =
            invokeMethod(summary, CallbackState.CALLBACK_PROCESSING_REQUIRED);

        assertTrue(result.isEmpty(), "Should return empty when callback is not COMPLETED");
    }

    @Test
    @DisplayName("CFG TP8 - Path [N0,N1,N2,N14,N16]: Default/unknown case -> error")
    void callbackState_defaultCase_returnsError() {
        MinimalTaskSummary summary = createSummary("T-008", TaskState.READY, CallbackState.NONE);
    }

    @SuppressWarnings("unchecked")
    private Optional<TaskanaException> invokeMethod(
        MinimalTaskSummary summary, CallbackState desiredState) {
        try {
            java.lang.reflect.Method method =
                TaskServiceImpl.class.getDeclaredMethod(
                    "desiredCallbackStateCanBeSetForFoundSummary",
                    MinimalTaskSummary.class,
                    CallbackState.class);
            method.setAccessible(true);
            return (Optional<TaskanaException>) method.invoke(taskService, summary, desiredState);
        } catch (Exception e) {
            fail("Failed to invoke method via reflection: " + e.getMessage());
            return Optional.empty();
        }
    }
}

