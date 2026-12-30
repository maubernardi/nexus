"""Prova di reCAPTCHA con un Keycloak vero (US-1316), per la CI.

Fa da Google (verifica finta, solo libreria standard), da server di posta e da utente. Il segno dice al Google finto
cosa rispondere: «punteggio-<p>-<azione>» dà il punteggio p per l'azione; «muto-<azione>» non risponde in tempo.
Prova gli scenari della spec login-page (US-1316):
  pagina con lo script di Google, da www.recaptcha.net e ammesso dalla CSP (US-1318), e lo spazio per il suo simbolo;
  0,9 entra; 0,1 rifiutato con lo username già scritto; segno mancante rifiutato; segno di un'altra azione rifiutato;
  Google muto, si entra; 6 rifiuti non bloccano l'utente, mentre 5 password sbagliate sì; il rifiuto è nel
  registro degli accessi con lo username e l'utente;
  «Password dimenticata» con 0,1 senza email e con 0,9 con l'email; il realm master senza controllo né chiamate a
  Google.

Uso: NEXUS_E2E_ADMIN_PASSWORD=<password dell'admin di master> python3 -I keycloak-recaptcha-e2e.py <url keycloak>
     [soglia-0.6]
Con «soglia-0.6» prova solo la soglia cambiata sul server (Keycloak con NEXUS_RECAPTCHA_THRESHOLD=0,6).
Keycloak deve verificare i segni su http://<questo host>:8098/siteverify con la chiave segreta «segreta-e2e» e
mandare la posta a questo host sulla porta 2526; il realm nexus deve avere il blocco dopo 5 tentativi.
"""

import email
import email.policy
import html
import json
import os
import re
import socketserver
import sys
import threading
import time
import urllib.error
import urllib.parse
import urllib.request
from http.cookiejar import CookieJar, DefaultCookiePolicy
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

GOOGLE_PORT = 8098
SMTP_PORT = 2526
SECRET = "segreta-e2e"
SITE_KEY = "sito-e2e"
REJECTED = "Non siamo riusciti a verificare che sei una persona."
BODY_CLASS = "nexus-recaptcha"  # fa posto al simbolo di Google

# utenti del realm di sviluppo, tutti con la password «password»
USER, BLOCKED_USER, RESET_USER, PASSWORD = "tutor1", "tutor2", "operatore.cc", "password"

VERIFICATIONS: list[dict[str, str]] = []
MESSAGES: list[email.message.EmailMessage] = []


class FakeGoogle(BaseHTTPRequestHandler):
    """POST /siteverify come Google: risponde secondo il segno."""

    def do_POST(self) -> None:  # noqa: N802 (API di http.server)
        length = int(self.headers.get("Content-Length", 0))
        fields = {k: v[0] for k, v in urllib.parse.parse_qs(self.rfile.read(length).decode()).items()}
        VERIFICATIONS.append(fields)
        token = fields.get("response", "")
        if fields.get("secret") != SECRET:
            answer = {"success": False, "error-codes": ["invalid-input-secret"]}
        elif match := re.fullmatch(r"punteggio-([0-9.]+)-(\w+)", token):
            answer = {"success": True, "score": float(match.group(1)), "action": match.group(2),
                      "hostname": "localhost", "challenge_ts": "2026-12-27T10:00:00Z"}
        elif token.startswith("muto-"):
            time.sleep(5)  # oltre i 3 secondi di Keycloak
            answer = {"success": False, "error-codes": ["timeout"]}
        else:
            answer = {"success": False, "error-codes": ["invalid-input-response"]}
        body = json.dumps(answer).encode()
        try:
            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)
        except (BrokenPipeError, ConnectionResetError):
            pass  # Keycloak ha già smesso di aspettare

    def log_message(self, *args) -> None:  # noqa: D102 (niente righe per ogni richiesta)
        pass


class SmtpSink(socketserver.StreamRequestHandler):
    """SMTP quanto basta per Keycloak (EHLO, MAIL, RCPT, DATA, QUIT), senza TLS né autenticazione."""

    def reply(self, line: str) -> None:
        self.wfile.write((line + "\r\n").encode())

    def handle(self) -> None:
        self.reply("220 sink")
        while line := self.rfile.readline():
            command = line.decode(errors="replace").strip().upper()
            if command.startswith(("EHLO", "HELO")):
                self.reply("250 sink")
            elif command == "DATA":
                self.reply("354 fine con .")
                lines = []
                while (data := self.rfile.readline()) not in (b".\r\n", b".\n", b""):
                    lines.append(data[1:] if data.startswith(b"..") else data)
                MESSAGES.append(email.message_from_bytes(b"".join(lines), policy=email.policy.default))
                self.reply("250 ok")
            elif command == "QUIT":
                self.reply("221 ciao")
                return
            else:
                self.reply("250 ok")


