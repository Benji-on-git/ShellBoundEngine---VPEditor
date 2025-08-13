#include <windows.h>
#include <jni.h>

// ARGB int[] -> blit to HWND client area using StretchDIBits (scaled)
JNIEXPORT void JNICALL
Java_com_daddyzilla_rig_Rig_present(JNIEnv* env, jclass cls,
                                    jlong hwndLong, jintArray jpixels, jint w, jint h)
{
    HWND hwnd = (HWND)(intptr_t)hwndLong;
    if (!hwnd || !jpixels || w <= 0 || h <= 0) return;

    jint* pixels = (*env)->GetIntArrayElements(env, jpixels, NULL);
    if (!pixels) return;

    HDC hdc = GetDC(hwnd);
    if (!hdc) { (*env)->ReleaseIntArrayElements(env, jpixels, pixels, 0); return; }

    BITMAPINFO bmi = {0};
    bmi.bmiHeader.biSize        = sizeof(BITMAPINFOHEADER);
    bmi.bmiHeader.biWidth       = w;
    bmi.bmiHeader.biHeight      = -h;        // top-down
    bmi.bmiHeader.biPlanes      = 1;
    bmi.bmiHeader.biBitCount    = 32;
    bmi.bmiHeader.biCompression = BI_RGB;

    RECT rc; GetClientRect(hwnd, &rc);
    int dstW = rc.right - rc.left;
    int dstH = rc.bottom - rc.top;

    StretchDIBits(hdc,
        0, 0, dstW, dstH,      // dest
        0, 0, w, h,            // src
        pixels, &bmi, DIB_RGB_COLORS, SRCCOPY);

    ReleaseDC(hwnd, hdc);
    (*env)->ReleaseIntArrayElements(env, jpixels, pixels, 0);
}
