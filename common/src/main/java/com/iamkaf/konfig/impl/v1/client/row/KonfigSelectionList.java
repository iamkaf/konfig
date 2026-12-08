package com.iamkaf.konfig.impl.v1.client.row;

import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.ApiStatus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
//? if >=1.21.9 {
import net.minecraft.client.gui.navigation.ScreenRectangle;
//?}
//? if <1.21.9 {
import com.iamkaf.konfig.impl.v1.client.render.KonfigRenderContext;
import net.minecraft.client.gui.components.AbstractWidget;
//? if >=1.20 {
import net.minecraft.client.gui.GuiGraphics;
//?} else {
import com.mojang.blaze3d.vertex.PoseStack;
//?}
//? if >=1.21.4
import java.util.Optional;
import java.util.List;
//?}

/**
 * Selection list whose rows keep their own heights on every line. From 1.21.9 vanilla stores row heights; below it
 * AbstractSelectionList lays rows out at one fixed itemHeight, so this class owns layout, hit testing and row
 * rendering there, using the 1.21.9 geometry.
 */
@ApiStatus.Internal
public abstract class KonfigSelectionList<E extends KonfigListRow<E>> extends ContainerObjectSelectionList<E> {
    protected KonfigSelectionList(Minecraft minecraft, int width, int height, int y, int defaultRowHeight) {
//? if >=1.20.3 {
        super(minecraft, width, height, y, defaultRowHeight);
//?} else {
        super(minecraft, width, height, y, y + height, defaultRowHeight);
//?}
//? if <=1.20.4
        this.setRenderBackground(false);
//? if <=1.20.1
        this.setRenderTopAndBottom(false);
    }

    /** Adds a row that occupies {@code height} pixels, including 2px padding on each side. */
    public final void addRow(E row, int height) {
//? if >=1.21.9 {
        row.attach(this);
        this.addEntry(row, height);
//?} else {
        row.attach(this, height);
        this.addEntry(row);
//?}
    }

    public final double scrollOffset() {
//? if >=1.21.4 {
        return this.scrollAmount();
//?} else {
        return this.getScrollAmount();
//?}
    }

    public final void setLeft(int x) {
//? if >=1.20.3 {
        this.setX(x);
//?} else {
        this.setLeftPos(x);
//?}
    }

    /** Scrolls a row into view. A row taller than the list is aligned to the list top. */
    public final void revealRow(E row) {
//? if >=1.21.9 {
        if (this.tallerThanList(row)) {
            this.alignTop(row);
        } else {
            super.scrollToEntry(row);
        }
//?} else {
        if (this.tallerThanList(row)) {
            this.alignTop(row);
        } else {
            this.ensureVisible(row);
        }
//?}
    }

//? if >=1.21.9 {
    // Vanilla calls this whenever a clipped row is selected, including by mouse click, and on every keyboard
    // selection. For a row taller than the list it would scroll to the row's bottom and move the clicked control out
    // of view, so a partly visible tall row keeps its scroll and a hidden one is aligned to the list top. Keyboard
    // focus then scrolls to the focused control in revealFocusedChild.
    @Override
    protected void scrollToEntry(E row) {
        if (!this.tallerThanList(row)) {
            super.scrollToEntry(row);
        } else if (row.getY() + row.getHeight() <= this.getY() || row.getY() >= this.getBottom()) {
            this.alignTop(row);
        }
    }

    /** Scrolls a control that keyboard navigation focused inside a row taller than the list into view. */
    final void revealFocusedChild(KonfigListRow<E> row, GuiEventListener child) {
        if (!this.minecraft.getLastInputType().isKeyboard() || !this.tallerThanList(row)) {
            return;
        }
        ScreenRectangle bounds = row.currentBounds(child);
        if (bounds == null) {
            return;
        }
        int above = bounds.top() - this.getY() - 2;
        int below = this.getBottom() - 2 - bounds.bottom();
        if (above < 0) {
            this.setScrollAmount(this.scrollAmount() + above);
        } else if (below < 0) {
            this.setScrollAmount(this.scrollAmount() - below);
        }
    }

