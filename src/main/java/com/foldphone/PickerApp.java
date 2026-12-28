package com.foldphone;

/** Every app in one grid: opened by search, and by the empty half of split view. */
class PickerApp extends App {
    @Override
    int columns() {
        return 4;
    }

    @Override
    protected void render() {
        title("Apps");
        int first = x + (w - 96) / 2;
        int i = 0;
        for (Apps app : Apps.values()) {
            if (app == Apps.CAMERA) continue;
            int left = first + (i % 4) * 26;
            int top = y + 24 + (i / 4) * 30;
            icon(left, top, 18, app.icon, () -> app.open(pane));
            caption(app.label, left + 9, top + 20);
            i++;
        }
    }
}
