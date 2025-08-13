package matchers;

import io.restassured.response.Response;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

public class ResponseTimeMatcher extends TypeSafeMatcher<Response> {

    private final long maxMillis;

    public ResponseTimeMatcher(long maxMillis) {
        this.maxMillis = maxMillis;
    }

    @Override
    protected boolean matchesSafely(Response response) {
        return response.time() <= maxMillis;
    }

    @Override
    public void describeTo(Description description) {
        description.appendText("Response time should be less than ").appendValue(maxMillis).appendText("ms");
    }

    public static ResponseTimeMatcher hasResponseTimeLessThan(long maxMillis) {
        return new ResponseTimeMatcher(maxMillis);
    }
}
