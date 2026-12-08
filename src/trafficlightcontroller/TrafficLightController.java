
package trafficlightcontroller;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class TrafficLightController extends JFrame {

    private enum LightPhase {
        RED("Red", 10),
        YELLOW("Yellow", 3),
        GREEN("Green", 7);

        private final String label;
        private final int durationSeconds;

        LightPhase(String label, int durationSeconds) {
            this.label = label;
            this.durationSeconds = durationSeconds;
        }

        public String getLabel() {
            return label;
        }

        public int getDurationSeconds() {
            return durationSeconds;
        }
    }

    private static class TrafficLightPanel extends JPanel {
        private LightPhase activePhase = LightPhase.RED;
        private int elapsedSeconds = 1;

        public TrafficLightPanel() {
            setPreferredSize(new Dimension(240, 395));
            setBackground(Color.WHITE);
        }

        public void updateState(LightPhase phase, int elapsedSeconds) {
            this.activePhase = phase;
            this.elapsedSeconds = elapsedSeconds;
            repaint();
        }

        public LightPhase getActivePhase() {
            return activePhase;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int housingWidth = 100;
            int housingHeight = 260;
            int housingX = (getWidth() - housingWidth) / 2;
            int housingY = 25;

            g2d.setColor(new Color(40, 40, 40));
            g2d.fillRoundRect(housingX, housingY, housingWidth, housingHeight, 25, 25);

            g2d.setColor(Color.BLACK);
            g2d.drawRoundRect(housingX, housingY, housingWidth, housingHeight, 25, 25);

            int diameter = 64;
            int circleX = housingX + (housingWidth - diameter) / 2;
            int gap = 16;
            int startY = housingY + 20;

            int redY = startY;
            int yellowY = startY + diameter + gap;
            int greenY = startY + 2 * (diameter + gap);

            Color redColor = (activePhase == LightPhase.RED)
                    ? new Color(235, 35, 35)
                    : new Color(90, 20, 20);

            Color yellowColor = (activePhase == LightPhase.YELLOW)
                    ? new Color(250, 204, 21)
                    : new Color(95, 80, 15);

            Color greenColor = (activePhase == LightPhase.GREEN)
                    ? new Color(34, 197, 94)
                    : new Color(20, 80, 40);

            g2d.setColor(redColor);
            g2d.fillOval(circleX, redY, diameter, diameter);

            g2d.setColor(yellowColor);
            g2d.fillOval(circleX, yellowY, diameter, diameter);

            g2d.setColor(greenColor);
            g2d.fillOval(circleX, greenY, diameter, diameter);

            String statusText = activePhase.getLabel() + " " + elapsedSeconds;
            g2d.setFont(new Font("SansSerif", Font.BOLD, 20));
            g2d.setColor(Color.DARK_GRAY);

            FontMetrics fm = g2d.getFontMetrics();
            int textX = (getWidth() - fm.stringWidth(statusText)) / 2;
            int textY = housingY + housingHeight + 38;
            g2d.drawString(statusText, textX, textY);
        }
    }

    private final TrafficLightPanel signalPanel;
    private final Timer timer;
    private int secondsInPhase = 0;

    public TrafficLightController() {
        setTitle("Traffic Light Controller");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        signalPanel = new TrafficLightPanel();
        add(signalPanel, BorderLayout.CENTER);

        JButton restartButton = new JButton("Restart");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(restartButton);
        add(buttonPanel, BorderLayout.SOUTH);

        timer = new Timer(1000, e -> advanceCycle());

        restartButton.addActionListener(e -> restartCycle());

        pack();
        setLocationRelativeTo(null);

        startFreshRedCycle();
        timer.start();
    }

    private void advanceCycle() {
        LightPhase current = signalPanel.getActivePhase();

        if (secondsInPhase < current.getDurationSeconds()) {
            secondsInPhase++;
            signalPanel.updateState(current, secondsInPhase);
        } else {
            LightPhase next = getNextPhase(current);
            secondsInPhase = 1;
            signalPanel.updateState(next, secondsInPhase);
        }
    }

    private LightPhase getNextPhase(LightPhase current) {
        switch (current) {
            case RED:
                return LightPhase.YELLOW;
            case YELLOW:
                return LightPhase.GREEN;
            case GREEN:
            default:
                return LightPhase.RED;
        }
    }

    private void startFreshRedCycle() {
        secondsInPhase = 1;
        signalPanel.updateState(LightPhase.RED, secondsInPhase);
    }

    private void restartCycle() {
        startFreshRedCycle();
        timer.restart();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TrafficLightController controller = new TrafficLightController();
            controller.setVisible(true);
        });
    }
}