    private boolean tallerThanList(KonfigListRow<E> row) {
        return row.getHeight() > this.getHeight() - 4;
    }

    private void alignTop(E row) {
        this.setScrollAmount(this.scrollAmount() + row.getY() - this.getY() - 2);
    }
//?}

    /** Top edge of the visible row area. */
    public final int listTop() {
//? if >=1.20.3 {
        return this.getY();
//?} else {
        return this.y0;
//?}
    }

    /** Bottom edge of the visible row area. */
    public final int listBottom() {
//? if >=1.20.3 {
        return this.getBottom();
//?} else {
        return this.y1;
//?}
    }

//? if >=26.1 {
    @Override
    protected int scrollBarX() {
        return this.getRight() - this.scrollbarWidth();
    }
//?} elif >=1.21.4 {
    @Override
    protected int scrollBarX() {
        return this.getRight() - 6;
    }
//?} elif >=1.20.3 {
    @Override
    protected int getScrollbarPosition() {
        return this.getRight() - 6;
    }
//?} else {
    @Override
    protected int getScrollbarPosition() {
        return this.x1 - 6;
    }
//?}

//? if <1.21.9 {
    // Layout: rows start 2px below the list top, content is inset 2px, and the scroll range is the sum of row heights
    // plus 4. This matches AbstractSelectionList from 1.21.9.
    @Override
    public int getRowTop(int index) {
        int y = this.listTop() + 4 - (int) this.scrollOffset();
        List<E> rows = this.children();
        for (int i = 0; i < index; i++) {
            y += rows.get(i).slotHeight();
        }
        return y;
    }

//? if >=1.21.4 {
    @Override
    protected int contentHeight() {
        return this.rowsHeight() + 4;
    }
//?} else {
    @Override
    protected int getMaxPosition() {
        return this.rowsHeight();
    }
//?}

    // Vanilla calls this on keyboard focus. A row taller than the list keeps its scroll while partly visible, as in
    // scrollToEntry from 1.21.9, and its focused control is revealed instead. Before 1.19.4 that control is already
    // set here; from 1.19.4 it is set afterwards and KonfigListRow.setFocused reveals it.
    @Override
    protected void ensureVisible(E row) {
        int index = row == null ? -1 : this.children().indexOf(row);
        if (index < 0) {
            return;
        }
        if (this.tallerThanList(row)) {
            int rowY = this.getRowTop(index) - 2;
            GuiEventListener child = row.getFocused();
            if (child != null) {
                this.revealFocusedChild(row, child);
            } else if (rowY + row.slotHeight() <= this.listTop() || rowY >= this.listBottom()) {
                this.alignTop(row);
            }
            return;
        }
        int above = this.getRowTop(index) - 2 - this.listTop() - 2;
        if (above < 0) {
            this.setScrollAmount(this.scrollOffset() + above);
        }
        int below = this.listBottom() - (this.getRowTop(index) - 2) - row.slotHeight() - 2;
        if (below < 0) {
            this.setScrollAmount(this.scrollOffset() - below);
        }
    }

    /** Scrolls a control that keyboard navigation focused inside a row taller than the list into view. */
    final void revealFocusedChild(KonfigListRow<E> row, GuiEventListener child) {
//? if >=1.19.4
        if (!this.minecraft.getLastInputType().isKeyboard()) { return; }
        if (!this.tallerThanList(row) || !(child instanceof AbstractWidget widget)) {
            return;
        }
        int top = row.currentTop(widget);
        if (top == Integer.MIN_VALUE) {
            return;
        }
        int above = top - this.listTop() - 2;
        int below = this.listBottom() - 2 - (top + widget.getHeight());
        if (above < 0) {
            this.setScrollAmount(this.scrollOffset() + above);
        } else if (below < 0) {
            this.setScrollAmount(this.scrollOffset() - below);
        }
    }

    private boolean tallerThanList(KonfigListRow<E> row) {
        return row.slotHeight() > this.listBottom() - this.listTop() - 4;
    }

    private void alignTop(E row) {
        this.setScrollAmount(this.scrollOffset() + this.getRowTop(this.children().indexOf(row)) - 2 - this.listTop() - 2);
    }

