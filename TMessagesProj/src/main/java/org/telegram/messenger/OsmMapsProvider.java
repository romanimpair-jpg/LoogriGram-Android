package org.telegram.messenger;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.location.Location;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.core.util.Consumer;

import org.osmdroid.config.Configuration;
import org.osmdroid.config.IConfigurationProvider;
import org.osmdroid.events.MapListener;
import org.osmdroid.events.ScrollEvent;
import org.osmdroid.events.ZoomEvent;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polygon;
import org.osmdroid.views.overlay.TilesOverlay;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.IMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.Components.LayoutHelper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

// LoogriGram: LoogriGram's own map (the user, 2026-12-13), drawn with osmdroid
// (Apache-2.0) from OpenStreetMap's standard tiles, in place of Google Maps,
// which the fork never ships. The map screens talk to it through IMapsProvider;
// its shape follows the osmdroid providers in Nullgram and Nnngram (GPL-2.0),
// rewritten here.
//
// OpenStreetMap's tile policy (operations.osmfoundation.org/policies/tiles):
// tiles from exactly tile.openstreetmap.org (osmdroid's MAPNIK, which also caps
// downloads at two at a time and never fetches tiles ahead of what is on
// screen), a User-Agent naming the app - osmdroid refuses to download with its
// own default - the server's caching honoured, and the credit always visible on
// the map. Tiles are cached in the app's own cache, never on shared storage.
// They are fetched directly, not through the app's proxy, which only carries
// Telegram's own connection.
//
// The map itself never reads the user's location: the location layer starts
// only when a screen calls setMyLocationEnabled(true) after the user asked, and
// stays off across pauses until asked again.
public class OsmMapsProvider implements IMapsProvider {

    private static final String COPYRIGHT_URL = "https://www.openstreetmap.org/copyright";
    private static final double MIN_ZOOM = 2.0;
    // Tiles stop at zoom 19; the last level is drawn from them enlarged.
    private static final double MAX_ZOOM = 20.0;
    // How long the camera must stay still before it counts as idle.
    private static final long IDLE_DELAY = 300;

    // Inverted, then turned half way round the colour wheel: dark ground and
    // light labels, with water still blue and parks still green.
    private static final ColorMatrixColorFilter DARK_TILES = new ColorMatrixColorFilter(new float[] {
        0.505f, -1.258f, -0.127f, 0, 244.4f,
        -0.375f, -0.378f, -0.127f, 0, 244.4f,
        -0.375f, -1.258f, 0.753f, 0, 244.4f,
        0, 0, 0, 1, 0
    });

    private static boolean configured;

    private static void configure() {
        if (configured) {
            return;
        }
        configured = true;
        final IConfigurationProvider configuration = Configuration.getInstance();
        configuration.setUserAgentValue("LoogriGram/" + BuildVars.BUILD_VERSION_STRING);
        final File base = new File(ApplicationLoader.applicationContext.getCacheDir(), "osmdroid");
        configuration.setOsmdroidBasePath(base);
        configuration.setOsmdroidTileCache(new File(base, "tiles"));
        configuration.setTileFileSystemCacheMaxBytes(100L * 1024 * 1024);
        configuration.setTileFileSystemCacheTrimBytes(80L * 1024 * 1024);
    }

    private static GeoPoint geoPoint(LatLng latLng) {
        return new GeoPoint(latLng.latitude, latLng.longitude);
    }

    private static LatLng latLng(org.osmdroid.api.IGeoPoint point) {
        return new LatLng(point.getLatitude(), point.getLongitude());
    }

    @Override
    public IMapView onCreateMapView(Context context) {
        configure();
        return new OsmMapView(context);
    }

    @Override
    public IMarkerOptions onCreateMarkerOptions() {
        return new OsmMarkerOptions();
    }

    @Override
    public ICircleOptions onCreateCircleOptions() {
        return new OsmCircleOptions();
    }

    @Override
    public ILatLngBoundsBuilder onCreateLatLngBoundsBuilder() {
        return new OsmLatLngBoundsBuilder();
    }

