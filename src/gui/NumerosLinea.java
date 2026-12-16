package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Rectangle;
import javax.swing.JComponent;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;

/**
 * Columna con los números de línea del editor. Resalta la línea actual.
 */
public class NumerosLinea extends JComponent {

    private final JTextArea area;

    public NumerosLinea(JTextArea area) {
        this.area = area;
        setFont(area.getFont());
        area.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizar();
            }
        });
        area.addCaretListener(e -> repaint());
    }

    private void actualizar() {
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        int digitos = Math.max(3, String.valueOf(area.getLineCount()).length());
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(digitos * fm.charWidth('0') + 16, area.getPreferredSize().height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Rectangle clip = g.getClipBounds();
        g.setColor(new Color(238, 238, 238));
        g.fillRect(clip.x, clip.y, clip.width, clip.height);
        FontMetrics fm = g.getFontMetrics(getFont());
        int alto = fm.getHeight();
        Insets in = area.getInsets();
        int actual = 0;
        try {
            actual = area.getLineOfOffset(area.getCaretPosition());
        } catch (BadLocationException e) {
            // Se deja la primera línea.
        }
        int primera = Math.max(0, (clip.y - in.top) / alto);
        int ultima = Math.min(area.getLineCount() - 1, (clip.y + clip.height - in.top) / alto + 1);
        for (int i = primera; i <= ultima; i++) {
            String n = String.valueOf(i + 1);
            int y = in.top + i * alto + fm.getAscent();
            int x = getWidth() - fm.stringWidth(n) - 8;
            if (i == actual) {
                g.setFont(getFont().deriveFont(Font.BOLD));
                g.setColor(new Color(30, 60, 120));
            } else {
                g.setFont(getFont());
                g.setColor(Color.GRAY);
            }
            g.drawString(n, x, y);
        }
    }
}
