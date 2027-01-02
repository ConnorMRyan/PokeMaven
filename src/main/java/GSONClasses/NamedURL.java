package GSONClasses;

public class NamedURL {
    String name;
    String url;

    public NamedURL() {
    }

    public NamedURL(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
