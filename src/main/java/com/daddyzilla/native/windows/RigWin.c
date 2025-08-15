// RigWin.c  (build as RigWin.dll for x64)
#define WIN32_LEAN_AND_MEAN
#include <windows.h>
#include <windowsx.h>  // GET_X_LPARAM, GET_Y_LPARAM, GET_WHEEL_DELTA_WPARAM
#include <jni.h>
#include <stdint.h>
#include <stdlib.h>

/* =========================================
 * Window state
 * ========================================= */
typedef struct {
    jobject cbGlobalRef;
    int width, height;
    BOOL trackingMouse;   // for enter/leave
    int  wheelRemainder;  // reserved (partial wheel deltas)
} WindowState;

/* =========================================
 * Globals
 * ========================================= */
static JavaVM* g_vm = NULL;
static const char* kWndClass = "RigWnd";

static jclass    g_cbClass = NULL;
static jmethodID g_onKey = NULL, g_onMouse = NULL, g_onResize = NULL;

static ATOM g_classAtom = 0; // ensure single registration

/* =========================================
 * Utilities
 * ========================================= */

// Modifiers bitmask: SHIFT=1, CTRL=2, ALT=4, LMB=8, RMB=16, MMB=32
static int query_mods(void)
{
    int m = 0;
    if (GetKeyState(VK_SHIFT)   & 0x8000) m |= 1;
    if (GetKeyState(VK_CONTROL) & 0x8000) m |= 2;
    if (GetKeyState(VK_MENU)    & 0x8000) m |= 4;
    if (GetKeyState(VK_LBUTTON) & 0x8000) m |= 8;
    if (GetKeyState(VK_RBUTTON) & 0x8000) m |= 16;
    if (GetKeyState(VK_MBUTTON) & 0x8000) m |= 32;
    return m;
}

static JNIEnv* get_env(void){
    JNIEnv* env = NULL;
    (*g_vm)->GetEnv(g_vm, (void**)&env, JNI_VERSION_1_8);
    if (!env) (*g_vm)->AttachCurrentThread(g_vm, (void**)&env, NULL);
    return env;
}

// Minimal helper to satisfy -Xcheck:jni: check&clear any pending Java exception
static void jni_check(JNIEnv* env, const char* where) {
    if ((*env)->ExceptionCheck(env)) {
        // Print full Java exception/stack to stderr
        (*env)->ExceptionDescribe(env);
        (*env)->ExceptionClear(env);
        // Leave a breadcrumb in the native debugger too
        OutputDebugStringA(where);
        OutputDebugStringA("\n");
    }
}

/* =========================================
 * RIG event type ints (must match Java)
 * ========================================= */
enum {
    KEY_PRESS   = 0,
    KEY_RELEASE = 1,

    MOUSE_MOVE  = 0,
    MOUSE_DOWN  = 1,
    MOUSE_UP    = 2,
    MOUSE_WHEEL = 3,
    MOUSE_ENTER = 4,
    MOUSE_EXIT  = 5,
    MOUSE_DRAG  = 6
};

/* =========================================
 * Java callback shims (with JNI checks)
 * ========================================= */
static void cb_onResize(HWND hWnd, int w, int h){
    WindowState* st = (WindowState*)GetWindowLongPtr(hWnd, GWLP_USERDATA);
    if (!st || !st->cbGlobalRef || !g_onResize) return;
    st->width = w; st->height = h;
    JNIEnv* env = get_env();
    (*env)->CallVoidMethod(env, st->cbGlobalRef, g_onResize, (jint)w, (jint)h);
    jni_check(env, "cb_onResize -> onResize");
}

static void cb_onKey(HWND hWnd, int type, int keycode){
    WindowState* st = (WindowState*)GetWindowLongPtr(hWnd, GWLP_USERDATA);
    if (!st || !st->cbGlobalRef || !g_onKey) return;
    JNIEnv* env = get_env();
    jlong now = (jlong)GetTickCount64() * 1000000LL;
    int mods = query_mods();
    (*env)->CallVoidMethod(env, st->cbGlobalRef, g_onKey, (jint)type, (jint)keycode, (jint)mods, now);
    jni_check(env, "cb_onKey -> onKey");
}

