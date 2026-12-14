package org.telegram.messenger;

import android.net.Uri;
import android.text.TextUtils;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// LoogriGram: reads the place out of a link a maps app shares (the user,
// 2026-12-13: a maps app without a pick mode returns a place through Share).
// Everything is decoded here, from the link itself: a link that only its
// provider's server can resolve - Google's maps.app.goo.gl and goo.gl/maps,
// Apple's maps.apple/p - gives no place and stays a link, because resolving it
// would mean asking that server.
//
// Read: geo: URIs; OpenStreetMap (a marker, the map's centre, osm.org/go short
// links); Organic Maps and CoMaps (omaps.app, ge0, om://); OsmAnd; Magic
// Earth; HERE WeGo; Apple Maps; and Google Maps' long links.
public final class LoogriGramMapLinks {

    public static final class Place {
        public final double lat;
        public final double lon;
        public final String name;

        private Place(double lat, double lon, String name) {
            this.lat = lat;
            this.lon = lon;
            this.name = TextUtils.isEmpty(name) ? null : name;
        }
    }

    private static final Pattern URL = Pattern.compile("(?i)\\b(?:https?://|geo:|ge0://|om://|magicearth://|here-location://)\\S+");
    private static final Pattern PAIR = Pattern.compile("^\\s*(-?\\d{1,3}(?:\\.\\d+)?)\\s*,\\s*(-?\\d{1,3}(?:\\.\\d+)?)");
    private static final Pattern GOOGLE_PLACE = Pattern.compile("!3d(-?\\d+(?:\\.\\d+)?)!4d(-?\\d+(?:\\.\\d+)?)");
    private static final Pattern GOOGLE_AT = Pattern.compile("/@(-?\\d+(?:\\.\\d+)?),(-?\\d+(?:\\.\\d+)?)");
    private static final String GE0_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
    private static final String OSM_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_~";

    private LoogriGramMapLinks() {
    }

    // The first map link in a shared text that names a place, or null.
    public static Place find(CharSequence text) {
        if (TextUtils.isEmpty(text)) {
            return null;
        }
        final Matcher matcher = URL.matcher(text);
        while (matcher.find()) {
            final Place place = parse(trimTrailing(matcher.group()));
            if (place != null) {
                return place;
            }
        }
        return null;
    }

