#include <furi.h>
#include <gui/gui.h>
#include <gui/view_port.h>
#include <input/input.h>
#include <infrared_transmit.h>
#include <string.h>
#include "carbot_signals.h"

typedef struct {
    FuriMessageQueue* queue;
    ViewPort* view_port;
    Gui* gui;
    char status[32];
} DeskPetsApp;

static void draw_callback(Canvas* canvas, void* context) {
    DeskPetsApp* app = context;
    canvas_clear(canvas);
    canvas_set_font(canvas, FontPrimary);
    canvas_draw_str(canvas, 2, 10, "CARBOT IR");
    canvas_set_font(canvas, FontSecondary);
    canvas_draw_str(canvas, 2, 23, "UP/DOWN  Drive");
    canvas_draw_str(canvas, 2, 33, "LEFT/RIGHT  Turn");
    canvas_draw_str(canvas, 2, 43, "OK Fire   BACK Boost");
    canvas_draw_line(canvas, 0, 47, 127, 47);
    canvas_draw_str(canvas, 2, 58, app->status);
}

static void input_callback(InputEvent* input, void* context) {
    DeskPetsApp* app = context;
    furi_message_queue_put(app->queue, input, 0);
}

static bool transmit_capture(const char* name) {
    for(size_t i = 0; i < sizeof(carbot_captures) / sizeof(carbot_captures[0]); i++) {
        const CarbotCapture* capture = &carbot_captures[i];
        if(strcmp(capture->name, name) != 0) continue;
        infrared_send_raw_ext(
            capture->timings, capture->count, true, CARBOT_CARRIER_HZ, CARBOT_DUTY_CYCLE);
        return true;
    }
    return false;
}

int32_t deskpets_remote_app(void* context) {
    UNUSED(context);
    DeskPetsApp app = {
        .queue = furi_message_queue_alloc(8, sizeof(InputEvent)),
        .view_port = view_port_alloc(),
        .gui = furi_record_open(RECORD_GUI),
    };
    snprintf(app.status, sizeof(app.status), "Ready: hold Back to exit");
    view_port_draw_callback_set(app.view_port, draw_callback, &app);
    view_port_input_callback_set(app.view_port, input_callback, &app);
    gui_add_view_port(app.gui, app.view_port, GuiLayerFullscreen);

    bool running = true;
    while(running) {
        InputEvent event;
        if(furi_message_queue_get(app.queue, &event, FuriWaitForever) != FuriStatusOk) continue;
        if(event.key == InputKeyBack && event.type == InputTypeLong) {
            running = false;
            continue;
        }
        const char* command = NULL;
        if(event.type == InputTypeRelease &&
           (event.key == InputKeyUp || event.key == InputKeyDown ||
            event.key == InputKeyLeft || event.key == InputKeyRight)) {
            command = "Stop";
        } else if(event.type == InputTypePress || event.type == InputTypeRepeat) {
            switch(event.key) {
            case InputKeyUp: command = "Forward"; break;
            case InputKeyDown: command = "Backward"; break;
            case InputKeyLeft: command = "Left"; break;
            case InputKeyRight: command = "Right"; break;
            default: break;
            }
        } else if(event.type == InputTypeShort) {
            if(event.key == InputKeyOk) command = "Fire_1";
            if(event.key == InputKeyBack) command = "Boost";
        } else if(event.type == InputTypeLong && event.key == InputKeyOk) {
            command = "Fire_2";
        }
        if(command) {
            bool sent = transmit_capture(command);
            snprintf(app.status, sizeof(app.status), "%s: %s", command, sent ? "sent" : "unknown");
            view_port_update(app.view_port);
        }
    }

    gui_remove_view_port(app.gui, app.view_port);
    view_port_free(app.view_port);
    furi_message_queue_free(app.queue);
    furi_record_close(RECORD_GUI);
    return 0;
}
