package pro.taskana.workbasket.internal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pro.taskana.common.api.TaskanaEngine;
import pro.taskana.common.api.TaskanaRole;
import pro.taskana.common.api.security.CurrentUserContext;
import pro.taskana.common.internal.InternalTaskanaEngine;
import pro.taskana.spi.history.api.events.workbasket.WorkbasketHistoryEvent;
import pro.taskana.spi.history.internal.HistoryEventManager;
import pro.taskana.task.api.TaskQuery;
import pro.taskana.task.api.TaskService;
import pro.taskana.task.api.TaskState;
import pro.taskana.workbasket.api.WorkbasketType;
import pro.taskana.workbasket.api.WorkbasketService;
import pro.taskana.workbasket.api.exceptions.WorkbasketInUseException;
import pro.taskana.workbasket.api.exceptions.WorkbasketNotFoundException;
import pro.taskana.workbasket.api.models.Workbasket;
import pro.taskana.workbasket.internal.models.WorkbasketImpl;

@ExtendWith(MockitoExtension.class)
class WorkbasketServiceImplCFGTest {

    @Mock private InternalTaskanaEngine taskanaEngine;
    @Mock private TaskanaEngine engine;
    @Mock private WorkbasketMapper workbasketMapper;
    @Mock private DistributionTargetMapper distributionTargetMapper;
    @Mock private WorkbasketAccessMapper workbasketAccessMapper;
    @Mock private TaskService taskService;
    @Mock private TaskQuery taskQuery;
    @Mock private CurrentUserContext currentUserContext;
    @Mock private HistoryEventManager historyEventManager;

    private WorkbasketServiceImpl workbasketService;

    @BeforeEach
    void setUp() {
        lenient().when(taskanaEngine.getEngine()).thenReturn(engine);
        lenient().when(engine.getCurrentUserContext()).thenReturn(currentUserContext);
        lenient().when(currentUserContext.getUserid()).thenReturn("user-1");
        lenient().when(engine.getTaskService()).thenReturn(taskService);
        lenient().when(taskService.createTaskQuery()).thenReturn(taskQuery);
        lenient().when(taskQuery.workbasketIdIn(anyString())).thenReturn(taskQuery);
        lenient().when(taskQuery.stateNotIn(any(TaskState[].class))).thenReturn(taskQuery);
        lenient().when(taskQuery.count()).thenReturn(0L, 0L);
        lenient()
            .when(engine.runAsAdmin(any(Supplier.class)))
            .thenAnswer(invocation -> ((Supplier<?>) invocation.getArgument(0)).get());
        workbasketService =
            spy(
                new WorkbasketServiceImpl(
                    taskanaEngine,
                    historyEventManager,
                    workbasketMapper,
                    distributionTargetMapper,
                    workbasketAccessMapper));
    }

    // =========================================================================
    // CFG Coverage Tests
    // =========================================================================

    @Test
    @DisplayName("CFG TP1 - Path [N0..N3(T),N4(T),N5,N6,N17,N18]: Workbasket not found, debug enabled")
    void deleteWorkbasket_notFound_debugEnabled_throwsException() throws Exception {
        // Covers: N0-N6,N17,N18; Edges E1-E4,E6,E8,E9,E23
        // DFG: DU1(wbId->N1), DU2(wbId->N2), DU3(wbId->N4 in log)
        String workbasketId = "WB-GONE";

        doThrow(new WorkbasketNotFoundException(workbasketId))
            .when(workbasketService)
            .getWorkbasket(workbasketId);

        assertThrows(WorkbasketNotFoundException.class, () -> {
            workbasketService.deleteWorkbasket(workbasketId);
        });
    }

    @Test
    @DisplayName("CFG TP2 - Path [N0..N3(F),N7,N8(T),N9,N17,N18]: Workbasket in use")
    void deleteWorkbasket_inUse_throwsException() throws Exception {
        // Covers: N7,N8,N9; Edges E5,E10,E11,E13
        // DFG: DU4(wbId->N7), DU5(wbId->N9), DU10(countNotCompleted T-edge)
        String workbasketId = "WB-BUSY";
        WorkbasketImpl workbasket = mock(WorkbasketImpl.class);

        doReturn(workbasket).when(workbasketService).getWorkbasket(workbasketId);
        when(taskQuery.count()).thenReturn(5L);
        // 5 tasks not completed -> workbasket in use

        assertThrows(WorkbasketInUseException.class, () -> {
            workbasketService.deleteWorkbasket(workbasketId);
        });
    }

    @Test
    @DisplayName("CFG TP3 - Path [N0..N10,N11(T),N12,N13(T),N14,N16..N18]: Delete now with history")
    void deleteWorkbasket_canDeleteNow_historyEnabled() throws Exception {
        // Covers: N10-N14,N16; Edges E12,E14,E15,E17,E18,E20,E22
        // DFG: DU6,DU7(wbId->N10,N12), DU9(wbToDelete->N14), DU11(countNotCompleted F-edge)
        // DFG: DU12(countTasks), DU13(canBeDeletedNow T-edge), DU15(canBeDeletedNow->N16), DU16(details)
        String workbasketId = "WB-EMPTY";
        WorkbasketImpl workbasket = mock(WorkbasketImpl.class);

        doReturn(workbasket).when(workbasketService).getWorkbasket(workbasketId);
        when(workbasket.getType()).thenReturn(WorkbasketType.GROUP);
        when(taskQuery.count()).thenReturn(0L, 0L);
        // 0 not completed, 0 total -> can delete now
        when(historyEventManager.isEnabled()).thenReturn(true);

        boolean result = workbasketService.deleteWorkbasket(workbasketId);

        assertTrue(result, "Should return true when workbasket is deleted immediately");
        verify(workbasketMapper).delete(workbasketId);
    }

    @Test
    @DisplayName("CFG TP4 - Path [N0..N10,N11(F),N15,N16..N18]: Mark for deletion")
    void deleteWorkbasket_cannotDeleteNow_marksForDeletion() throws Exception {
        // Covers: N15; Edges E16,E21
        // DFG: DU8(wbId->N15), DU14(canBeDeletedNow F-edge)
        String workbasketId = "WB-DONE";
        WorkbasketImpl workbasket = mock(WorkbasketImpl.class);

        doReturn(workbasket).when(workbasketService).getWorkbasket(workbasketId);
        when(taskQuery.count()).thenReturn(0L, 3L);
        when(workbasketMapper.findById(workbasketId)).thenReturn(workbasket);
        // 0 not completed, but 3 total tasks -> mark for deletion

        boolean result = workbasketService.deleteWorkbasket(workbasketId);

        assertFalse(result, "Should return false when workbasket is marked for deletion");
    }

    @Test
    @DisplayName("CFG TP5 - Path [N0..N11(T),N12,N13(F),N16..N18]: Delete now, history disabled")
    void deleteWorkbasket_canDeleteNow_historyDisabled() throws Exception {
        // Covers: Edge E19
        String workbasketId = "WB-CLEAN";
        WorkbasketImpl workbasket = mock(WorkbasketImpl.class);

        doReturn(workbasket).when(workbasketService).getWorkbasket(workbasketId);
        when(taskQuery.count()).thenReturn(0L, 0L);
        when(historyEventManager.isEnabled()).thenReturn(false);

        boolean result = workbasketService.deleteWorkbasket(workbasketId);

        assertTrue(result, "Should return true when deleted without history");
        verify(workbasketMapper).delete(workbasketId);
        verify(historyEventManager, never()).createEvent(any(WorkbasketHistoryEvent.class));
    }
}