static void cb_onMouse(HWND hWnd, int type, int x, int y, int btn, int wheel){
    WindowState* st = (WindowState*)GetWindowLongPtr(hWnd, GWLP_USERDATA);
    if (!st || !st->cbGlobalRef || !g_onMouse) return;
    JNIEnv* env = get_env();
    jlong now = (jlong)GetTickCount64() * 1000000LL;
    int mods = query_mods();
    (*env)->CallVoidMethod(env, st->cbGlobalRef, g_onMouse,
        (jint)type, (jint)x, (jint)y, (jint)btn, (jint)wheel, (jint)mods, now);
    jni_check(env, "cb_onMouse -> onMouse");
}

/* =========================================
 * Helpers
 * ========================================= */
static void ensure_track_mouse(HWND hWnd, WindowState* st)
{
    if (st && !st->trackingMouse) {
        TRACKMOUSEEVENT tme = {0};
        tme.cbSize = sizeof(tme);
        tme.dwFlags = TME_LEAVE;
        tme.hwndTrack = hWnd;
        if (TrackMouseEvent(&tme)) {
            st->trackingMouse = TRUE;
            POINT pt; GetCursorPos(&pt); ScreenToClient(hWnd, &pt);
            cb_onMouse(hWnd, MOUSE_ENTER, pt.x, pt.y, -1, 0);
        }
    }
}

/* =========================================
 * WndProc
 * ========================================= */
static LRESULT CALLBACK WndProc(HWND hWnd, UINT msg, WPARAM wParam, LPARAM lParam){
    WindowState* st = (WindowState*)GetWindowLongPtr(hWnd, GWLP_USERDATA);
    switch (msg){
    case WM_SIZE: {
        cb_onResize(hWnd, LOWORD(lParam), HIWORD(lParam));
        return 0;
    }

    case WM_KEYDOWN:
        cb_onKey(hWnd, KEY_PRESS, (int)wParam);
        return 0;

    case WM_KEYUP:
        cb_onKey(hWnd, KEY_RELEASE, (int)wParam);
        return 0;

    // Mouse buttons
    case WM_LBUTTONDOWN: SetCapture(hWnd); cb_onMouse(hWnd, MOUSE_DOWN, GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam), 0, 0); return 0;
    case WM_LBUTTONUP:   ReleaseCapture(); cb_onMouse(hWnd, MOUSE_UP,   GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam), 0, 0); return 0;

    case WM_RBUTTONDOWN: SetCapture(hWnd); cb_onMouse(hWnd, MOUSE_DOWN, GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam), 1, 0); return 0;
    case WM_RBUTTONUP:   ReleaseCapture(); cb_onMouse(hWnd, MOUSE_UP,   GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam), 1, 0); return 0;

    case WM_MBUTTONDOWN: SetCapture(hWnd); cb_onMouse(hWnd, MOUSE_DOWN, GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam), 2, 0); return 0;
    case WM_MBUTTONUP:   ReleaseCapture(); cb_onMouse(hWnd, MOUSE_UP,   GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam), 2, 0); return 0;

    // Mouse move / drag
    case WM_MOUSEMOVE: {
        ensure_track_mouse(hWnd, st);
        int x = GET_X_LPARAM(lParam);
        int y = GET_Y_LPARAM(lParam);
        if (wParam & (MK_LBUTTON | MK_RBUTTON | MK_MBUTTON)) {
            cb_onMouse(hWnd, MOUSE_DRAG, x, y, -1, 0);
        } else {
            cb_onMouse(hWnd, MOUSE_MOVE, x, y, -1, 0);
        }
        return 0;
    }

    // Mouse wheel (pass raw delta)
    case WM_MOUSEWHEEL: {
        POINT pt = { GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam) };
        ScreenToClient(hWnd, &pt);
        int deltaRaw = GET_WHEEL_DELTA_WPARAM(wParam);
        cb_onMouse(hWnd, MOUSE_WHEEL, pt.x, pt.y, -1, deltaRaw);
        return 0;
    }

    case WM_MOUSELEAVE: {
        if (st) st->trackingMouse = FALSE;
        POINT pt; GetCursorPos(&pt); ScreenToClient(hWnd, &pt);
        cb_onMouse(hWnd, MOUSE_EXIT, pt.x, pt.y, -1, 0);
        return 0;
    }

    case WM_NCDESTROY: {
        WindowState* st2 = (WindowState*)GetWindowLongPtr(hWnd, GWLP_USERDATA);
        if (st2) {
            JNIEnv* env = get_env();
            if (st2->cbGlobalRef) (*env)->DeleteGlobalRef(env, st2->cbGlobalRef);
            free(st2);
            SetWindowLongPtr(hWnd, GWLP_USERDATA, 0);
        }
        break;
    }

    case WM_DESTROY:
        PostQuitMessage(0);
        return 0;
    }
    return DefWindowProc(hWnd, msg, wParam, lParam);
}

