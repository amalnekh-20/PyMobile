"""Exécuteur Python embarqué de PyMobile (Chaquopy).

- `run(code, max_seconds)` exécute le code de l'apprenant dans un namespace isolé ;
- `run_tests(code, tests_json, max_seconds)` exécute le code puis chaque assertion.

Les deux renvoient une chaîne JSON lue par ChaquopyPythonEngine (Kotlin).

Timeout à deux niveaux :
1. ici, un traceur `sys.settrace` lève PyMobileTimeoutError dès que le temps dépasse max_seconds ;
2. côté Kotlin, `withTimeoutOrNull` rend la main à l'UI quoi qu'il arrive.

Limite connue : `settrace` n'est appelé qu'entre deux lignes de code Python. Un appel C bloquant
(`time.sleep(60)`, `sum(range(10**12))`) ne peut pas être interrompu. Pour limiter la gêne, chaque
exécution tourne dans un thread Python dédié (le thread appelant rend la main après le délai) et
`time.sleep` est plafonné ; le bouton Exécuter est désactivé tant qu'un run est en cours.
"""
import builtins
import contextlib
import io
import json
import sys
import threading
import time
import traceback

MAX_OUTPUT_CHARS = 10_000
STUDENT_FILE = "<etudiant>"
TEST_FILE = "<test>"
ALLOWED_MODULES = {
    "math", "random", "string", "time", "datetime", "collections", "itertools", "functools",
    "re", "json", "statistics", "fractions", "decimal", "operator", "copy", "heapq", "bisect",
    "dataclasses", "typing", "enum", "abc",
}


class PyMobileTimeoutError(Exception):
    """Levée par le traceur quand le temps d'exécution dépasse la limite."""


class _LimitedOutput(io.StringIO):
    """Tampon de sortie tronqué à MAX_OUTPUT_CHARS."""

    def __init__(self):
        super().__init__()
        self.truncated = False

    def write(self, s):
        remaining = MAX_OUTPUT_CHARS - self.tell()
        if remaining <= 0:
            self.truncated = True
            return len(s)
        if len(s) > remaining:
            self.truncated = True
            super().write(s[:remaining])
        else:
            super().write(s)
        return len(s)


def _safe_import(name, globals=None, locals=None, fromlist=(), level=0):
    if name.split(".")[0] not in ALLOWED_MODULES:
        raise ImportError(f"Le module '{name}' n'est pas disponible dans PyMobile")
    module = __import__(name, globals, locals, fromlist, level)
    if name == "time":
        return _SafeTime(module)
    return module


class _SafeTime:
    """Module time dont sleep est plafonné (un sleep C n'est pas interruptible)."""

    def __init__(self, real):
        self._real = real

    def sleep(self, seconds):
        self._real.sleep(min(max(seconds, 0), 0.5))

    def __getattr__(self, item):
        return getattr(self._real, item)


def _blocked(name):
    def _f(*_args, **_kwargs):
        raise PermissionError(f"'{name}' est désactivé dans PyMobile")
    return _f


def _fake_input(prompt=""):
    print(prompt, end="")
    return ""


def _make_namespace():
    safe = dict(vars(builtins))
    for name in ("open", "exit", "quit", "help", "breakpoint", "eval", "exec", "compile"):
        safe[name] = _blocked(name)
    safe["__import__"] = _safe_import
    safe["input"] = _fake_input
    return {"__builtins__": safe, "__name__": "__main__"}


def _error_info(exc):
    """Renvoie (type, message, ligne) en ciblant la ligne du code de l'apprenant."""
    line = None
    if isinstance(exc, SyntaxError) and exc.filename == STUDENT_FILE:
        line = exc.lineno
    else:
        for frame, lineno in traceback.walk_tb(exc.__traceback__):
            if frame.f_code.co_filename == STUDENT_FILE:
                line = lineno
    message = exc.msg if isinstance(exc, SyntaxError) else str(exc)
    return type(exc).__name__, message, line


def _format_stderr(err_type, message, line):
    where = f" (line {line})" if line else ""
    return f"{err_type}: {message}{where}"


class _Watchdog:
    def __init__(self, max_seconds):
        self.deadline = time.monotonic() + max_seconds
        self.counter = 0

    def tracer(self, frame, event, arg):
        self.counter += 1
        if (self.counter & 63) == 0 and time.monotonic() > self.deadline:
            raise PyMobileTimeoutError()
        return self.tracer


