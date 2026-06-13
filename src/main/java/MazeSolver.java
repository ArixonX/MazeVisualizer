import java.awt.Point;
import java.util.*;

public class MazeSolver {

    public static List<Point> solve(boolean[][] mazeData, int width, int height) {
        // אם ההתחלה או הסוף הם קיר, אין פתרון
        if (mazeData == null || !mazeData[0][0] || !mazeData[width - 1][height - 1]) return null;

        Queue<Point> queue = new LinkedList<>();
        boolean[][] visited = new boolean[width][height];
        Point[][] parent = new Point[width][height];

        Point start = new Point(0, 0);
        Point end = new Point(width - 1, height - 1);

        queue.add(start);
        visited[0][0] = true;

        int[] dx = {0, 0, 1, -1};
        int[] dy = {1, -1, 0, 0};
        boolean found = false;

        while (!queue.isEmpty()) {
            Point current = queue.poll();
            if (current.equals(end)) {
                found = true;
                break;
            }

            for (int i = 0; i < 4; i++) {
                int nx = current.x + dx[i];
                int ny = current.y + dy[i];

                // בדיקת גבולות המבוך, האם ביקרנו, והאם זו משבצת מעבר
                if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                    if (!visited[nx][ny] && mazeData[nx][ny]) {
                        visited[nx][ny] = true;
                        parent[nx][ny] = current;
                        queue.add(new Point(nx, ny));
                    }
                }
            }
        }

        if (!found) return null;

        List<Point> path = new ArrayList<>();
        Point curr = end;
        while (curr != null) {
            path.add(curr);
            curr = parent[curr.x][curr.y];
        }
        Collections.reverse(path);
        return path;
    }
}