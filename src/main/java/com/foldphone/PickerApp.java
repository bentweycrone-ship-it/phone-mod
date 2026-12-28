package com.foldphone;

import java.util.function.Supplier;

/** The empty half of split view: choose which app goes there. */
class PickerApp extends App {
    @Override
    protected void render() {
        title("Pick an app");
        row(0, "Photos", 0xFFD0487F, PhotosApp::new);
        row(1, "Blackjack", 0xFF1F8A4C, BlackjackApp::new);
        row(2, "Clock", 0xFF2D5FA8, ClockApp::new);
        row(3, "Weather", 0xFF3D8BE0, WeatherApp::new);
        row(4, "Compass", 0xFF3A3F4D, CompassApp::new);
        row(5, "Settings", 0xFF7C808C, SettingsApp::new);
    }

    private void row(int index, String name, int color, Supplier<App> app) {
        button(x + 8, y + 28 + index * 26, w - 16, 21, name, color, () -> pane.open(app.get()));
    }
}