def _execute(source, filename, namespace, watchdog, out):
    """Exécute `source` ; renvoie None ou (type, message, ligne, timeout)."""
    try:
        code_obj = compile(source, filename, "exec")
    except SyntaxError as exc:
        t, m, line = _error_info(exc)
        return t, m, line, False
    sys.settrace(watchdog.tracer)
    try:
        with contextlib.redirect_stdout(out), contextlib.redirect_stderr(out):
            exec(code_obj, namespace)
        return None
    except PyMobileTimeoutError:
        return "TimeoutError", "", None, True
    except RecursionError as exc:
        t, m, line = _error_info(exc)
        return t, m, line, False
    except BaseException as exc:  # noqa: B902 — on rapporte tout à l'apprenant
        t, m, line = _error_info(exc)
        return t, m, line, False
    finally:
        sys.settrace(None)


def _in_thread(target, max_seconds):
    """Lance `target` dans un thread dédié ; renvoie (résultat, terminé)."""
    box = {}

    def _runner():
        box["value"] = target()

    worker = threading.Thread(target=_runner, name="pymobile-run", daemon=True)
    worker.start()
    worker.join(max_seconds + 0.5)
    return box.get("value"), not worker.is_alive()


def run(code, max_seconds=3.0):
    max_seconds = float(max_seconds)
    out = _LimitedOutput()
    start = time.monotonic()

    def _job():
        return _execute(code, STUDENT_FILE, _make_namespace(), _Watchdog(max_seconds), out)

    error, finished = _in_thread(_job, max_seconds)
    elapsed = int((time.monotonic() - start) * 1000)
    timeout = not finished or (error is not None and error[3])
    result = {
        "stdout": out.getvalue() + ("\n… (sortie tronquée)" if out.truncated else ""),
        "stderr": "",
        "error_type": None,
        "error_line": None,
        "time_ms": elapsed,
        "timeout": timeout,
    }
    if timeout:
        result["error_type"] = "TimeoutError"
        result["stderr"] = f"TimeoutError: execution exceeded {max_seconds:g}s"
    elif error is not None:
        t, m, line, _ = error
        result.update(error_type=t, error_line=line, stderr=_format_stderr(t, m, line))
    return json.dumps(result)


def run_tests(code, tests_json, max_seconds=3.0):
    max_seconds = float(max_seconds)
    tests = json.loads(tests_json)
    out = _LimitedOutput()
    start = time.monotonic()

    def _job():
        watchdog = _Watchdog(max_seconds)
        namespace = _make_namespace()
        error = _execute(code, STUDENT_FILE, namespace, watchdog, out)
        outcomes = []
        for test in tests:
            if error is not None:
                outcomes.append({"id": test["id"], "passed": False, "message": "Le code n'a pas pu s'exécuter"})
                continue
            test_err = _execute(test["assertion_code"], TEST_FILE, namespace, watchdog, io.StringIO())
            if test_err is None:
                outcomes.append({"id": test["id"], "passed": True, "message": None})
            else:
                t, m, _, is_timeout = test_err
                if is_timeout:
                    message = "Temps dépassé"
                elif t == "AssertionError":
                    message = m or "Le résultat obtenu n'est pas celui attendu"
                else:
                    message = f"{t}: {m}"
                outcomes.append({"id": test["id"], "passed": False, "message": message})
        return error, outcomes

    value, finished = _in_thread(_job, max_seconds)
    elapsed = int((time.monotonic() - start) * 1000)
    error, outcomes = value if value else (None, [])
    timeout = not finished or (error is not None and error[3])
    if not finished:
        outcomes = [{"id": t["id"], "passed": False, "message": "Temps dépassé"} for t in tests]
    result = {
        "stdout": out.getvalue() + ("\n… (sortie tronquée)" if out.truncated else ""),
        "stderr": "",
        "error_type": None,
        "error_line": None,
        "time_ms": elapsed,
        "timeout": timeout,
        "tests": outcomes,
    }
    if timeout:
        result["error_type"] = "TimeoutError"
        result["stderr"] = f"TimeoutError: execution exceeded {max_seconds:g}s"
    elif error is not None:
        t, m, line, _ = error
        result.update(error_type=t, error_line=line, stderr=_format_stderr(t, m, line))
    return json.dumps(result)


def warm_up():
    """Préchauffe l'interpréteur au démarrage de l'app."""
    return run("x = 1", 1.0)
