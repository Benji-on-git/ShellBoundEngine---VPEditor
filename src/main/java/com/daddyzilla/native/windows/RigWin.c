// rig_win.c  (build as rig.dll for x64)
#define WIN32_LEAN_AND_MEAN
#include <windows.h>
#include <windowsx.h>  // <-- for GET_X_LPARAM, GET_Y_LPARAM, GET_WHEEL_DELTA_WPARAM
#include <jni.h>
#include <stdint.h>
#include <stdlib.h>

typedef struct {
    jobject cbGlobalRef;
    int width, height;
} WindowState;

static JavaVM* g_vm = NULL;
static const char* kWndClass = "RigWnd";

static jclass    g_cbClass = NULL;
static jmethodID g_onKey = NULL, g_onMouse = NULL, g_onResize = NULL;

static JNIEnv* get_env(void){
    JNIEnv* env = NULL;
    (*g_vm)->GetEnv(g_vm, (void**)&env, JNI_VERSION_1_8);
    if (!env) (*g_vm)->AttachCurrentThread(g_vm, (void**)&env, NULL);
    return env;
}

static void cb_onResize(HWND hWnd, int w, int h){
    WindowState* st = (WindowState*)GetWindowLongPtr(hWnd, GWLP_USERDATA);
    if (!st || !st->cbGlobalRef || !g_onResize) return;
    JNIEnv* env = get_env();
    (*env)->CallVoidMethod(env, st->cbGlobalRef, g_onResize, (jint)w, (jint)h);
}
static void cb_onKey(HWND hWnd, int type, int keycode, int mods){
    WindowState* st = (WindowState*)GetWindowLongPtr(hWnd, GWLP_USERDATA);
    if (!st || !st->cbGlobalRef || !g_onKey) return;
    JNIEnv* env = get_env();
    jlong now = (jlong)GetTickCount64() * 1000000LL;
    (*env)->CallVoidMethod(env, st->cbGlobalRef, g_onKey, (jint)type, (jint)keycode, (jint)mods, now);
}
static void cb_onMouse(HWND hWnd, int type, int x, int y, int btn, int wheel, int mods){
    WindowState* st = (WindowState*)GetWindowLongPtr(hWnd, GWLP_USERDATA);
    if (!st || !st->cbGlobalRef || !g_onMouse) return;
    JNIEnv* env = get_env();
    jlong now = (jlong)GetTickCount64() * 1000000LL;
    (*env)->CallVoidMethod(env, st->cbGlobalRef, g_onMouse,
        (jint)type, (jint)x, (jint)y, (jint)btn, (jint)wheel, (jint)mods, now);
}

static LRESULT CALLBACK WndProc(HWND hWnd, UINT msg, WPARAM wParam, LPARAM lParam){
    switch (msg){
    case WM_SIZE: { cb_onResize(hWnd, LOWORD(lParam), HIWORD(lParam)); return 0; }
    case WM_KEYDOWN:   cb_onKey(hWnd, 0, (int)wParam, 0); return 0;
    case WM_KEYUP:     cb_onKey(hWnd, 1, (int)wParam, 0); return 0;
    case WM_LBUTTONDOWN: cb_onMouse(hWnd, 1, GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam), 0, 0, 0); return 0;
    case WM_LBUTTONUP:   cb_onMouse(hWnd, 2, GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam), 0, 0, 0); return 0;
    case WM_MOUSEMOVE:   cb_onMouse(hWnd, 0, GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam), -1, 0, 0); return 0;
    case WM_MOUSEWHEEL:  cb_onMouse(hWnd, 3, GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam), -1, GET_WHEEL_DELTA_WPARAM(wParam)/WHEEL_DELTA, 0); return 0;
    case WM_DESTROY: PostQuitMessage(0); return 0;
    }
    return DefWindowProc(hWnd, msg, wParam, lParam);
}

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void* reserved){
    g_vm = vm; return JNI_VERSION_1_8;
}