def has_body_class(page: str) -> bool:
    return re.search(rf'<body[^>]*class="[^"]*\b{BODY_CLASS}\b', page) is not None


def fail(message: str, page: str = "") -> None:
    sys.exit(message + ("\n" + page[:3000] if page else ""))


class Browser:
    """Un browser senza JavaScript: il segno lo scrive la prova, come farebbe nexus-recaptcha.js."""

    def __init__(self, base: str) -> None:
        class LocalhostPolicy(DefaultCookiePolicy):
            def return_ok_secure(self, cookie, request):  # noqa: D102 (cookie Secure anche su http://localhost)
                return True

        class StopAtApp(urllib.request.HTTPRedirectHandler):
            """Si ferma al ritorno alla PWA (o alla console), che nella CI non c'è: lì c'è il codice dell'accesso."""

            def redirect_request(self, req, fp, code, msg, headers, newurl):  # noqa: N802 (API di urllib)
                if "code=" in newurl and "/login-actions/" not in newurl:
                    raise LoggedIn(newurl)
                return super().redirect_request(req, fp, code, msg, headers, newurl)

        self.base = base
        self.jar = CookieJar(policy=LocalhostPolicy())
        self.opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.jar), StopAtApp())

    def get(self, url: str) -> str:
        with self.opener.open(urllib.parse.urljoin(self.base, url)) as response:
            return response.read().decode()

    def submit(self, page: str, fields: dict[str, str]) -> str:
        """Invia il primo modulo della pagina; restituisce la pagina, o solleva LoggedIn se l'accesso riesce."""
        match = re.search(r'<form[^>]*action="([^"]+)"', page)
        if not match:
            fail("Nessun modulo nella pagina:", page)
        data = urllib.parse.urlencode(fields).encode()
        try:
            with self.opener.open(urllib.parse.urljoin(self.base, html.unescape(match.group(1))), data) as response:
                return response.read().decode()
        except urllib.error.HTTPError as error:
            return error.read().decode()


class LoggedIn(Exception):
    """L'accesso è riuscito: Keycloak rimanda all'applicazione con il codice."""


def login_url(realm: str = "nexus", base: str = "") -> str:
    if realm == "master":
        console = urllib.parse.quote(f"{base}/admin/master/console/", safe="")
        return ("/realms/master/protocol/openid-connect/auth?client_id=security-admin-console"
                f"&redirect_uri={console}&response_type=code&scope=openid"
                "&code_challenge=E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM&code_challenge_method=S256")
    return ("/realms/nexus/protocol/openid-connect/auth?client_id=nexus-frontend"
            "&redirect_uri=http%3A%2F%2Flocalhost%3A5173%2F&response_type=code&scope=openid"
            "&code_challenge=E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM&code_challenge_method=S256")


def attempt(base: str, username: str, password: str, token: str | None, realm: str = "nexus") -> tuple[bool, str]:
    """Un accesso da zero: (riuscito, pagina dopo l'invio)."""
    browser = Browser(base)
    page = browser.get(login_url(realm, base))
    fields = {"username": username, "password": password, "credentialId": ""}
    if token is not None:
        fields["g-recaptcha-response"] = token
    try:
        return False, browser.submit(page, fields)
    except LoggedIn:
        return True, ""


def rejected(page: str) -> bool:
    return REJECTED in html.unescape(page)


def admin_token(base: str, admin_password: str) -> str:
    data = urllib.parse.urlencode({"grant_type": "password", "client_id": "admin-cli", "username": "admin",
                                   "password": admin_password}).encode()
    with urllib.request.urlopen(f"{base}/realms/master/protocol/openid-connect/token", data) as response:
        return json.load(response)["access_token"]


def admin_get(base: str, token: str, path: str):
    request = urllib.request.Request(f"{base}/admin/realms{path}", headers={"Authorization": f"Bearer {token}"})
    with urllib.request.urlopen(request) as response:
        return json.load(response)


def threshold_changed(base: str) -> None:
    """Keycloak riavviato con NEXUS_RECAPTCHA_THRESHOLD=0,6: 0,5 rifiutato, 0,7 passa."""
    ok, page = attempt(base, USER, PASSWORD, "punteggio-0.5-login")
    if ok or not rejected(page):
        fail("Con la soglia 0,6 il punteggio 0,5 non è rifiutato:", page)
    if not attempt(base, USER, PASSWORD, "punteggio-0.7-login")[0]:
        fail("Con la soglia 0,6 il punteggio 0,7 non passa")
    print("Soglia cambiata sul server (0,6): 0,5 rifiutato, 0,7 passa")


