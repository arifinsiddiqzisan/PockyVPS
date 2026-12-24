/*
 * PockyVPS Python launcher.
 *
 * The official CPython Android package ships libpython but no python
 * executable. This tiny program is that executable: it is packaged in
 * the APK as libpocky_python.so so Android extracts it into the native
 * library directory, the one location an app may execute binaries from.
 * Each script runs as its own process through this launcher, with
 * PYTHONHOME, PYTHONPATH, and user env values set by the app.
 */
#define PY_SSIZE_T_CLEAN
#include <Python.h>

int main(int argc, char **argv) {
    return Py_BytesMain(argc, argv);
}
