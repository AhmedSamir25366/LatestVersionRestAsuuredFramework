package listeners;

import org.testng.ITestListener;
import org.testng.ITestResult;
import reportbuilder.SlackNotificationManager;

public class SlackNotificationListener implements ITestListener {

    private SlackNotificationManager slackNotificationManager;

    public SlackNotificationListener() {
        slackNotificationManager = new SlackNotificationManager();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        slackNotificationManager.sendTestNotification(result.getName(), "PASS");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        slackNotificationManager.sendTestNotification(result.getName(), "FAIL");
    }


}
