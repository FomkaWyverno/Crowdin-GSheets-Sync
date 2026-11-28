package ua.wyverno.console.commands;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import ua.wyverno.console.CommandCollector;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class HelpCommandTest {

    @Mock
    CommandCollector commandCollector;
    @InjectMocks
    HelpCommand helpCommand;

    @Test
    void printsTitleAndCommandsSortedByName(CapturedOutput output) {
        Map<String, String> commands = new LinkedHashMap<>();
        commands.put("/sync", "Run sync");
        commands.put("/exit", "Exit app");
        commands.put("/help", "Print help");
        when(commandCollector.getCommandDescription()).thenReturn(commands);

        helpCommand.execute(new String[]{});

        String out = output.getOut();
        assertThat(out).contains("List Commands");
        assertThat(out.indexOf("/exit")).isLessThan(out.indexOf("/help"));
        assertThat(out.indexOf("/help")).isLessThan(out.indexOf("/sync"));
    }

    @Test
    void alignsMultilineDescriptionUnderFirstLine(CapturedOutput output) {
        Map<String, String> commands = new LinkedHashMap<>();
        commands.put("/a", "line1\nline2");
        commands.put("/bbbb", "x");
        when(commandCollector.getCommandDescription()).thenReturn(commands);

        helpCommand.execute(new String[]{});

        assertThat(output.getOut()).contains("/a    - line1\n        line2\n");
    }

    @Test
    void separatorLinesMatchTitleWidth(CapturedOutput output) {
        Map<String, String> commands = new LinkedHashMap<>();
        commands.put("/sync", "Run sync");
        commands.put("/help", "Print help");
        when(commandCollector.getCommandDescription()).thenReturn(commands);

        helpCommand.execute(new String[]{});

        List<String> lines = output.getOut().lines().toList();
        int width = lines.get(0).length();
        assertThat(lines.stream().filter(l -> l.matches("-+")))
                .isNotEmpty()
                .allMatch(l -> l.length() == width);
    }

    @Test
    void emptyCommandListDoesNotCrash() {
        when(commandCollector.getCommandDescription()).thenReturn(Map.of());

        assertDoesNotThrow(() -> helpCommand.execute(new String[]{}));
    }
}