/* =========================================
 * JNI lifecycle
 * ========================================= */
JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void* reserved){
    g_vm = vm;
    return JNI_VERSION_1_8;
}

// package: com.daddyzilla.rig
JNIEXPORT void JNICALL Java_com_daddyzilla_rig_Rig_init(JNIEnv* env, jclass cls){
    if (!g_classAtom) {
        WNDCLASSA wc = {0};
        wc.lpfnWndProc   = WndProc;
        wc.hInstance     = GetModuleHandleA(NULL);
        wc.lpszClassName = kWndClass;
        wc.hCursor       = LoadCursor(NULL, IDC_ARROW);
        g_classAtom = RegisterClassA(&wc);
    }

    jclass cbLocal = (*env)->FindClass(env, "com/daddyzilla/rig/RigCallbacks");
    jni_check(env, "Rig_init FindClass");
    if (!cbLocal) return;

    g_cbClass = (jclass)(*env)->NewGlobalRef(env, cbLocal);
    jni_check(env, "Rig_init NewGlobalRef");
    if (!g_cbClass) return;

    g_onKey    = (*env)->GetMethodID(env, g_cbClass, "onKey",   "(IIIJ)V");
    jni_check(env, "Rig_init GetMethodID onKey");
    g_onMouse  = (*env)->GetMethodID(env, g_cbClass, "onMouse", "(IIIIIIJ)V");
    jni_check(env, "Rig_init GetMethodID onMouse");
    g_onResize = (*env)->GetMethodID(env, g_cbClass, "onResize","(II)V");
    jni_check(env, "Rig_init GetMethodID onResize");
}

JNIEXPORT void JNICALL Java_com_daddyzilla_rig_Rig_shutdown(JNIEnv* env, jclass cls){
    if (g_cbClass){ (*env)->DeleteGlobalRef(env, g_cbClass); g_cbClass = NULL; }
}

/* =========================================
 * RigWindow JNI (lifecycle)
 * ========================================= */
JNIEXPORT jlong JNICALL Java_com_daddyzilla_rig_RigWindow_create
  (JNIEnv* env, jclass cls, jstring jtitle, jint w, jint h, jboolean resizable, jboolean visible)
{
    const char* title = (*env)->GetStringUTFChars(env, jtitle, NULL);

    DWORD style = WS_OVERLAPPEDWINDOW;
    if (!resizable) {
        style &= ~(WS_THICKFRAME | WS_MAXIMIZEBOX);
    }

    RECT rc = {0, 0, w, h};
    AdjustWindowRectEx(&rc, style, FALSE, 0);
    int WW = rc.right - rc.left;
    int HH = rc.bottom - rc.top;

    HWND hwnd = CreateWindowExA(
        0, kWndClass, title, style,
        CW_USEDEFAULT, CW_USEDEFAULT, WW, HH,
        NULL, NULL, GetModuleHandleA(NULL), NULL);

    (*env)->ReleaseStringUTFChars(env, jtitle, title);

    if (!hwnd) {
        return 0;
    }

    WindowState* st = (WindowState*)calloc(1, sizeof(WindowState));
    st->trackingMouse = FALSE;
    st->wheelRemainder = 0;
    SetWindowLongPtrA(hwnd, GWLP_USERDATA, (LONG_PTR)st);

    if (visible) ShowWindow(hwnd, SW_SHOW);
    return (jlong)(intptr_t)hwnd;
}

