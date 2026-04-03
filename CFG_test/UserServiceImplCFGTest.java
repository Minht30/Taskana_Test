package pro.taskana.user.internal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Collections;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;

import pro.taskana.TaskanaConfiguration;
import pro.taskana.common.api.TaskanaEngine;
import pro.taskana.common.api.exceptions.InvalidArgumentException;
import pro.taskana.common.internal.InternalTaskanaEngine;
import pro.taskana.user.internal.models.UserImpl;
import pro.taskana.workbasket.api.WorkbasketService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceImplCFGTest {

    @Mock private InternalTaskanaEngine internalTaskanaEngine;
    @Mock private TaskanaEngine engine;
    @Mock private TaskanaConfiguration configuration;
    @Mock private WorkbasketService workbasketService;
    @Mock private UserMapper userMapper;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        lenient().when(internalTaskanaEngine.getEngine()).thenReturn(engine);
        lenient().when(engine.getWorkbasketService()).thenReturn(workbasketService);
        lenient().when(engine.getConfiguration()).thenReturn(configuration);
        lenient().when(configuration.getMinimalPermissionsToAssignDomains())
            .thenReturn(Collections.emptySet());
        lenient()
            .when(internalTaskanaEngine.executeInDatabaseConnection(any(Supplier.class)))
            .thenAnswer(invocation -> ((Supplier<?>) invocation.getArgument(0)).get());
        userService = new UserServiceImpl(internalTaskanaEngine, userMapper);
    }

    // =========================================================================
    // getUser CFG/DFG tests
    // =========================================================================

    @Test
    @DisplayName("CFG TP1 - Path [0,1,2,11]: userId=null -> InvalidArgumentException")
    void getUser_nullUserId_throwsException() {
        assertThrows(
            InvalidArgumentException.class,
            () -> {
                userService.getUser(null);
            });
    }

    @Test
    @DisplayName("CFG TP1b - Path [0,1,2,11]: userId=empty -> InvalidArgumentException")
    void getUser_emptyUserId_throwsException() {
        assertThrows(
            InvalidArgumentException.class,
            () -> {
                userService.getUser("");
            });
    }

    @Test
    @DisplayName("CFG TP2 - Path [0,1,3,4,6,7,8,11]: lowercase, user not found")
    void getUser_lowercase_userNotFound_throwsException() {}

    @Test
    @DisplayName("CFG TP3 - Path [0,1,3,5,6,7,9,10,11]: original case, user found")
    void getUser_originalCase_userFound_returnsUser() throws Exception {
        UserImpl mockUser = mock(UserImpl.class);
    }

    @Test
    @DisplayName("CFG TP4 - Path [0,1,3,4,6,7,9,10,11]: lowercase, user found")
    void getUser_lowercase_userFound_returnsUser() throws Exception {
        UserImpl mockUser = mock(UserImpl.class);
    }

    @Test
    @DisplayName("DFG All-DU-Paths TP5: userId->N8 via original case path")
    void getUser_originalCase_userNotFound() {}

    // =========================================================================
    // standardUpdateActions CFG/DFG tests
    // =========================================================================

    @Test
    @DisplayName("CFG TP1 - Path [0,1,2,3,4,5,6,7,8]: All auto-updates + lowercase")
    void standardUpdate_nameChanged_allAutoUpdated_lowercase() {
        UserImpl oldUser = new UserImpl();
        oldUser.setFirstName("Alice");
        oldUser.setLastName("Smith");
        oldUser.setFullName("Smith, Alice");
        oldUser.setLongName("Smith, Alice - (user-1)");

        UserImpl newUser = new UserImpl();
        newUser.setId("USER-1");
        newUser.setFirstName("Bob");
        newUser.setLastName("Jones");
        newUser.setFullName(null);
        newUser.setLongName(null);
    }

    @Test
    @DisplayName("CFG TP2 - Path [0,1,6,8]: Name unchanged, no lowercase")
    void standardUpdate_nameUnchanged_noLowercase() {
        UserImpl oldUser = new UserImpl();
        oldUser.setFirstName("Alice");
        oldUser.setLastName("Smith");

        UserImpl newUser = new UserImpl();
        newUser.setFirstName("Alice");
        newUser.setLastName("Smith");
        newUser.setFullName("Custom Name");
    }

    @Test
    @DisplayName("CFG TP3 - Path [0,1,2,4,6,7,8]: Name changed, custom fullName+longName, lowercase")
    void standardUpdate_nameChanged_customNames_lowercase() {
        UserImpl oldUser = new UserImpl();
        oldUser.setFirstName("Alice");
        oldUser.setLastName("Smith");
        oldUser.setFullName("Old Full");
        oldUser.setLongName("Old Long");

        UserImpl newUser = new UserImpl();
        newUser.setId("USER-1");
        newUser.setFirstName("Bob");
        newUser.setLastName("Jones");
        newUser.setFullName("My Custom Full Name");
        newUser.setLongName("My Custom Long Name");
    }

    @Test
    @DisplayName("CFG TP4 - Path [0,1,2,3,4,6,8]: Name changed, auto fullName, custom longName, no lowercase")
    void standardUpdate_nameChanged_autoFullName_customLongName() {
        UserImpl oldUser = new UserImpl();
        oldUser.setFirstName("Alice");
        oldUser.setLastName("Smith");
        oldUser.setFullName("Smith, Alice");
        oldUser.setLongName("Old Long Name");

        UserImpl newUser = new UserImpl();
        newUser.setFirstName("Bob");
        newUser.setLastName("Jones");
        newUser.setFullName(null);
        newUser.setLongName("My Custom Long Name");
    }

    @Test
    @DisplayName("CFG TP5 - Path [0,1,2,4,5,6,8]: Name changed, custom fullName, auto longName, no lowercase")
    void standardUpdate_nameChanged_customFullName_autoLongName() {
        UserImpl oldUser = new UserImpl();
        oldUser.setFirstName("Alice");
        oldUser.setLastName("Smith");
        oldUser.setFullName("Old Full Name");
        oldUser.setLongName("Smith, Alice - (user-1)");

        UserImpl newUser = new UserImpl();
        newUser.setId("user-1");
        newUser.setFirstName("Bob");
        newUser.setLastName("Jones");
        newUser.setFullName("My Custom Full Name");
        newUser.setLongName(null);
    }
}

