import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainWindow extends JFrame {

    private RenderConfig currentConfig;
    private boolean[][] mazeData;
    private int currentWidth = 30;
    private int currentHeight = 30;

    private Timer animationTimer;
    private List<Point> currentSolution;

    private JLabel configLabel;
    private JTextField widthField;
    private JTextField heightField;
    private JButton getMazeBtn;
    private JButton checkSolutionBtn;
    private MazePanel mazePanel;

    public MainWindow() {
        setTitle("Visual Maze Solver");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initUI();
        pack();
        setLocationRelativeTo(null);

        loadConfig();
    }

    private void initUI() {
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        JPanel configPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        configLabel = new JLabel("Fetching configuration...");
        JButton refreshConfigBtn = new JButton("Refresh Config");
        refreshConfigBtn.addActionListener(e -> loadConfig());
        configPanel.add(configLabel);
        configPanel.add(refreshConfigBtn);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("Width:"));
        widthField = new JTextField("30", 4);
        inputPanel.add(widthField);

        inputPanel.add(new JLabel("Height:"));
        heightField = new JTextField("30", 4);
        inputPanel.add(heightField);

        getMazeBtn = new JButton("GET MAZE");
        getMazeBtn.addActionListener(e -> loadMaze());
        inputPanel.add(getMazeBtn);

        checkSolutionBtn = new JButton("Check Solution");
        checkSolutionBtn.setEnabled(false);
        checkSolutionBtn.addActionListener(e -> runSolution());
        inputPanel.add(checkSolutionBtn);

        topPanel.add(configPanel);
        topPanel.add(inputPanel);
        add(topPanel, BorderLayout.NORTH);

        mazePanel = new MazePanel();
        mazePanel.setPreferredSize(new Dimension(600, 600));
        add(new JScrollPane(mazePanel), BorderLayout.CENTER);
    }

    private void loadConfig() {
        new Thread(() -> {
            try {
                currentConfig = MazeApiClient.fetchConfig();
                SwingUtilities.invokeLater(() -> {
                    configLabel.setText(String.format("<html><b>Config Loaded!</b> Grid: %b | Delay: %dms</html>", currentConfig.drawGrid, currentConfig.animationDelayMs));
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> configLabel.setText("Failed to load config."));
                ex.printStackTrace();
            }
        }).start();
    }

    private void loadMaze() {
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }

        try {
            currentWidth = Integer.parseInt(widthField.getText().trim());
            currentHeight = Integer.parseInt(heightField.getText().trim());
            if (currentWidth < 5 || currentWidth > 100 || currentHeight < 5 || currentHeight > 100) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            currentWidth = 30; currentHeight = 30;
            widthField.setText("30"); heightField.setText("30");
        }

        new Thread(() -> {
            try {
                mazeData = MazeApiClient.fetchMazeData(currentWidth, currentHeight);
                currentWidth = mazeData.length;
                currentHeight = mazeData[0].length;

                SwingUtilities.invokeLater(() -> {
                    mazePanel.updateMaze(mazeData, currentWidth, currentHeight, currentConfig);
                    checkSolutionBtn.setEnabled(true);
                });
            } catch (Exception ex) {
                ex.printStackTrace();
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Failed to load maze: " + ex.getMessage()));
            }
        }).start();
    }

    private void runSolution() {
        if (mazeData == null || currentConfig == null || (animationTimer != null && animationTimer.isRunning())) return;

        // בדיקה מקדימה: האם ההתחלה או הסוף הם קיר?
        if (!mazeData[0][0]) {
            JOptionPane.showMessageDialog(this, "No solution found: Start cell (0,0) is a WALL!");
            return;
        }
        if (!mazeData[currentWidth - 1][currentHeight - 1]) {
            JOptionPane.showMessageDialog(this, "No solution found: End cell is a WALL!");
            return;
        }

        currentSolution = MazeSolver.solve(mazeData, currentWidth, currentHeight);

        if (currentSolution == null) {
            JOptionPane.showMessageDialog(this, "No solution found: Path is blocked.");
        } else {
            startAnimation();
        }
    }

    private void startAnimation() {
        checkSolutionBtn.setEnabled(false);
        int[] indexWrapper = {0};

        animationTimer = new Timer(currentConfig.animationDelayMs, e -> {
            indexWrapper[0]++;
            mazePanel.updateAnimation(currentSolution, indexWrapper[0]);


            if (indexWrapper[0] >= currentSolution.size()) {
                animationTimer.stop();
                checkSolutionBtn.setEnabled(true);

                JOptionPane.showMessageDialog(this, "The maze is solved!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        animationTimer.start();
    }
}