def main() -> None:
    base = sys.argv[1]
    admin_password = os.environ["NEXUS_E2E_ADMIN_PASSWORD"]
    google = ThreadingHTTPServer(("0.0.0.0", GOOGLE_PORT), FakeGoogle)
    threading.Thread(target=google.serve_forever, daemon=True).start()
    if sys.argv[2:] == ["soglia-0.6"]:
        threshold_changed(base)
        return
    # la porta si riusa subito, anche se la prova precedente l'ha appena lasciata
    socketserver.ThreadingTCPServer.allow_reuse_address = True
    smtp = socketserver.ThreadingTCPServer(("0.0.0.0", SMTP_PORT), SmtpSink)
    smtp.daemon_threads = True
    threading.Thread(target=smtp.serve_forever, daemon=True).start()

    # 1. la pagina carica lo script di Google con la chiave del sito e mostra l'avviso
    page = Browser(base).get(login_url())
    #    da www.recaptcha.net e niente da google.com (US-1318); la CSP ammette il riquadro dallo stesso indirizzo
    if f"https://www.recaptcha.net/recaptcha/api.js?render={SITE_KEY}&amp;hl=it" not in page:
        fail("La pagina di accesso non carica lo script di Google con la chiave del sito:", page)
    if "google.com" in page:
        fail("La pagina di accesso usa ancora google.com:", page)
    with urllib.request.urlopen(base + login_url()) as response:
        policy = response.headers.get("Content-Security-Policy", "")
    if "https://www.recaptcha.net" not in policy.partition("frame-src")[2].partition(";")[0].split():
        fail(f"La Content-Security-Policy non ammette il riquadro da www.recaptcha.net: {policy}")
    for expected in ("/js/nexus-recaptcha.js", f'data-site-key="{SITE_KEY}"', 'data-action="login"'):
        if expected not in page:
            fail(f"Manca «{expected}» nella pagina di accesso:", page)
    if not has_body_class(page):
        fail(f"La pagina di accesso non ha la classe {BODY_CLASS}:", page)
    print("1. Pagina di accesso con lo script di Google, l'azione login e lo spazio per il simbolo")

    # 2. punteggio alto: si entra, e Keycloak ha usato la chiave segreta
    ok, page = attempt(base, USER, PASSWORD, "punteggio-0.9-login")
    if not ok:
        fail("Con il punteggio 0,9 e la password giusta l'accesso non riesce:", page)
    if VERIFICATIONS[-1] != {"secret": SECRET, "response": "punteggio-0.9-login"}:
        fail(f"Verifica mandata a Google: {VERIFICATIONS[-1]}")
    print("2. Punteggio 0,9: si entra")

    # 3. punteggio sotto la soglia, con la password giusta: rifiutato, username già scritto, password no
    ok, page = attempt(base, USER, PASSWORD, "punteggio-0.1-login")
    if ok or not rejected(page):
        fail("Con il punteggio 0,1 l'accesso non è rifiutato con il messaggio:", page)
    if not re.search(rf'name="username"[^>]*value="{re.escape(USER)}"|value="{re.escape(USER)}"[^>]*name="username"',
                     page):
        fail("Dopo il rifiuto lo username non è già scritto:", page)
    if re.search(r'name="password"[^>]*value="[^"]+"', page):
        fail("Dopo il rifiuto la password è rimasta nella pagina:", page)
    print("3. Punteggio 0,1: rifiutato con il messaggio, lo username resta, la password no")

    # 4. soglia 0,4: 0,4 passa, 0,3 no
    if not attempt(base, USER, PASSWORD, "punteggio-0.4-login")[0]:
        fail("Il punteggio 0,4, uguale alla soglia, non passa")
    if attempt(base, USER, PASSWORD, "punteggio-0.3-login")[0]:
        fail("Il punteggio 0,3, sotto la soglia, passa")
    print("4. Soglia 0,4: 0,4 passa, 0,3 no")

    # 5. segno mancante o di un'altra azione: rifiutato, il primo senza chiamare Google
    calls = len(VERIFICATIONS)
    ok, page = attempt(base, USER, PASSWORD, None)
    if ok or not rejected(page):
        fail("Senza il segno di Google l'accesso non è rifiutato:", page)
    if len(VERIFICATIONS) != calls:
        fail("Senza il segno Keycloak ha chiamato Google")
    ok, page = attempt(base, USER, PASSWORD, "punteggio-0.9-reset_password")
    if ok or not rejected(page):
        fail("Il segno di «Password dimenticata» vale anche per l'accesso:", page)
    print("5. Segno mancante o di un'altra azione: rifiutato")

    # 6. Google muto: dopo 3 secondi si entra lo stesso
    start = time.monotonic()
    ok, page = attempt(base, USER, PASSWORD, "muto-login")
    if not ok:
        fail("Con Google muto l'accesso non riesce:", page)
    print(f"6. Google muto: si entra dopo {time.monotonic() - start:.1f} secondi")

    # 7. 6 rifiuti del controllo non bloccano l'utente; 5 password sbagliate invece sì (il blocco è attivo)
    for _ in range(6):
        if attempt(base, USER, "sbagliata", "punteggio-0.1-login")[0]:
            fail("Un tentativo con il punteggio 0,1 è riuscito")
    if not attempt(base, USER, PASSWORD, "punteggio-0.9-login")[0]:
        fail("Dopo 6 rifiuti del controllo l'utente non entra più: i rifiuti hanno contato per il blocco")
    for _ in range(5):
        attempt(base, BLOCKED_USER, "sbagliata", "punteggio-0.9-login")
    if attempt(base, BLOCKED_USER, PASSWORD, "punteggio-0.9-login")[0]:
        fail("Dopo 5 password sbagliate l'utente entra ancora: il blocco del realm non è attivo")
    print("7. 6 rifiuti del controllo non bloccano l'utente; 5 password sbagliate sì")

    # 8. il rifiuto nel registro degli accessi: LOGIN_ERROR recaptcha_rejected con lo username e l'utente
    token = admin_token(base, admin_password)
    user_id = admin_get(base, token, f"/nexus/users?username={USER}&exact=true")[0]["id"]
    events = admin_get(base, token, "/nexus/events?type=LOGIN_ERROR&max=100")
    found = [e for e in events if e.get("error") == "recaptcha_rejected"]
    if not found:
        fail("Nessun evento LOGIN_ERROR recaptcha_rejected: " + json.dumps(events[:5]))
    if not any(e.get("userId") == user_id and e.get("details", {}).get("username") == USER for e in found):
        fail("Il rifiuto non porta lo username e l'utente: " + json.dumps(found[:3]))
    print(f"8. Registro degli accessi: {len(found)} rifiuti recaptcha_rejected con lo username e l'utente")

    # 9. «Password dimenticata»: 0,1 rifiutato senza email, 0,9 con l'email
    browser = Browser(base)
    login = browser.get(login_url())
    link = re.search(r'href="([^"]*login-actions/reset-credentials[^"]*)"', login)
    if not link:
        fail("Manca «Password dimenticata?» nella pagina di accesso", login)
    reset = browser.get(html.unescape(link.group(1)))
    if "https://www.recaptcha.net/recaptcha/api.js" not in reset or "google.com" in reset:
        fail("«Password dimenticata» non carica reCAPTCHA solo da www.recaptcha.net:", reset)
    if 'data-action="reset_password"' not in reset or not has_body_class(reset):
        fail("La pagina «Password dimenticata» non ha lo script con l'azione reset_password e la classe:", reset)
    page = browser.submit(reset, {"username": RESET_USER, "g-recaptcha-response": "punteggio-0.1-reset_password"})
    if not rejected(page):
        fail("«Password dimenticata» con il punteggio 0,1 non è rifiutata:", page)
    time.sleep(5)
    if MESSAGES:
        fail("«Password dimenticata» rifiutata ha mandato un'email: " + str(MESSAGES[0]["Subject"]))
    browser.submit(page, {"username": RESET_USER, "g-recaptcha-response": "punteggio-0.9-reset_password"})
    deadline = time.time() + 30
    while not MESSAGES and time.time() < deadline:
        time.sleep(0.5)
    if not MESSAGES:
        fail("«Password dimenticata» con il punteggio 0,9 non manda l'email")
    print(f"9. «Password dimenticata»: 0,1 rifiutata senza email, 0,9 con l'email «{MESSAGES[0]['Subject']}»")

    # 10. il realm master (console di amministrazione) non ha il controllo e non chiama Google
    calls = len(VERIFICATIONS)
    page = Browser(base).get(login_url("master", base))
    if "recaptcha" in page.lower():
        fail("La pagina di accesso della console carica reCAPTCHA:", page)
    if not attempt(base, "admin", admin_password, None, realm="master")[0]:
        fail("L'amministratore non entra nella console senza il segno")
    if len(VERIFICATIONS) != calls:
        fail("L'accesso alla console ha chiamato Google")
    print("10. Console di amministrazione: nessun controllo, nessuna chiamata a Google")

    print("reCAPTCHA sulla pagina di accesso e su «Password dimenticata»: OK")


if __name__ == "__main__":
    main()
