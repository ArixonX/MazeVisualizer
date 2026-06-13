import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MazePanel extends JPanel {
    private int cellSize = 20;

    private RenderConfig config;
    private boolean[][] mazeData;
    private int mazeWidth;
    private int mazeHeight;
    private List<Point> solutionPath;
    private int animationIndex = -1;

    public void updateMaze(boolean[][] mazeData, int width, int height, RenderConfig config) {
        this.mazeData = mazeData;
        this.mazeWidth = width;
        this.mazeHeight = height;
        this.config = config;
        this.solutionPath = null;
        this.animationIndex = -1;

        int maxPanelSize = 600;
        this.cellSize = Math.min(25, Math.min(maxPanelSize / width, maxPanelSize / height));
        if (this.cellSize < 2) this.cellSize = 2;

        setPreferredSize(new Dimension(width * this.cellSize, height * this.cellSize));
        revalidate();
        repaint();
    }

    public void updateAnimation(List<Point> solutionPath, int index) {
        this.solutionPath = solutionPath;
        this.animationIndex = index;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (mazeData == null || config == null) return;

        // 1. ציור המבוך
        for (int x = 0; x < mazeWidth; x++) {
            for (int y = 0; y < mazeHeight; y++) {
                g.setColor(mazeData[x][y] ? Color.WHITE : config.wallColor);
                g.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);

                if (config.drawGrid) {
                    g.setColor(config.gridColor);
                    g.drawRect(x * cellSize, y * cellSize, cellSize, cellSize);
                }
            }
        }

        // 2. ציור הפתרון
        if (solutionPath != null && animationIndex >= 0) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(config.pathColor);

            float thickness = Math.max(2.0f, cellSize / 3.0f);
            g2d.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            for (int i = 0; i < animationIndex && i < solutionPath.size(); i++) {
                Point p = solutionPath.get(i);

                int cx = p.x * cellSize + (cellSize / 2);
                int cy = p.y * cellSize + (cellSize / 2);

                int radius = (int) thickness;
                g2d.fillOval(cx - radius / 2, cy - radius / 2, radius, radius);

                if (i > 0) {
                    Point prev = solutionPath.get(i - 1);
                    int px = prev.x * cellSize + (cellSize / 2);
                    int py = prev.y * cellSize + (cellSize / 2);
                    g2d.drawLine(px, py, cx, cy);
                }
            }
        }
    }
}