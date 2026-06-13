import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MazeApiClient {

    private static final String CONFIG_URL = "https://backend-qcf9.onrender.com/fm1/get-render-config";
    private static final String MAZE_URL = "https://backend-qcf9.onrender.com/fm1/get-maze-image";

    public static RenderConfig fetchConfig() throws Exception {
        String json = sendGetRequest(CONFIG_URL);
        RenderConfig config = new RenderConfig();
        // שימוש בערכי ברירת מחדל למקרה שהפענוח ייכשל חלקית
        try { config.wallColor = Color.decode(extractJsonValue(json, "wallCellColor")); } catch(Exception e) {}
        try { config.pathColor = Color.decode(extractJsonValue(json, "pathColor")); } catch(Exception e) {}
        try { config.drawGrid = Boolean.parseBoolean(extractJsonValue(json, "drawGrid")); } catch(Exception e) {}
        try { config.gridColor = Color.decode(extractJsonValue(json, "gridColor")); } catch(Exception e) {}
        try { config.animationDelayMs = Integer.parseInt(extractJsonValue(json, "animationDelayMs")); } catch(Exception e) {}

        return config;
    }

    public static boolean[][] fetchMazeData(int width, int height) throws Exception {
        String urlString = MAZE_URL + "?width=" + width + "&height=" + height;
        System.out.println("-> Sending Request: " + urlString);

        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        // שרתים רבים חוסמים בקשות מ-Java אם לא מגדירים User-Agent
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");

        if (conn.getResponseCode() != 200) {
            throw new Exception("Server returned Error Code: " + conn.getResponseCode());
        }

        BufferedImage img = ImageIO.read(conn.getInputStream());
        if (img == null) throw new Exception("Failed to read image from server.");

        // קריאת הגודל האמיתי שהשרת החזיר
        int actualWidth = img.getWidth();
        int actualHeight = img.getHeight();
        System.out.println("-> Server returned image size: " + actualWidth + "x" + actualHeight);

        boolean[][] mazeData = new boolean[actualWidth][actualHeight];
        for (int x = 0; x < actualWidth; x++) {
            for (int y = 0; y < actualHeight; y++) {
                int rgb = img.getRGB(x, y);
                // חילוץ מדויק של צבעים כדי למנוע בעיות של שקיפות
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                // בדיקה אם הפיקסל לבן לחלוטין
                boolean isWhite = (r == 255 && g == 255 && b == 255);
                mazeData[x][y] = isWhite;
            }
        }

        System.out.println("-> Cell (0,0) is Path? " + mazeData[0][0]);
        return mazeData;
    }

    private static String sendGetRequest(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) response.append(line);
        in.close();
        return response.toString();
    }

    private static String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int keyIdx = json.indexOf(searchKey);
        if (keyIdx == -1) return "";
        int colonIdx = json.indexOf(":", keyIdx);
        int endIdx = json.indexOf(",", colonIdx);
        if (endIdx == -1) endIdx = json.indexOf("}", colonIdx);

        String val = json.substring(colonIdx + 1, endIdx).trim();
        if (val.startsWith("\"") && val.endsWith("\"")) val = val.substring(1, val.length() - 1);
        return val.trim();
    }
}