package com.foldphone;

class Pane {
    App app;

    Pane() {
        open(new HomeApp());
    }

    void open(App next) {
        if (app != null) app.close();
        next.pane = this;
        app = next;
    }
}
