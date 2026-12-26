package diadlo.utils.commands.suggestions;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.engine.command.BaseCommand;
import diadlo.engine.command.Command;
import diadlo.engine.core.Delta;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public final class CommandSuggestionManager {
    private CommandSuggestionManager() {}

    public static boolean supportsInput(String input) {
        if (input == null || !input.startsWith(".")) {
            return false;
        } else if (".".equals(input)) {
            return true;
        } else {
            String query = input.substring(1).toLowerCase();
            if (Delta.h() != null && Delta.h().d() != null && Delta.h().d().u() != null) {
                for (BaseCommand cmd : Delta.h().d().u().b()) {
                    Command ann = cmd.getClass().getAnnotation(Command.class);
                    if (ann != null) {
                        String name = ann.a().toLowerCase();
                        if (name.startsWith(query) || query.startsWith(name)) {
                            return true;
                        }
                    }
                }
            }

            return false;
        }
    }

    public static CommandSuggestions.SuggestionSet collect(String input) {
        return input != null && input.startsWith(".")
                ? CommandSuggestions.of(collectAliasEntries(input))
                : null;
    }

    private static List<CommandSuggestions.SuggestionEntry> collectAliasEntries(String input) {
        List<CommandSuggestions.SuggestionEntry> entries = new ArrayList<>();
        String query =
                input != null && input.startsWith(".") ? input.substring(1).toLowerCase() : "";
        if (Delta.h() != null && Delta.h().d() != null && Delta.h().d().u() != null) {
            for (BaseCommand cmd : Delta.h().d().u().b()) {
                Command ann = cmd.getClass().getAnnotation(Command.class);
                if (ann != null) {
                    String name = ann.a();
                    String fullName = "." + name;
                    if (query.isEmpty() || name.toLowerCase().startsWith(query)) {
                        String suffix =
                                name.toLowerCase().startsWith(query)
                                        ? name.substring(query.length())
                                        : "";
                        entries.add(
                                new CommandSuggestions.SuggestionEntry(
                                        fullName, "Команда ." + name, suffix, false));
                    }
                }
            }
        }

        return entries;
    }
}
