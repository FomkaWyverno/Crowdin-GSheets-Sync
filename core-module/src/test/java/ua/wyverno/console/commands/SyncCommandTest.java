package ua.wyverno.console.commands;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import ua.wyverno.sync.SynchronizationService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class SyncCommandTest {

    @Mock
    SynchronizationService synchronizationService;
    @InjectMocks
    SyncCommand command;

    @Test
    void runsSynchronizationOnce(CapturedOutput output) {
        command.execute(new String[]{});

        verify(synchronizationService, times(1)).synchronizeTranslations();
        assertThat(output).containsIgnoringCase("synchronization");
    }

    @Test
    void ignoresExtraArguments() {
        command.execute(new String[]{"whatever"});

        verify(synchronizationService).synchronizeTranslations();
    }

    @Test
    void doesNotSwallowServiceExceptions() {
        doThrow(new IllegalStateException("boom")).when(synchronizationService).synchronizeTranslations();

        assertThrows(IllegalStateException.class, () -> command.execute(new String[]{}));
    }
}