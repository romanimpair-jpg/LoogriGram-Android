package org.telegram.messenger;

import android.content.Context;
import android.location.Location;
import android.os.Bundle;

import androidx.annotation.Keep;
import androidx.core.util.Consumer;

@Keep
public interface ILocationServiceProvider {
    // LoogriGram: PRIORITY_BALANCED_POWER_ACCURACY, PRIORITY_LOW_POWER and PRIORITY_NO_POWER
    // deleted - unused since Google's and Huawei's map and location providers went.
    int PRIORITY_HIGH_ACCURACY = 0;

    int STATUS_SUCCESS = 0,
        STATUS_RESOLUTION_REQUIRED = 1,
        STATUS_SETTINGS_CHANGE_UNAVAILABLE = 2;

    void init(Context context);
    ILocationRequest onCreateLocationRequest();
    IMapApiClient onCreateLocationServicesAPI(Context context, IAPIConnectionCallbacks connectionCallbacks, IAPIOnConnectionFailedListener failedListener);
    boolean checkServices();
    void getLastLocation(Consumer<Location> callback);
    void requestLocationUpdates(ILocationRequest request, ILocationListener locationListener);
    void removeLocationUpdates(ILocationListener locationListener);
    void checkLocationSettings(ILocationRequest request, Consumer<Integer> callback);

    interface ILocationRequest {
        void setPriority(int priority);
        void setInterval(long interval);
        void setFastestInterval(long interval);
    }

    interface IMapApiClient {
        void connect();
        void disconnect();
    }

    interface IAPIConnectionCallbacks {
        void onConnected(Bundle bundle);
        // LoogriGram: onConnectionSuspended() deleted - unused since Google's and Huawei's map and
        // location providers went.
    }

    interface IAPIOnConnectionFailedListener {
        // LoogriGram: onConnectionFailed() deleted - unused since Google's and Huawei's map and
        // location providers went.
    }

    interface ILocationListener {
        void onLocationChanged(Location location);
    }
}
