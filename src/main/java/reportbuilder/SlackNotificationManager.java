package reportbuilder;


import java.net.HttpURLConnection;
import java.net.URL;

public class SlackNotificationManager {

    private final String webhookURL = "https://hooks.slack.com/services/XXX/XXX/XXX"; // Your Slack Webhook URL

    public void sendTestNotification(String testName, String status) {
        try {
            URL url = new URL(webhookURL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);

            String message = "{ \"text\": \"Test " + testName + " finished with status: " + status + "\" }";
            connection.getOutputStream().write(message.getBytes());
            connection.getResponseCode();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
