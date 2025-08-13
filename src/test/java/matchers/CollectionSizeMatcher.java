package matchers;


import io.restassured.response.Response;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;

import java.util.List;

public class CollectionSizeMatcher extends TypeSafeMatcher<Response> {

    private final int expectedSize;

    public CollectionSizeMatcher(int expectedSize) {
        this.expectedSize = expectedSize;
    }

    @Override
    protected boolean matchesSafely(Response response) {
        List<Object> collection = response.jsonPath().getList("data");
        return collection.size() == expectedSize;
    }

    @Override
    public void describeTo(Description description) {
        description.appendText("Collection size should be ").appendValue(expectedSize);
    }

    @Override
    protected void describeMismatchSafely(Response response, Description description) {
        List<Object> collection = response.jsonPath().getList("data");
        description.appendText("But was ").appendValue(collection.size());
    }

    // Factory method to create the matcher
    public static CollectionSizeMatcher hasCollectionSize(int expectedSize) {
        return new CollectionSizeMatcher(expectedSize);
    }
}
