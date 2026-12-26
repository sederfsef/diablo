package diadlo.utils.commands.suggestions;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

@Environment(EnvType.CLIENT)
public abstract class AbstractSubCommandSuggestions implements CommandSuggestionProvider {
    public abstract List<String> commandAliases();

    protected abstract Map<String, AbstractSubCommandSuggestions.SubCommand> subCommands();

    protected abstract String aliasDescription();

    protected abstract List<CommandSuggestions.SuggestionEntry> argumentEntries(
            String var1, int var2, String var3);

    @Override
    public List<String> aliases() {
        return this.commandAliases();
    }

    @Override
    public boolean supportsInput(String input) {
        return this.findAlias(input) != null || this.matchesAliasPrefix(input);
    }

    @Override
    public CommandSuggestions.SuggestionSet collect(String input) {
        AbstractSubCommandSuggestions.AliasMatch alias = this.findAlias(input);
        if (alias == null) {
            return null;
        } else {
            String argsPortion = input.substring(alias.aliasEnd());
            if (argsPortion.isEmpty()) {
                return CommandSuggestions.of(this.buildCommandEntries("", 0));
            } else {
                int leadingSpaces = countLeadingWhitespace(argsPortion);
                String rest = argsPortion.substring(leadingSpaces);
                if (rest.isEmpty()) {
                    return CommandSuggestions.of(this.buildCommandEntries("", leadingSpaces));
                } else {
                    boolean endsWithSpace =
                            Character.isWhitespace(argsPortion.charAt(argsPortion.length() - 1));
                    String[] parts = rest.split("\\s+");
                    if (parts.length == 1 && !endsWithSpace) {
                        return CommandSuggestions.of(
                                this.buildCommandEntries(parts[0], leadingSpaces));
                    } else {
                        String subCommand = this.resolveCommand(parts[0]);
                        if (subCommand == null) {
                            return null;
                        } else {
                            AbstractSubCommandSuggestions.SubCommand metadata =
                                    this.subCommands().get(subCommand);
                            if (metadata != null && metadata.takesArgument()) {
                                int argIndex;
                                String partial;
                                if (endsWithSpace) {
                                    argIndex = parts.length - 1;
                                    partial = "";
                                } else {
                                    argIndex = parts.length - 2;
                                    partial = parts[parts.length - 1];
                                }

                                if (argIndex < 0) {
                                    return null;
                                } else {
                                    List<CommandSuggestions.SuggestionEntry> entries =
                                            this.argumentEntries(subCommand, argIndex, partial);
                                    return CommandSuggestions.of(
                                            entries == null ? List.of() : entries);
                                }
                            } else {
                                return null;
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public List<CommandSuggestions.SuggestionEntry> collectAliasSuggestions(String input) {
        if (input == null) {
            return List.of();
        } else if (".".equals(input)) {
            return this.buildAllAliasEntries();
        } else {
            return !input.startsWith(".") ? List.of() : this.buildPartialAliasEntries(input);
        }
    }

    private List<CommandSuggestions.SuggestionEntry> buildCommandEntries(
            String partialToken, int leadingSpaces) {
        String normalized = partialToken.toLowerCase(Locale.ROOT);
        List<CommandSuggestions.SuggestionEntry> entries = new ArrayList<>();

        for (Entry<String, AbstractSubCommandSuggestions.SubCommand> entry :
                this.subCommands().entrySet()) {
            String command = entry.getKey();
            if (normalized.isEmpty() || command.startsWith(normalized)) {
                entries.add(
                        this.createCommandSuggestion(
                                partialToken, leadingSpaces, command, entry.getValue()));
            }
        }

        return entries;
    }

    private List<CommandSuggestions.SuggestionEntry> buildAllAliasEntries() {
        List<CommandSuggestions.SuggestionEntry> entries = new ArrayList<>();

        for (String alias : this.commandAliases()) {
            entries.add(
                    new CommandSuggestions.SuggestionEntry(
                            alias, this.aliasDescription(), alias.substring(1), false));
        }

        return entries;
    }

    private List<CommandSuggestions.SuggestionEntry> buildPartialAliasEntries(String partialInput) {
        List<CommandSuggestions.SuggestionEntry> entries = new ArrayList<>();

        for (String alias : this.commandAliases()) {
            if (alias.startsWith(partialInput)) {
                entries.add(
                        new CommandSuggestions.SuggestionEntry(
                                alias,
                                this.aliasDescription(),
                                alias.substring(partialInput.length()),
                                false));
            }
        }

        return entries;
    }

    private CommandSuggestions.SuggestionEntry createCommandSuggestion(
            String partialToken,
            int leadingSpaces,
            String command,
            AbstractSubCommandSuggestions.SubCommand metadata) {
        StringBuilder completion = new StringBuilder();
        if (partialToken.isEmpty() && leadingSpaces == 0) {
            completion.append(' ');
        }

        if (partialToken.isEmpty()) {
            completion.append(command);
        } else {
            completion.append(command.substring(partialToken.length()));
        }

        if (metadata.takesArgument()
                && (completion.length() == 0
                        || completion.charAt(completion.length() - 1) != ' ')) {
            completion.append(' ');
        }

        return new CommandSuggestions.SuggestionEntry(
                metadata.usage(),
                metadata.description(),
                normalizeCompletionSuffix(completion.toString()),
                false);
    }

    protected static CommandSuggestions.SuggestionEntry argumentEntry(
            String value, String description, String partialArgument) {
        String completion =
                value.length() >= partialArgument.length()
                        ? value.substring(partialArgument.length())
                        : value;
        return new CommandSuggestions.SuggestionEntry(
                value, description, normalizeCompletionSuffix(completion), false);
    }

    protected AbstractSubCommandSuggestions.AliasMatch findAlias(String input) {
        if (input == null) {
            return null;
        } else {
            for (String alias : this.commandAliases()) {
                if (input.length() >= alias.length()
                        && input.regionMatches(true, 0, alias, 0, alias.length())) {
                    if (input.length() == alias.length()) {
                        return new AbstractSubCommandSuggestions.AliasMatch(alias.length());
                    }

                    char next = input.charAt(alias.length());
                    if (Character.isWhitespace(next)) {
                        return new AbstractSubCommandSuggestions.AliasMatch(alias.length());
                    }
                }
            }

            return null;
        }
    }

    protected static int countLeadingWhitespace(String value) {
        int index = 0;

        while (index < value.length() && Character.isWhitespace(value.charAt(index))) {
            index++;
        }

        return index;
    }

    private String resolveCommand(String commandToken) {
        for (String command : this.subCommands().keySet()) {
            if (command.equalsIgnoreCase(commandToken)) {
                return command;
            }
        }

        return null;
    }

    protected static String normalizeCompletionSuffix(String suffix) {
        if (suffix == null) {
            return null;
        } else {
            return suffix.isEmpty() ? null : suffix;
        }
    }

    @Override
    public boolean matchesAliasPrefix(String input) {
        if (input != null && input.startsWith(".")) {
            for (String alias : this.commandAliases()) {
                if (alias.startsWith(input)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    protected record AliasMatch(int aliasEnd) {}

    @Environment(EnvType.CLIENT)
    public record SubCommand(
            String name, String usage, String description, boolean takesArgument) {}
}
