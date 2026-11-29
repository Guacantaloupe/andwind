package android.net;

public abstract class Uri implements java.io.Serializable {
    public Uri() {}

    public static Uri parse(String uriString) {
        return new StringUri(uriString);
    }

    public static Uri fromParts(String scheme, String ssp, String fragment) {
        return new StringUri(scheme + ":" + ssp);
    }

    public abstract String getScheme();
    public abstract String getHost();
    public abstract String getPath();
    public abstract String getQuery();
    public abstract String getAuthority();

    public String getLastPathSegment() {
        return null;
    }

    public String toString() {
        return "";
    }

    private static final class StringUri extends Uri {
        private final String uri;

        StringUri(String uri) {
            this.uri = uri == null ? "" : uri;
        }

        @Override
        public String getScheme() {
            int i = uri.indexOf(':');
            return i < 0 ? null : uri.substring(0, i);
        }

        @Override
        public String getHost() {
            return null;
        }

        @Override
        public String getPath() {
            return uri;
        }

        @Override
        public String getQuery() {
            return null;
        }

        @Override
        public String getAuthority() {
            return null;
        }

        @Override
        public String toString() {
            return uri;
        }
    }
}
