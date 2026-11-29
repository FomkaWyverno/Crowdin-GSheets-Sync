package ua.wyverno.console.commands;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.wyverno.AppState;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExitCommandTest {

    @Mock
    private AppState appState;

    @InjectMocks
    private ExitCommand command;

    @Test
    void execute_stopsAppState() {
        command.execute(new String[]{});

        verify(appState, times(1)).stop();
    }

    @Test
    void execute_ignoresArguments() {
        command.execute(new String[]{"now", "force"});

        verify(appState, times(1)).stop();
    }

    @Test
    void execute_whenAppStateThrowsException_propagatesException() {
        doThrow(new IllegalStateException("Cannot stop")).when(appState).stop();

        assertThrows(IllegalStateException.class, () -> command.execute(new String[]{}));
        verify(appState).stop();
    }

    @Test
    void execute_withRealAppState_changesRunningStateToFalse() {
        AppState realAppState = new AppState();
        assertTrue(realAppState.isRunning());

        ExitCommand exitCommand = new ExitCommand(realAppState);
        exitCommand.execute(new String[]{});

        assertFalse(realAppState.isRunning());
    }
}