// package: com.daddyzilla.sbengine.rig
JNIEXPORT void JNICALL Java_com_daddyzilla_rig_Rig_init(JNIEnv* env, jclass cls){
    WNDCLASSA wc = {0};
    wc.lpfnWndProc = WndProc;
    wc.hInstance   = GetModuleHandleA(NULL);
    wc.lpszClassName = kWndClass;
    RegisterClassA(&wc);

    jclass cb = (*env)->FindClass(env, "com/daddyzilla/rig/RigCallbacks");
    g_cbClass = (jclass)(*env)->NewGlobalRef(env, cb);
    g_onKey    = (*env)->GetMethodID(env, g_cbClass, "onKey",   "(IIIJ)V");
    g_onMouse  = (*env)->GetMethodID(env, g_cbClass, "onMouse", "(IIIIIIJ)V");
    g_onResize = (*env)->GetMethodID(env, g_cbClass, "onResize","(II)V");
}
JNIEXPORT void JNICALL Java_com_daddyzilla_rig_Rig_shutdown(JNIEnv* env, jclass cls){
    if (g_cbClass){ (*env)->DeleteGlobalRef(env, g_cbClass); g_cbClass = NULL; }
}

JNIEXPORT jlong JNICALL Java_com_daddyzilla_rig_RigWindow_create
  (JNIEnv* env, jclass cls, jstring jtitle, jint w, jint h, jboolean resizable, jboolean visible)
{
    const char* title = (*env)->GetStringUTFChars(env, jtitle, NULL);
    DWORD style = WS_OVERLAPPEDWINDOW;
    if (!resizable) style &= ~WS_THICKFRAME;

    HWND hwnd = CreateWindowExA(0, kWndClass, title, style,
        CW_USEDEFAULT, CW_USEDEFAULT, w, h, NULL, NULL, GetModuleHandleA(NULL), NULL);
    (*env)->ReleaseStringUTFChars(env, jtitle, title);

    WindowState* st = (WindowState*)calloc(1, sizeof(WindowState));
    SetWindowLongPtrA(hwnd, GWLP_USERDATA, (LONG_PTR)st);

    if (visible) ShowWindow(hwnd, SW_SHOW);
    return (jlong)(intptr_t)hwnd;
}

JNIEXPORT void JNICALL Java_com_daddyzilla_rig_RigWindow_destroy
  (JNIEnv* env, jclass cls, jlong hwndLong)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    WindowState* st = (WindowState*)GetWindowLongPtrA(hwnd, GWLP_USERDATA);
    if (st && st->cbGlobalRef) (*env)->DeleteGlobalRef(env, st->cbGlobalRef);
    free(st);
    DestroyWindow(hwnd);
}

JNIEXPORT void JNICALL Java_com_daddyzilla_rig_RigWindow_setTitle
  (JNIEnv* env, jclass cls, jlong hwndLong, jstring jtitle)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    const char* title = (*env)->GetStringUTFChars(env, jtitle, NULL);
    SetWindowTextA(hwnd, title);
    (*env)->ReleaseStringUTFChars(env, jtitle, title);
}
JNIEXPORT jint JNICALL Java_com_daddyzilla_rig_RigWindow_getWidth
  (JNIEnv* env, jclass cls, jlong hwndLong)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    RECT r; GetClientRect(hwnd, &r);
    return (jint)(r.right - r.left);
}
JNIEXPORT jint JNICALL Java_com_daddyzilla_rig_RigWindow_getHeight
  (JNIEnv* env, jclass cls, jlong hwndLong)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    RECT r; GetClientRect(hwnd, &r);
    return (jint)(r.bottom - r.top);
}
JNIEXPORT void JNICALL Java_com_daddyzilla_rig_RigWindow_setVisible
  (JNIEnv* env, jclass cls, jlong hwndLong, jboolean visible)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    ShowWindow(hwnd, visible ? SW_SHOW : SW_HIDE);
}
JNIEXPORT void JNICALL Java_com_daddyzilla_rig_RigWindow_focus
  (JNIEnv* env, jclass cls, jlong hwndLong)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    SetForegroundWindow(hwnd);
    SetFocus(hwnd);
}
JNIEXPORT void JNICALL Java_com_daddyzilla_rig_RigWindow_registerCallbacks
  (JNIEnv* env, jclass cls, jlong hwndLong, jobject cb)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    WindowState* st = (WindowState*)GetWindowLongPtrA(hwnd, GWLP_USERDATA);
    if (st->cbGlobalRef) (*env)->DeleteGlobalRef(env, st->cbGlobalRef);
    st->cbGlobalRef = (*env)->NewGlobalRef(env, cb);
}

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
