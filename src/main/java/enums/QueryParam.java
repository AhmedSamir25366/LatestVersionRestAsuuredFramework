package enums;

public enum QueryParam {
    PAGE("page"),
    SIZE("size"),
    SORT("sort"),
    FILTER("filter");

    private final String value;

    QueryParam(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}