JNIEXPORT void JNICALL Java_com_daddyzilla_rig_RigWindow_destroy
  (JNIEnv* env, jclass cls, jlong hwndLong)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    if (!hwnd) return;
    WindowState* st = (WindowState*)GetWindowLongPtrA(hwnd, GWLP_USERDATA);
    if (st) {
        if (st->cbGlobalRef) (*env)->DeleteGlobalRef(env, st->cbGlobalRef);
        free(st);
        SetWindowLongPtr(hwnd, GWLP_USERDATA, 0);
    }
    DestroyWindow(hwnd);
}

JNIEXPORT void JNICALL Java_com_daddyzilla_rig_RigWindow_setTitle
  (JNIEnv* env, jclass cls, jlong hwndLong, jstring jtitle)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    if (!hwnd) return;
    const char* title = (*env)->GetStringUTFChars(env, jtitle, NULL);
    SetWindowTextA(hwnd, title);
    (*env)->ReleaseStringUTFChars(env, jtitle, title);
}

JNIEXPORT jint JNICALL Java_com_daddyzilla_rig_RigWindow_getWidth
  (JNIEnv* env, jclass cls, jlong hwndLong)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    if (!hwnd) return 0;
    RECT r; GetClientRect(hwnd, &r);
    return (jint)(r.right - r.left);
}

JNIEXPORT jint JNICALL Java_com_daddyzilla_rig_RigWindow_getHeight
  (JNIEnv* env, jclass cls, jlong hwndLong)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    if (!hwnd) return 0;
    RECT r; GetClientRect(hwnd, &r);
    return (jint)(r.bottom - r.top);
}

JNIEXPORT void JNICALL Java_com_daddyzilla_rig_RigWindow_setVisible
  (JNIEnv* env, jclass cls, jlong hwndLong, jboolean visible)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    if (!hwnd) return;
    ShowWindow(hwnd, visible ? SW_SHOW : SW_HIDE);
}

JNIEXPORT void JNICALL Java_com_daddyzilla_rig_RigWindow_focus
  (JNIEnv* env, jclass cls, jlong hwndLong)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    if (!hwnd) return;
    SetForegroundWindow(hwnd);
    SetFocus(hwnd);
}

JNIEXPORT void JNICALL Java_com_daddyzilla_rig_RigWindow_registerCallbacks
  (JNIEnv* env, jclass cls, jlong hwndLong, jobject cb)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    if (!hwnd) return;
    WindowState* st = (WindowState*)GetWindowLongPtrA(hwnd, GWLP_USERDATA);
    if (!st) return;

    if (st->cbGlobalRef) (*env)->DeleteGlobalRef(env, st->cbGlobalRef);
    st->cbGlobalRef = (*env)->NewGlobalRef(env, cb);
}

/* =========================================
 * Event pump
 * ========================================= */
JNIEXPORT void JNICALL Java_com_daddyzilla_rig_Rig_poll
  (JNIEnv* env, jclass cls)
{
    MSG msg;
    while (PeekMessageA(&msg, NULL, 0, 0, PM_REMOVE)) {
        TranslateMessage(&msg);
        DispatchMessageA(&msg);
    }
}

JNIEXPORT void JNICALL Java_com_daddyzilla_rig_Rig_waitEvents
  (JNIEnv* env, jclass cls)
{
    MSG msg;
    GetMessageA(&msg, NULL, 0, 0);
    TranslateMessage(&msg);
    DispatchMessageA(&msg);
}

