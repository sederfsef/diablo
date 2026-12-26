package diadlo.utils.commands.suggestions;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.List;

@Environment(EnvType.CLIENT)
public final class CommandSuggestionState {
    public static final int MAX_VISIBLE = 10;
    private List<CommandSuggestions.SuggestionEntry> entries = List.of();
    private int selectionIndex = 0;
    private int scrollOffset = 0;
    private String lastInput = null;
    private CommandSuggestionOverlay.Layout layout = null;

    public void refresh(String input) {
        if (input == null) {
            this.clear();
        } else if (!input.equals(this.lastInput)) {
            this.lastInput = input;
            List<CommandSuggestions.SuggestionEntry> newEntries = List.of();
            if (CommandSuggestionManager.supportsInput(input)) {
                CommandSuggestions.SuggestionSet set = CommandSuggestionManager.collect(input);
                if (set != null && !set.isEmpty()) {
                    newEntries = set.entries();
                }
            }

            this.entries = newEntries;
            this.selectionIndex = 0;
            this.scrollOffset = 0;
            this.layout = null;
        }
    }

    public void clear() {
        this.entries = List.of();
        this.selectionIndex = 0;
        this.scrollOffset = 0;
        this.lastInput = null;
        this.layout = null;
    }

    public boolean isActive() {
        return !this.entries.isEmpty();
    }

    public List<CommandSuggestions.SuggestionEntry> getEntries() {
        return this.entries;
    }

    public int getSelectionIndex() {
        return this.selectionIndex;
    }

    public int getScrollOffset() {
        return this.scrollOffset;
    }

    public void setLayout(CommandSuggestionOverlay.Layout layout) {
        this.layout = layout;
    }

    public CommandSuggestionOverlay.Layout getLayout() {
        return this.layout;
    }

    public void move(int delta) {
        if (!this.entries.isEmpty()) {
            int size = this.entries.size();
            this.selectionIndex = ((this.selectionIndex + delta) % size + size) % size;
            this.ensureVisible();
        }
    }

    public void setSelectionIndex(int index) {
        if (index >= 0 && index < this.entries.size()) {
            this.selectionIndex = index;
            this.ensureVisible();
        }
    }

    public void scroll(int delta) {
        if (this.entries.size() > 10) {
            int max = this.entries.size() - 10;
            this.scrollOffset = Math.max(0, Math.min(max, this.scrollOffset + delta));
        }
    }

    private void ensureVisible() {
        if (this.selectionIndex < this.scrollOffset) {
            this.scrollOffset = this.selectionIndex;
        } else if (this.selectionIndex >= this.scrollOffset + 10) {
            this.scrollOffset = this.selectionIndex - 10 + 1;
        }
    }

    public CommandSuggestions.SuggestionEntry getSelectedEntry() {
        if (this.entries.isEmpty()) {
            return null;
        } else {
            int index = Math.max(0, Math.min(this.entries.size() - 1, this.selectionIndex));
            return this.entries.get(index);
        }
    }
}