    @Override
    public ICameraUpdate newCameraUpdateLatLng(LatLng latLng) {
        return new OsmCameraUpdate(latLng, null, null, 0);
    }

    @Override
    public ICameraUpdate newCameraUpdateLatLngZoom(LatLng latLng, float zoom) {
        return new OsmCameraUpdate(latLng, zoom, null, 0);
    }

    @Override
    public ICameraUpdate newCameraUpdateLatLngBounds(ILatLngBounds bounds, int padding) {
        return new OsmCameraUpdate(null, null, ((OsmLatLngBounds) bounds).box, padding);
    }

    private static final class OsmCameraUpdate implements ICameraUpdate {
        private final LatLng target;
        private final Float zoom;
        private final BoundingBox bounds;
        private final int padding;

        private OsmCameraUpdate(LatLng target, Float zoom, BoundingBox bounds, int padding) {
            this.target = target;
            this.zoom = zoom;
            this.bounds = bounds;
            this.padding = padding;
        }
    }

    private static final class OsmLatLngBoundsBuilder implements ILatLngBoundsBuilder {
        private final ArrayList<GeoPoint> points = new ArrayList<>();

        @Override
        public ILatLngBoundsBuilder include(LatLng latLng) {
            points.add(geoPoint(latLng));
            return this;
        }

        @Override
        public ILatLngBounds build() {
            return new OsmLatLngBounds(BoundingBox.fromGeoPoints(points));
        }
    }

    private static final class OsmLatLngBounds implements ILatLngBounds {
        private final BoundingBox box;

        private OsmLatLngBounds(BoundingBox box) {
            this.box = box;
        }

        @Override
        public LatLng getCenter() {
            return latLng(box.getCenterWithDateLine());
        }
    }

    private static final class OsmMarkerOptions implements IMarkerOptions {
        private LatLng position = new LatLng(0, 0);
        private Bitmap iconBitmap;
        private int iconResId;
        // Google's default: the bottom middle of the icon sits on the point.
        private float anchorU = 0.5f;
        private float anchorV = 1.0f;
        private boolean flat;

        @Override
        public IMarkerOptions position(LatLng latLng) {
            position = latLng;
            return this;
        }

        @Override
        public IMarkerOptions icon(Bitmap bitmap) {
            iconBitmap = bitmap;
            iconResId = 0;
            return this;
        }

        @Override
        public IMarkerOptions icon(int resId) {
            iconResId = resId;
            iconBitmap = null;
            return this;
        }

        @Override
        public IMarkerOptions anchor(float lat, float lng) {
            anchorU = lat;
            anchorV = lng;
            return this;
        }

        @Override
        public IMarkerOptions flat(boolean flat) {
            this.flat = flat;
            return this;
        }
    }

    private static final class OsmCircleOptions implements ICircleOptions {
        private LatLng center = new LatLng(0, 0);
        private double radius;
        private int strokeColor = Color.BLACK;
        private int fillColor = Color.TRANSPARENT;
        private int strokeWidth = 10;
        private List<PatternItem> pattern;

        @Override
        public ICircleOptions center(LatLng latLng) {
            center = latLng;
            return this;
        }

        @Override
        public ICircleOptions radius(double radius) {
            this.radius = radius;
            return this;
        }

        @Override
        public ICircleOptions strokeColor(int color) {
            strokeColor = color;
            return this;
        }

        @Override
        public ICircleOptions fillColor(int color) {
            fillColor = color;
            return this;
        }

        @Override
        public ICircleOptions strokePattern(List<PatternItem> patternItems) {
            pattern = patternItems;
            return this;
        }

        @Override
        public ICircleOptions strokeWidth(int width) {
            strokeWidth = width;
            return this;
        }
    }

    private static final class OsmMapView implements IMapView {
        private final Container container;
        private final MapView mapView;
        private final TextView attribution;
        private OsmMap map;

        private ITouchInterceptor dispatchInterceptor;
        private ITouchInterceptor interceptInterceptor;
        private Runnable onLayoutListener;
        private boolean touching;