/* =========================================
 * Rig.present — blit ARGB int[] to HWND
 * ========================================= */
JNIEXPORT void JNICALL Java_com_daddyzilla_rig_Rig_present
  (JNIEnv* env, jclass cls, jlong hwndLong, jintArray jpixels, jint w, jint h)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    if (!hwnd || !jpixels || w <= 0 || h <= 0) return;

    HDC hdc = GetDC(hwnd);
    if (!hdc) return;

    BITMAPINFO bmi;
    ZeroMemory(&bmi, sizeof(bmi));
    bmi.bmiHeader.biSize        = sizeof(BITMAPINFOHEADER);
    bmi.bmiHeader.biWidth       = w;
    bmi.bmiHeader.biHeight      = -h; // top-down
    bmi.bmiHeader.biPlanes      = 1;
    bmi.bmiHeader.biBitCount    = 32;
    bmi.bmiHeader.biCompression = BI_RGB;

    jboolean isCopy = JNI_FALSE;
    jint* pixels = (*env)->GetIntArrayElements(env, jpixels, &isCopy);
    if (pixels) {
        RECT cr; GetClientRect(hwnd, &cr);
        int dstW = cr.right - cr.left;
        int dstH = cr.bottom - cr.top;

        StretchDIBits(
            hdc, 0, 0, dstW, dstH,
            0, 0, w, h,
            pixels, &bmi,
            DIB_RGB_COLORS, SRCCOPY
        );

        (*env)->ReleaseIntArrayElements(env, jpixels, pixels, JNI_ABORT);
    }

    ReleaseDC(hwnd, hdc);
}

/* =========================================
 * Fullscreen helpers (JNI)
 * ========================================= */

// com.daddyzilla.rig.RigWindow.maximize(long hwnd)
JNIEXPORT void JNICALL Java_com_daddyzilla_rig_RigWindow_maximize
  (JNIEnv* env, jclass cls, jlong hwndLong)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    if (!hwnd) return;

    LONG_PTR style = GetWindowLongPtr(hwnd, GWL_STYLE);
    BOOL borderless = ((style & (WS_CAPTION | WS_THICKFRAME)) == 0);

    HMONITOR hmon = MonitorFromWindow(hwnd, MONITOR_DEFAULTTONEAREST);
    MONITORINFO mi; mi.cbSize = sizeof(mi);
    if (GetMonitorInfo(hmon, &mi)) {
        RECT r = borderless ? mi.rcMonitor : mi.rcWork;
        SetWindowPos(hwnd, HWND_TOP, r.left, r.top,
            r.right - r.left, r.bottom - r.top,
            SWP_NOZORDER | SWP_FRAMECHANGED);
    } else {
        ShowWindow(hwnd, SW_MAXIMIZE);
    }
}

// com.daddyzilla.rig.RigWindow.setDecorated(long hwnd, boolean decorated)
JNIEXPORT void JNICALL Java_com_daddyzilla_rig_RigWindow_setDecorated
  (JNIEnv* env, jclass cls, jlong hwndLong, jboolean decorated)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    if (!hwnd) return;

    LONG_PTR style = GetWindowLongPtr(hwnd, GWL_STYLE);
    LONG_PTR ex    = GetWindowLongPtr(hwnd, GWL_EXSTYLE);

    if (decorated) {
        style |= (WS_CAPTION | WS_THICKFRAME | WS_MINIMIZEBOX | WS_MAXIMIZEBOX | WS_SYSMENU);
    } else {
        style &= ~(WS_CAPTION | WS_THICKFRAME | WS_MINIMIZEBOX | WS_MAXIMIZEBOX | WS_SYSMENU);
    }

    SetWindowLongPtr(hwnd, GWL_STYLE, style);
    SetWindowLongPtr(hwnd, GWL_EXSTYLE, ex);
    SetWindowPos(hwnd, NULL, 0, 0, 0, 0,
        SWP_NOMOVE | SWP_NOSIZE | SWP_NOZORDER | SWP_FRAMECHANGED);
}
