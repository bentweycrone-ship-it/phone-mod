package com.foldphone;

import java.util.function.Supplier;

/** Every app on the phone. The camera has no App: it opens its own screen. */
enum Apps {
    CAMERA("Camera", Icon.CAMERA, null),
    PHOTOS("Photos", Icon.PHOTOS, PhotosApp::new),
    MUSIC("Music", Icon.MUSIC, MusicApp::new),
    MAP("Map", Icon.MAP, MapApp::new),
    CLOCK("Clock", Icon.CLOCK, ClockApp::new),
    CALENDAR("Calendar", Icon.CALENDAR, CalendarApp::new),
    WEATHER("Weather", Icon.WEATHER, WeatherApp::new),
    COMPASS("Compass", Icon.COMPASS, CompassApp::new),
    CALC("Calc", Icon.CALC, CalculatorApp::new),
    SETTINGS("Settings", Icon.SETTINGS, SettingsApp::new),
    BLACKJACK("Blackjack", Icon.CARDS, BlackjackApp::new),
    SNAKE("Snake", Icon.SNAKE, SnakeApp::new),
    TILES("2048", Icon.TILES, Game2048App::new),
    MINES("Mines", Icon.MINE, MinesApp::new),
    TICTAC("TicTac", Icon.TICTAC, TicTacToeApp::new),
    PONG("Pong", Icon.PONG, PongApp::new),
    MEMORY("Memory", Icon.MEMORY, MemoryApp::new),
    ELYTRA("Elytra", Icon.ELYTRA, ElytraApp::new);

    static final Apps[] DOCK = {CAMERA, PHOTOS, MUSIC, MAP};
    static final Apps[] GRID = {CLOCK, CALENDAR, WEATHER, COMPASS, CALC, SETTINGS, BLACKJACK, SNAKE,
            TILES, MINES, TICTAC, PONG, MEMORY, ELYTRA};

    final String label;
    final Icon icon;
    private final Supplier<App> maker;

    Apps(String label, Icon icon, Supplier<App> maker) {
        this.label = label;
        this.icon = icon;
        this.maker = maker;
    }

    void open(Pane pane) {
        if (maker == null) Phone.openCamera();
        else pane.open(maker.get());
    }
}
