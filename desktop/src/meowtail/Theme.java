package meowtail;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.*;
import javax.swing.plaf.basic.*;
import javax.swing.plaf.metal.*;
import java.awt.*;

public class Theme {
    static final Color green = Art.color("#24342a");
    static final Color panel = Art.color("#2c4032");
    static final Color field = Art.color("#1c2c23");
    static final Color hover = Art.color("#40543a");
    static final Color gold = Art.color("#e5d3a7");
    static final Color cream = Art.color("#eee8d4");
    static final Color edge = Art.color("#65775d");
    static final Color muted = Art.color("#a3b39a");

    static void apply() {
        try {
            MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme() {
                protected ColorUIResource getPrimary1() { return color(edge); }
                protected ColorUIResource getPrimary2() { return color(hover); }
                protected ColorUIResource getPrimary3() { return color(gold); }
                protected ColorUIResource getSecondary1() { return color(edge); }
                protected ColorUIResource getSecondary2() { return color(hover); }
                protected ColorUIResource getSecondary3() { return color(panel); }
                public ColorUIResource getBlack() { return color(cream); }
                public ColorUIResource getWhite() { return color(field); }
                public ColorUIResource getControlTextColor() { return color(cream); }
                public ColorUIResource getSystemTextColor() { return color(cream); }
                public ColorUIResource getUserTextColor() { return color(cream); }
                public ColorUIResource getWindowBackground() { return color(green); }
                public ColorUIResource getTextHighlightColor() { return color(gold); }
                public ColorUIResource getHighlightedTextColor() { return color(field); }
            });
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException ex) {
            throw new IllegalStateException(ex);
        }
        for (String name : new String[]{"Panel", "Viewport", "ScrollPane", "OptionPane", "CheckBox", "Slider"}) {
            UIManager.put(name + ".background", color(green));
            UIManager.put(name + ".foreground", color(cream));
        }
        for (String name : new String[]{"TextField", "FormattedTextField", "TextArea", "ComboBox", "List", "Spinner"}) {
            UIManager.put(name + ".background", color(field));
            UIManager.put(name + ".foreground", color(cream));
            UIManager.put(name + ".selectionBackground", color(gold));
            UIManager.put(name + ".selectionForeground", color(field));
            UIManager.put(name + ".inactiveForeground", color(muted));
            UIManager.put(name + ".disabledForeground", color(muted));
            UIManager.put(name + ".disabledBackground", color(panel));
            UIManager.put(name + ".caretForeground", color(gold));
        }
        UIManager.put("Label.foreground", color(cream));
        UIManager.put("Label.disabledForeground", color(muted));
        UIManager.put("Button.background", color(panel));
        UIManager.put("Button.foreground", color(cream));
        UIManager.put("Button.disabledText", color(muted));
        UIManager.put("Button.select", color(hover));
        UIManager.put("Button.focus", color(gold));
        UIManager.put("Button.gradient", null);
        UIManager.put("CheckBox.gradient", null);
        UIManager.put("CheckBox.disabledText", color(muted));
        UIManager.put("CheckBox.focus", color(gold));
        UIManager.put("CheckBox.icon", new CheckIcon());
        UIManager.put("ComboBox.buttonBackground", color(panel));
        UIManager.put("ComboBox.border", border(0));
        UIManager.put("TextField.border", border(6));
        UIManager.put("FormattedTextField.border", border(5));
        UIManager.put("Spinner.border", border(0));
        UIManager.put("ScrollPane.border", border(0));
        UIManager.put("List.selectionBackground", color(gold));
        UIManager.put("List.selectionForeground", color(field));
        UIManager.put("ToolTip.background", color(panel));
        UIManager.put("ToolTip.foreground", color(cream));
        UIManager.put("ToolTip.border", border(4));
        UIManager.put("OptionPane.messageForeground", color(cream));
        UIManager.put("PopupMenu.border", border(0));
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBar.background", color(field));
        UIManager.put("ScrollBar.thumb", color(edge));
        UIManager.put("ScrollBar.track", color(field));
        UIManager.put("ComboBoxUI", ComboUI.class.getName());
        UIManager.put("ScrollBarUI", ScrollUI.class.getName());
        UIManager.put("SpinnerUI", SpinUI.class.getName());
        UIManager.put("SliderUI", SliderUI.class.getName());
    }

    static ColorUIResource color(Color c) {
        return new ColorUIResource(c);
    }

    static Border border(int padding) {
        return new BorderUIResource.CompoundBorderUIResource(new LineBorder(edge), new EmptyBorder(padding, padding, padding, padding));
    }

    static JButton arrow(int direction) {
        JButton b = new JButton(new ArrowIcon(direction));
        b.setBackground(panel);
        b.setBorder(new LineBorder(edge));
        b.setPreferredSize(new Dimension(23, 16));
        b.setMinimumSize(new Dimension(12, 12));
        b.setFocusable(false);
        b.setFocusPainted(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        return b;
    }

    static class ArrowIcon implements Icon {
        final int direction;
        ArrowIcon(int direction) { this.direction = direction; }
        public int getIconWidth() { return 10; }
        public int getIconHeight() { return 10; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D a = (Graphics2D) g.create();
            a.translate(x + 5, y + 5);
            a.rotate(direction == SwingConstants.NORTH ? Math.PI : direction == SwingConstants.WEST ? Math.PI / 2 : direction == SwingConstants.EAST ? -Math.PI / 2 : 0);
            a.setColor(c.isEnabled() ? gold : muted);
            a.fillPolygon(new int[]{-4, 4, 0}, new int[]{-2, -2, 3}, 3);
            a.dispose();
        }
    }

    static class CheckIcon implements Icon {
        public int getIconWidth() { return 16; }
        public int getIconHeight() { return 16; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            AbstractButton b = (AbstractButton)c;
            g.setColor(b.isSelected() ? gold : field);
            g.fillRect(x, y, 15, 15);
            g.setColor(edge);
            g.drawRect(x, y, 15, 15);
            if (b.isSelected()) {
                Graphics2D a = (Graphics2D)g.create();
                a.setColor(green);
                a.setStroke(new BasicStroke(2));
                a.drawLine(x+3, y+8, x+6, y+11);
                a.drawLine(x+6, y+11, x+12, y+4);
                a.dispose();
            }
        }
    }

    public static class ComboUI extends BasicComboBoxUI {
        public static ComponentUI createUI(JComponent c) { return new ComboUI(); }
        protected JButton createArrowButton() { return arrow(SwingConstants.SOUTH); }
        protected ListCellRenderer<Object> createRenderer() {
            return new BasicComboBoxRenderer() {
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                    super.getListCellRendererComponent(list, value, index, selected, focus);
                    setBorder(new EmptyBorder(6, 9, 6, 9));
                    setOpaque(true);
                    setBackground(selected && index >= 0 ? gold : field);
                    setForeground(!comboBox.isEnabled() ? muted : selected && index >= 0 ? green : cream);
                    return this;
                }
            };
        }
        protected void installDefaults() {
            super.installDefaults();
            comboBox.setBorder(border(0));
            comboBox.setOpaque(true);
        }
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean focus) {
            g.setColor(comboBox.isEnabled() ? field : panel);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    public static class ScrollUI extends BasicScrollBarUI {
        public static ComponentUI createUI(JComponent c) { return new ScrollUI(); }
        protected JButton createDecreaseButton(int orientation) { return scrollArrow(orientation); }
        protected JButton createIncreaseButton(int orientation) { return scrollArrow(orientation); }
        private JButton scrollArrow(int orientation) {
            JButton b = arrow(orientation);
            b.setPreferredSize(new Dimension(12, 12));
            return b;
        }
        protected Dimension getMinimumThumbSize() { return new Dimension(12, 24); }
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(field);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            g.setColor(isDragging || isThumbRollover() ? gold : edge);
            g.fillRoundRect(r.x+2, r.y+2, Math.max(1,r.width-4), Math.max(1,r.height-4), 5, 5);
        }
    }

    public static class SpinUI extends BasicSpinnerUI {
        public static ComponentUI createUI(JComponent c) { return new SpinUI(); }
        protected Component createNextButton() {
            JButton b = arrow(SwingConstants.NORTH);
            b.setName("Spinner.nextButton");
            installNextButtonListeners(b);
            return b;
        }
        protected Component createPreviousButton() {
            JButton b = arrow(SwingConstants.SOUTH);
            b.setName("Spinner.previousButton");
            installPreviousButtonListeners(b);
            return b;
        }
    }

    public static class SliderUI extends BasicSliderUI {
        public SliderUI(JSlider s) { super(s); }
        public static ComponentUI createUI(JComponent c) { return new SliderUI((JSlider)c); }
        public void paintTrack(Graphics g) {
            g.setColor(field);
            int y = trackRect.y + trackRect.height/2 - 3;
            g.fillRoundRect(trackRect.x, y, trackRect.width, 6, 6, 6);
            g.setColor(edge);
            g.fillRoundRect(trackRect.x, y, Math.max(0, thumbRect.x + thumbRect.width/2 - trackRect.x), 6, 6, 6);
        }
        public void paintThumb(Graphics g) {
            g.setColor(slider.isEnabled() ? gold : muted);
            g.fillRoundRect(thumbRect.x+2, thumbRect.y+2, thumbRect.width-4, thumbRect.height-4, 5, 5);
        }
        public void paintFocus(Graphics g) {
            g.setColor(edge);
            g.drawRect(focusRect.x, focusRect.y, focusRect.width-1, focusRect.height-1);
        }
    }
}