    // Hit test: getEntryAtPosition is final and assumes itemHeight, so every caller that affects behaviour goes through rowAt.
    final E rowAt(double mouseX, double mouseY) {
        if (!this.isMouseOver(mouseX, mouseY)) {
            return null;
        }
        int x = (int) mouseX;
        int y = (int) mouseY;
        int left = this.getRowLeft() - 2;
        if (x < left || x >= left + this.getRowWidth()) {
            return null;
        }
        int top = this.listTop() + 2 - (int) this.scrollOffset();
        for (E row : this.children()) {
            int height = row.slotHeight();
            if (y >= top && y < top + height) {
                return row;
            }
            top += height;
        }
        return null;
    }

//? if >=1.21.4 {
    @Override
    public Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
        return Optional.ofNullable(this.rowAt(mouseX, mouseY));
    }
//?} else {
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
//? if >=1.20.2
        if (!this.isValidMouseClick(button)) { return false; }
        this.updateScrollingState(mouseX, mouseY, button);
        if (!this.isMouseOver(mouseX, mouseY)) {
            return false;
        }
        E row = this.rowAt(mouseX, mouseY);
        if (row != null && row.mouseClicked(mouseX, mouseY, button)) {
            E previous = this.getFocused();
            if (previous != null && previous != row) {
                previous.setFocused(null);
            }
            this.setFocused(row);
            this.setDragging(true);
            return true;
        }
        int scrollbarX = this.getScrollbarPosition();
        return button == InputConstants.MOUSE_BUTTON_LEFT && mouseX >= scrollbarX && mouseX < scrollbarX + 6;
    }
//?}

    // Rendering: vanilla's loop passes itemHeight - 4 as every row's height.
//? if >=1.20.5 {
    @Override
    protected void renderListItems(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderRows(KonfigRenderContext.of(graphics), mouseX, mouseY, partialTick);
    }
//?} elif >=1.20 {
    @Override
    protected void renderList(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderRows(KonfigRenderContext.of(graphics), mouseX, mouseY, partialTick);
    }
//?} elif >=1.19.1 {
    @Override
    protected void renderList(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
        this.renderRows(KonfigRenderContext.of(graphics), mouseX, mouseY, partialTick);
    }
//?} else {
    @Override
    protected void renderList(PoseStack graphics, int rowLeft, int listTop, int mouseX, int mouseY, float partialTick) {
        this.renderRows(KonfigRenderContext.of(graphics), mouseX, mouseY, partialTick);
    }
//?}

    private void renderRows(KonfigRenderContext context, int mouseX, int mouseY, float partialTick) {
//? if <=1.19.3 {
        // Lists do not scissor their rows before 1.19.4.
        context.renderScissored(this.listLeft(), this.listTop(), this.listRight(), this.listBottom(), layer -> this.drawRows(layer, mouseX, mouseY, partialTick));
//?} else {
        this.drawRows(context, mouseX, mouseY, partialTick);
//?}
    }

    private void drawRows(KonfigRenderContext context, int mouseX, int mouseY, float partialTick) {
        E hovered = this.rowAt(mouseX, mouseY);
        int x = this.getRowLeft();
        int width = this.getRowWidth() - 4;
        int top = this.listTop() + 2 - (int) this.scrollOffset();
        for (E row : this.children()) {
            int height = row.slotHeight();
            if (top + height >= this.listTop() && top <= this.listBottom()) {
                row.rendered(top + 2);
                row.renderRow(context, x, top + 2, width, height - 4, mouseX, mouseY, row == hovered, partialTick);
            }
            top += height;
        }
    }

    private int rowsHeight() {
        int total = 0;
        for (E row : this.children()) {
            total += row.slotHeight();
        }
        return total;
    }

    private int listLeft() {
//? if >=1.20.3 {
        return this.getX();
//?} else {
        return this.x0;
//?}
    }

    private int listRight() {
//? if >=1.20.3 {
        return this.getRight();
//?} else {
        return this.x1;
//?}
    }
//?}
}