    public static Place parse(String link) {
        if (TextUtils.isEmpty(link)) {
            return null;
        }
        try {
            final String lower = link.toLowerCase(Locale.US);
            if (lower.startsWith("geo:")) {
                return geo(link);
            }
            if (lower.startsWith("ge0://") || lower.startsWith("om://")) {
                return organic(link);
            }
            if (lower.startsWith("magicearth://")) {
                final Uri uri = Uri.parse(link);
                return pair(uri.getQueryParameter("lat"), uri.getQueryParameter("lon"), uri.getQueryParameter("name"));
            }
            if (lower.startsWith("here-location://")) {
                return pairWithName(link.substring("here-location://".length()));
            }
            final Uri uri = Uri.parse(link);
            final String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.US);
            if (host.equals("openstreetmap.org") || host.endsWith(".openstreetmap.org") || host.equals("osm.org")) {
                return openStreetMap(uri);
            }
            if (host.equals("omaps.app") || host.equals("ge0.me") || host.equals("comaps.at") || host.equals("comaps.app")) {
                return organic(link);
            }
            if (host.equals("osmand.net") || host.endsWith(".osmand.net")) {
                return osmAnd(uri);
            }
            if (host.equals("magicearth.com") || host.endsWith(".magicearth.com")) {
                return pair(uri.getQueryParameter("lat"), uri.getQueryParameter("lon"), uri.getQueryParameter("name"));
            }
            if (host.equals("here.com") || host.endsWith(".here.com")) {
                return here(uri);
            }
            if (host.equals("maps.apple.com")) {
                return apple(uri);
            }
            if (isGoogleMaps(host, uri.getPath())) {
                return google(link, uri);
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
        return null;
    }

    // geo:lat,lon[;u=..][?q=lat,lon(name)] - q, when it holds coordinates, is
    // the pin, and geo:0,0?q=<address> names no point we could place.
    private static Place geo(String link) {
        String rest = link.substring(4);
        String query = null;
        final int q = rest.indexOf('?');
        if (q >= 0) {
            query = rest.substring(q + 1);
            rest = rest.substring(0, q);
        }
        if (query != null) {
            for (String part : query.split("&")) {
                if (part.startsWith("q=")) {
                    final Place pin = pairWithName(Uri.decode(part.substring(2).replace('+', ' ')));
                    if (pin != null) {
                        return pin;
                    }
                }
            }
        }
        final Place point = pairWithName(rest);
        if (point != null && (point.lat != 0 || point.lon != 0)) {
            return point;
        }
        return null;
    }

    private static Place openStreetMap(Uri uri) {
        final Place marker = pair(uri.getQueryParameter("mlat"), uri.getQueryParameter("mlon"), null);
        if (marker != null) {
            return marker;
        }
        final String path = uri.getPath();
        if (path != null && path.startsWith("/go/")) {
            return osmShortLink(path.substring(4));
        }
        final String query = uri.getQueryParameter("query");
        if (query != null) {
            final Place searched = pairWithName(query);
            if (searched != null) {
                return searched;
            }
        }
        return mapFragment(uri.getFragment());
    }

    // #map=zoom/lat/lon
    private static Place mapFragment(String fragment) {
        if (fragment == null) {
            return null;
        }
        for (String part : fragment.split("&")) {
            if (part.startsWith("map=")) {
                final String[] values = part.substring(4).split("/");
                if (values.length >= 3) {
                    return pair(values[1], values[2], null);
                }
            }
        }
        return null;
    }

    // OpenStreetMap's short links: x and y interleaved three bits a character,
    // each '-' after them a zoom step (wiki.openstreetmap.org/wiki/Shortlink).
    private static Place osmShortLink(String code) {
        long x = 0;
        long y = 0;
        int z = 0;
        boolean any = false;
        for (int i = 0; i < code.length(); i++) {
            final char c = code.charAt(i) == '@' ? '~' : code.charAt(i);
            if (c == '?' || c == '#' || c == '/') {
                break;
            }
            int t = OSM_ALPHABET.indexOf(c);
            if (t < 0) {
                continue;
            }
            any = true;
            for (int j = 0; j < 3; j++) {
                x <<= 1;
                if ((t & 32) != 0) {
                    x |= 1;
                }
                t <<= 1;
                y <<= 1;
                if ((t & 32) != 0) {
                    y |= 1;
                }
                t <<= 1;
            }
            z += 3;
        }
        if (!any || z > 32) {
            return null;
        }
        x <<= (32 - z);
        y <<= (32 - z);
        final double lon = x * 360.0 / 4294967296.0 - 180.0;
        final double lat = y * 180.0 / 4294967296.0 - 90.0;
        return valid(lat, lon, null);
    }

    // Organic Maps and CoMaps: om://map?ll=lat,lon&n=name, a plain
    // <lat>,<lon>/<name> path, or the ge0 code - a zoom character, then nine
    // characters of latitude and longitude interleaved three bits at a time
    // (organicmaps libs/ge0/parser.cpp), then /<name> with '_' for spaces.
    private static Place organic(String link) {
        final Uri uri = Uri.parse(link);
        final String ll = uri.getQueryParameter("ll");
        if (ll != null) {
            final Place place = pairWithName(ll);
            if (place != null) {
                return new Place(place.lat, place.lon, uri.getQueryParameter("n"));
            }
        }
        String rest;
        final int scheme = link.indexOf("://");
        rest = scheme >= 0 ? link.substring(scheme + 3) : link;
        if (!link.toLowerCase(Locale.US).startsWith("ge0://") && !link.toLowerCase(Locale.US).startsWith("om://")) {
            final int slash = rest.indexOf('/');
            rest = slash >= 0 ? rest.substring(slash + 1) : "";
        }
        final int end = indexOfAny(rest, '?', '#');
        if (end >= 0) {
            rest = rest.substring(0, end);
        }
        final Place clear = clearCoordinates(rest);
        if (clear != null) {
            return clear;
        }
        if (rest.length() < 10) {
            return null;
        }
        final String latLon = rest.substring(1, 10);
        int latInt = 0;
        int lonInt = 0;
        int shift = 30 - 3;
        for (int i = 0; i < latLon.length(); i++, shift -= 3) {
            final int a = GE0_ALPHABET.indexOf(latLon.charAt(i));
            if (a < 0) {
                return null;
            }
            final int lat1 = ((a >> 5) & 1) << 2 | ((a >> 3) & 1) << 1 | ((a >> 1) & 1);
            final int lon1 = ((a >> 4) & 1) << 2 | ((a >> 2) & 1) << 1 | (a & 1);
            latInt |= lat1 << shift;
            lonInt |= lon1 << shift;
        }
        final int middleOfSquare = 1 << (3 * (10 - latLon.length()) - 1);
        latInt += middleOfSquare;
        lonInt += middleOfSquare;
        final int max = (1 << 30) - 1;
        final double lat = (double) latInt / max * 180 - 90;
        final double lon = (double) lonInt / (max + 1.0) * 360.0 - 180;
        String name = null;
        if (rest.length() > 11 && rest.charAt(10) == '/') {
            name = ge0Name(rest.substring(11));
        }
        return valid(lat, lon, name);
    }

    private static Place clearCoordinates(String path) {
        final int comma = path.indexOf(',');
        if (comma < 0 || path.indexOf('.') < 0) {
            return null;
        }
        final int slash = path.indexOf('/', comma);
        final String coordinates = slash >= 0 ? path.substring(0, slash) : path;
        final Place place = pairWithName(coordinates);
        if (place == null) {
            return null;
        }
        return new Place(place.lat, place.lon, slash >= 0 ? ge0Name(path.substring(slash + 1)) : null);
    }

    private static String ge0Name(String encoded) {
        final String decoded = Uri.decode(encoded);
        final StringBuilder name = new StringBuilder(decoded.length());
        for (int i = 0; i < decoded.length(); i++) {
            final char c = decoded.charAt(i);
            name.append(c == '_' ? ' ' : c == ' ' ? '_' : c);
        }
        return name.toString().trim();
    }

    // osmand.net/go?lat=..&lon=..&name=.. or osmand.net/map?pin=lat,lon#z/lat/lon
    private static Place osmAnd(Uri uri) {
        final Place go = pair(uri.getQueryParameter("lat"), uri.getQueryParameter("lon"), uri.getQueryParameter("name"));
        if (go != null) {
            return go;
        }
        final String pin = uri.getQueryParameter("pin");
        if (pin != null) {
            final Place place = pairWithName(pin);
            if (place != null) {
                return place;
            }
        }
        final String fragment = uri.getFragment();
        if (fragment != null) {
            final String[] values = fragment.split("/");
            if (values.length >= 3) {
                return pair(values[1], values[2], null);
            }
        }
        return null;
    }

    // share.here.com/l/lat,lon,name or wego.here.com/?map=lat,lon,zoom
    private static Place here(Uri uri) {
        final String path = uri.getPath();
        if (path != null && path.startsWith("/l/")) {
            final String[] values = Uri.decode(path.substring(3)).split(",", 3);
            if (values.length >= 2) {
                return pair(values[0], values[1], values.length > 2 ? values[2].replace('+', ' ') : null);
            }
        }
        final String map = uri.getQueryParameter("map");
        if (map != null) {
            final String[] values = map.split(",");
            if (values.length >= 2) {
                return pair(values[0], values[1], null);
            }
        }
        return null;
    }

    // maps.apple.com/?ll=lat,lon&q=name; the newer /place?coordinate=lat,lon&name=..
    private static Place apple(Uri uri) {
        for (String key : new String[] { "ll", "coordinate", "sll", "center" }) {
            final String value = uri.getQueryParameter(key);
            if (value != null) {
                final Place place = pairWithName(value);
                if (place != null) {
                    String name = uri.getQueryParameter("name");
                    if (name == null && ("ll".equals(key) || "coordinate".equals(key))) {
                        name = uri.getQueryParameter("q");
                    }
                    return new Place(place.lat, place.lon, name);
                }
            }
        }
        return null;
    }

    private static boolean isGoogleMaps(String host, String path) {
        if (host.startsWith("maps.google.")) {
            return true;
        }
        final boolean google = host.startsWith("google.") || host.startsWith("www.google.");
        return google && path != null && path.startsWith("/maps");
    }

    // Google's long links: !3d<lat>!4d<lon> is the place itself, /@lat,lon the
    // map's centre, and q=, query=, ll=, center= or destination= a point.
    private static Place google(String link, Uri uri) {
        String name = null;
        final String path = uri.getPath();
        if (path != null && path.startsWith("/maps/place/")) {
            final String segment = path.substring("/maps/place/".length());
            final int slash = segment.indexOf('/');
            final String raw = slash >= 0 ? segment.substring(0, slash) : segment;
            if (!raw.startsWith("@") && !PAIR.matcher(raw).find()) {
                name = Uri.decode(raw.replace('+', ' '));
            }
        }
        Matcher matcher = GOOGLE_PLACE.matcher(link);
        if (matcher.find()) {
            return pair(matcher.group(1), matcher.group(2), name);
        }
        for (String key : new String[] { "q", "query", "ll", "center", "destination" }) {
            final String value = uri.getQueryParameter(key);
            if (value != null) {
                final Place place = pairWithName(value);
                if (place != null) {
                    return new Place(place.lat, place.lon, name);
                }
            }
        }
        matcher = GOOGLE_AT.matcher(link);
        if (matcher.find()) {
            return pair(matcher.group(1), matcher.group(2), name);
        }
        return null;
    }

    // "lat,lon" optionally followed by "(name)" or ",name".
    private static Place pairWithName(String text) {
        if (text == null) {
            return null;
        }
        final Matcher matcher = PAIR.matcher(text);
        if (!matcher.find()) {
            return null;
        }
        String name = null;
        final String tail = text.substring(matcher.end()).trim();
        if (tail.startsWith("(") && tail.endsWith(")")) {
            name = tail.substring(1, tail.length() - 1).trim();
        }
        return pair(matcher.group(1), matcher.group(2), name);
    }

    private static Place pair(String lat, String lon, String name) {
        if (lat == null || lon == null) {
            return null;
        }
        try {
            return valid(Double.parseDouble(lat.trim()), Double.parseDouble(lon.trim()), name);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Place valid(double lat, double lon, String name) {
        if (Double.isNaN(lat) || Double.isNaN(lon) || lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            return null;
        }
        return new Place(lat, lon, name);
    }

    private static int indexOfAny(String text, char a, char b) {
        final int i = text.indexOf(a);
        final int j = text.indexOf(b);
        if (i < 0) {
            return j;
        }
        if (j < 0) {
            return i;
        }
        return Math.min(i, j);
    }

    // Punctuation the link ends a sentence with; a ')' only when unbalanced,
    // since geo:...?q=lat,lon(name) ends with one of its own.
    private static String trimTrailing(String link) {
        int end = link.length();
        while (end > 0) {
            final char c = link.charAt(end - 1);
            if (c == ')') {
                int open = 0;
                int close = 0;
                for (int i = 0; i < end; i++) {
                    if (link.charAt(i) == '(') {
                        open++;
                    } else if (link.charAt(i) == ')') {
                        close++;
                    }
                }
                if (close <= open) {
                    break;
                }
            } else if (".,;:!]}>\"'".indexOf(c) < 0) {
                break;
            }
            end--;
        }
        return link.substring(0, end);
    }
}