        private final class Container extends FrameLayout {
            private Container(Context context) {
                super(context);
            }

            @Override
            public boolean dispatchTouchEvent(MotionEvent ev) {
                final int action = ev.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    touching = true;
                }
                final boolean result;
                if (dispatchInterceptor != null) {
                    result = dispatchInterceptor.onInterceptTouchEvent(ev, super::dispatchTouchEvent);
                } else {
                    result = super.dispatchTouchEvent(ev);
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    touching = false;
                    if (map != null) {
                        map.scheduleIdle();
                    }
                }
                return result;
            }

            @Override
            public boolean onInterceptTouchEvent(MotionEvent ev) {
                if (interceptInterceptor != null) {
                    return interceptInterceptor.onInterceptTouchEvent(ev, super::onInterceptTouchEvent);
                }
                return super.onInterceptTouchEvent(ev);
            }

            @Override
            protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                super.onLayout(changed, left, top, right, bottom);
                if (onLayoutListener != null) {
                    onLayoutListener.run();
                }
            }
        }

        private OsmMapView(Context context) {
            container = new Container(context);

            mapView = new MapView(context);
            mapView.setTileSource(TileSourceFactory.MAPNIK);
            mapView.setTilesScaledToDpi(true);
            mapView.setMultiTouchControls(true);
            mapView.getZoomController().setVisibility(CustomZoomButtonsController.Visibility.NEVER);
            mapView.setMinZoomLevel(MIN_ZOOM);
            mapView.setMaxZoomLevel(MAX_ZOOM);
            mapView.setVerticalMapRepetitionEnabled(false);
            mapView.setScrollableAreaLimitLatitude(MapView.getTileSystem().getMaxLatitude(), MapView.getTileSystem().getMinLatitude(), 0);
            mapView.getController().setZoom(MIN_ZOOM);
            container.addView(mapView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

            attribution = new TextView(context);
            attribution.setText("© OpenStreetMap contributors");
            attribution.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
            attribution.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(1), AndroidUtilities.dp(4), AndroidUtilities.dp(1));
            attribution.setOnClickListener(v -> Browser.openUrl(v.getContext(), COPYRIGHT_URL));
            container.addView(attribution, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.RIGHT | Gravity.BOTTOM, 0, 0, 4, 4));
            setAttributionColors(false);
        }

        private void setAttributionColors(boolean dark) {
            attribution.setTextColor(dark ? 0xffd0d0d0 : 0xff333333);
            attribution.setBackgroundColor(dark ? 0x99000000 : 0xb3ffffff);
        }

        @Override
        public View getView() {
            return container;
        }

        @Override
        public void getMapAsync(Consumer<IMap> callback) {
            if (map == null) {
                map = new OsmMap(this);
            }
            final OsmMap result = map;
            AndroidUtilities.runOnUIThread(() -> callback.accept(result));
        }

        @Override
        public void onResume() {
            mapView.onResume();
        }

        @Override
        public void onPause() {
            mapView.onPause();
        }

        @Override
        public void onDestroy() {
            if (map != null) {
                map.destroy();
            }
            mapView.onDetach();
        }

        @Override
        public void setOnDispatchTouchEventInterceptor(ITouchInterceptor touchInterceptor) {
            dispatchInterceptor = touchInterceptor;
        }

        @Override
        public void setOnInterceptTouchEventInterceptor(ITouchInterceptor touchInterceptor) {
            interceptInterceptor = touchInterceptor;
        }

        @Override
        public void setOnLayoutListener(Runnable callback) {
            onLayoutListener = callback;
        }
    }

    private static final class OsmMap implements IMap {
        private final OsmMapView owner;
        private final MapView mapView;
        private final Resources resources;

        private OwnLocationOverlay locationOverlay;
        private Consumer<Location> onMyLocationChange;
        private OnMarkerClickListener onMarkerClick;
        private OnCameraMoveStartedListener onMoveStarted;
        private Runnable onMove;
        private Runnable onIdle;
        private boolean moving;

        private final Runnable idleRunnable = new Runnable() {
            @Override
            public void run() {
                if (owner.touching) {
                    return;
                }
                moving = false;
                if (onIdle != null) {
                    onIdle.run();
                }
            }
        };

        private OsmMap(OsmMapView owner) {
            this.owner = owner;
            this.mapView = owner.mapView;
            this.resources = mapView.getContext().getResources();
            mapView.addMapListener(new MapListener() {
                @Override
                public boolean onScroll(ScrollEvent event) {
                    cameraChanged();
                    return false;
                }

                @Override
                public boolean onZoom(ZoomEvent event) {
                    cameraChanged();
                    return false;
                }
            });
        }

        private void cameraChanged() {
            if (!moving) {
                moving = true;
                if (onMoveStarted != null) {
                    onMoveStarted.onCameraMoveStarted(owner.touching ? OnCameraMoveStartedListener.REASON_GESTURE : OnCameraMoveStartedListener.REASON_DEVELOPER_ANIMATION);
                }
            }
            if (onMove != null) {
                onMove.run();
            }
            scheduleIdle();
        }

        private void scheduleIdle() {
            if (!moving) {
                return;
            }
            AndroidUtilities.cancelRunOnUIThread(idleRunnable);
            AndroidUtilities.runOnUIThread(idleRunnable, IDLE_DELAY);
        }

        private void destroy() {
            AndroidUtilities.cancelRunOnUIThread(idleRunnable);
            if (locationOverlay != null) {
                locationOverlay.wanted = false;
                locationOverlay.disableMyLocation();
            }
        }

        private void runWhenLaidOut(Runnable action) {
            if (mapView.isLayoutOccurred()) {
                action.run();
            } else {
                mapView.addOnFirstLayoutListener((v, left, top, right, bottom) -> action.run());
            }
        }

        private void apply(ICameraUpdate update, boolean animated, Long duration) {
            final OsmCameraUpdate osm = (OsmCameraUpdate) update;
            if (osm.bounds != null) {
                runWhenLaidOut(() -> mapView.zoomToBoundingBox(osm.bounds, animated, osm.padding, mapView.getMaxZoomLevel(), duration));
                return;
            }
            final GeoPoint target = geoPoint(osm.target);
            if (animated) {
                final double zoom = osm.zoom != null ? osm.zoom : mapView.getZoomLevelDouble();
                mapView.getController().animateTo(target, zoom, duration);
            } else {
                if (osm.zoom != null) {
                    mapView.getController().setZoom((double) osm.zoom);
                }
                mapView.getController().setCenter(target);
            }
        }

        @Override
        public void animateCamera(ICameraUpdate update) {
            apply(update, true, null);
        }

        @Override
        public void animateCamera(ICameraUpdate update, int duration) {
            apply(update, true, (long) duration);
        }

        @Override
        public void moveCamera(ICameraUpdate update) {
            apply(update, false, null);
        }

        @Override
        public float getMaxZoomLevel() {
            return (float) mapView.getMaxZoomLevel();
        }

        @Override
        public float getMinZoomLevel() {
            return (float) mapView.getMinZoomLevel();
        }

        @Override
        public void setMyLocationEnabled(boolean enabled) {
            if (enabled) {
                if (locationOverlay == null) {
                    final GpsMyLocationProvider provider = new GpsMyLocationProvider(mapView.getContext());
                    provider.setLocationUpdateMinTime(1000);
                    locationOverlay = new OwnLocationOverlay(provider, mapView);
                    mapView.getOverlayManager().add(locationOverlay);
                }
                locationOverlay.wanted = true;
                locationOverlay.enableMyLocation();
            } else if (locationOverlay != null) {
                locationOverlay.wanted = false;
                locationOverlay.disableMyLocation();
            }
            mapView.invalidate();
        }

        @Override
        public void setOnCameraIdleListener(Runnable callback) {
            onIdle = callback;
        }

        @Override
        public void setOnCameraMoveStartedListener(OnCameraMoveStartedListener onCameraMoveStartedListener) {
            onMoveStarted = onCameraMoveStartedListener;
        }

        @Override
        public CameraPosition getCameraPosition() {
            return new CameraPosition(latLng(mapView.getMapCenter()), (float) mapView.getZoomLevelDouble());
        }

        @Override
        public void setOnMapLoadedCallback(Runnable callback) {
            runWhenLaidOut(callback);
        }

        @Override
        public IProjection getProjection() {
            final org.osmdroid.views.Projection projection = mapView.getProjection();
            return latLng -> projection.toPixels(geoPoint(latLng), null);
        }

        // Google Maps' padding: the camera's target is drawn in the middle of
        // what the padding leaves, and the credit stays inside it.
        @Override
        public void setPadding(int left, int top, int right, int bottom) {
            mapView.setMapCenterOffset((left - right) / 2, (top - bottom) / 2);
            owner.attribution.setTranslationX(-right);
            owner.attribution.setTranslationY(-bottom);
            mapView.invalidate();
        }

        @Override
        public void setDarkMode(boolean dark) {
            final TilesOverlay tiles = mapView.getOverlayManager().getTilesOverlay();
            tiles.setColorFilter(dark ? DARK_TILES : null);
            tiles.setLoadingBackgroundColor(dark ? 0xff202124 : Color.rgb(216, 208, 208));
            tiles.setLoadingLineColor(dark ? 0xff2c2d30 : Color.rgb(200, 192, 192));
            owner.setAttributionColors(dark);
            mapView.invalidate();
        }

        @Override
        public IMarker addMarker(IMarkerOptions markerOptions) {
            final OsmMarkerOptions options = (OsmMarkerOptions) markerOptions;
            final Marker marker = new Marker(mapView);
            marker.setInfoWindow(null);
            marker.setPanToView(false);
            marker.setPosition(geoPoint(options.position));
            marker.setAnchor(options.anchorU, options.anchorV);
            marker.setFlat(options.flat);
            final OsmMarker result = new OsmMarker(this, marker);
            if (options.iconBitmap != null) {
                result.setIcon(options.iconBitmap);
            } else if (options.iconResId != 0) {
                result.setIcon(options.iconResId);
            }
            marker.setOnMarkerClickListener((m, view) -> onMarkerClick != null && onMarkerClick.onClick(result));
            mapView.getOverlayManager().add(marker);
            mapView.invalidate();
            return result;
        }

        @Override
        public void setOnMyLocationChangeListener(Consumer<Location> callback) {
            onMyLocationChange = callback;
        }

        @Override
        public void setOnMarkerClickListener(OnMarkerClickListener markerClickListener) {
            onMarkerClick = markerClickListener;
        }

        @Override
        public void setOnCameraMoveListener(Runnable callback) {
            onMove = callback;
        }

        @Override
        public ICircle addCircle(ICircleOptions circleOptions) {
            final OsmCircleOptions options = (OsmCircleOptions) circleOptions;
            final Polygon polygon = new Polygon();
            polygon.getOutlinePaint().setColor(options.strokeColor);
            polygon.getOutlinePaint().setStrokeWidth(options.strokeWidth);
            polygon.getFillPaint().setColor(options.fillColor);
            if (options.pattern != null && !options.pattern.isEmpty()) {
                final float[] intervals = new float[options.pattern.size() % 2 == 0 ? options.pattern.size() : options.pattern.size() * 2];
                for (int i = 0; i < intervals.length; i++) {
                    final PatternItem item = options.pattern.get(i % options.pattern.size());
                    intervals[i] = item instanceof PatternItem.Dash ? ((PatternItem.Dash) item).length : ((PatternItem.Gap) item).length;
                }
                polygon.getOutlinePaint().setPathEffect(new DashPathEffect(intervals, 0));
            }
            // Taps go through to the markers and the map underneath.
            polygon.setOnClickListener((p, view, eventPos) -> false);
            final OsmCircle circle = new OsmCircle(mapView, polygon, options.center, options.radius);
            mapView.getOverlayManager().add(polygon);
            mapView.invalidate();
            return circle;
        }

        // osmdroid's location layer, kept to what the user asked for: upstream
        // restarts the location provider on every resume, this only does when
        // the user turned it on and has not turned it off since.
        private final class OwnLocationOverlay extends MyLocationNewOverlay {
            private boolean wanted;

            private OwnLocationOverlay(IMyLocationProvider provider, MapView mapView) {
                super(provider, mapView);
                final Bitmap dot = locationDot(mapView.getContext());
                setPersonIcon(dot);
                setDirectionIcon(dot);
                setPersonAnchor(0.5f, 0.5f);
                setDirectionAnchor(0.5f, 0.5f);
                setDrawAccuracyEnabled(true);
            }

            @Override
            public void onResume() {
                if (wanted) {
                    enableMyLocation();
                }
            }

            @Override
            public void onLocationChanged(Location location, IMyLocationProvider source) {
                super.onLocationChanged(location, source);
                if (location != null) {
                    AndroidUtilities.runOnUIThread(() -> {
                        if (wanted && onMyLocationChange != null) {
                            onMyLocationChange.accept(location);
                        }
                    });
                }
            }
        }
    }

    private static Bitmap locationDot(Context context) {
        final int size = AndroidUtilities.dp(22);
        final Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(bitmap);
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final float center = size / 2f;
        paint.setColor(0x33000000);
        canvas.drawCircle(center, center, center, paint);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(center, center, center - AndroidUtilities.dp(1), paint);
        paint.setColor(0xff3d8af7);
        canvas.drawCircle(center, center, center - AndroidUtilities.dp(4), paint);
        return bitmap;
    }

    private static final class OsmMarker implements IMarker {
        private final OsmMap map;
        private final Marker marker;
        private Object tag;

        private OsmMarker(OsmMap map, Marker marker) {
            this.map = map;
            this.marker = marker;
        }

        @Override
        public Object getTag() {
            return tag;
        }

        @Override
        public void setTag(Object tag) {
            this.tag = tag;
        }

        @Override
        public LatLng getPosition() {
            return latLng(marker.getPosition());
        }

        @Override
        public void setPosition(LatLng latLng) {
            marker.setPosition(geoPoint(latLng));
            map.mapView.invalidate();
        }

        // Google turns a marker clockwise, osmdroid the other way.
        @Override
        public void setRotation(int rotation) {
            marker.setRotation(-rotation);
            map.mapView.invalidate();
        }

        @Override
        public void setIcon(Bitmap bitmap) {
            marker.setIcon(new BitmapDrawable(map.resources, bitmap));
            map.mapView.invalidate();
        }

        @SuppressLint("UseCompatLoadingForDrawables")
        @Override
        public void setIcon(int resId) {
            marker.setIcon(map.resources.getDrawable(resId));
            map.mapView.invalidate();
        }

        @Override
        public void remove() {
            marker.remove(map.mapView);
            map.mapView.invalidate();
        }
    }

    private static final class OsmCircle implements ICircle {
        private final MapView mapView;
        private final Polygon polygon;
        private LatLng center;
        private double radius;

        private OsmCircle(MapView mapView, Polygon polygon, LatLng center, double radius) {
            this.mapView = mapView;
            this.polygon = polygon;
            this.center = center;
            this.radius = radius;
            update();
        }

        private void update() {
            polygon.setPoints(Polygon.pointsAsCircle(geoPoint(center), radius));
            mapView.invalidate();
        }

        @Override
        public void setStrokeColor(int color) {
            polygon.getOutlinePaint().setColor(color);
            mapView.invalidate();
        }

        @Override
        public void setFillColor(int color) {
            polygon.getFillPaint().setColor(color);
            mapView.invalidate();
        }

        @Override
        public void setRadius(double radius) {
            this.radius = radius;
            update();
        }

        @Override
        public double getRadius() {
            return radius;
        }

        @Override
        public void setCenter(LatLng latLng) {
            center = latLng;
            update();
        }

        @Override
        public void remove() {
            mapView.getOverlayManager().remove(polygon);
            mapView.invalidate();
        }
    }
}
