package ua.wyverno.sync.crowdin;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.wyverno.google.sheets.model.GoogleSpreadsheet;
import ua.wyverno.sync.crowdin.directories.results.SyncDirectoriesResult;
import ua.wyverno.sync.crowdin.directories.services.SyncCrowdinDirectoriesService;
import ua.wyverno.sync.crowdin.files.services.SyncCrowdinFilesService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SynchronizationCrowdinServiceTest {

    @Mock
    SyncCrowdinDirectoriesService directoriesService;
    @Mock
    SyncCrowdinFilesService filesService;
    @InjectMocks
    SynchronizationCrowdinService service;

    @Test
    void syncsDirectoriesThenFilesUsingDirectoriesResult() {
        GoogleSpreadsheet spreadsheet = mock(GoogleSpreadsheet.class);
        SyncDirectoriesResult dirsResult = mock(SyncDirectoriesResult.class);
        when(directoriesService.synchronizeToDirectories(spreadsheet)).thenReturn(dirsResult);

        service.synchronizeToCrowdin(spreadsheet);

        InOrder order = inOrder(directoriesService, filesService);
        order.verify(directoriesService).synchronizeToDirectories(spreadsheet);
        order.verify(filesService).synchronizeToFiles(dirsResult);
    }

    @Test
    void directoriesFailureSkipsFiles() {
        GoogleSpreadsheet spreadsheet = mock(GoogleSpreadsheet.class);
        when(directoriesService.synchronizeToDirectories(spreadsheet)).thenThrow(new IllegalStateException("boom"));

        assertThrows(IllegalStateException.class, () -> service.synchronizeToCrowdin(spreadsheet));

        verifyNoInteractions(filesService);
    }
}