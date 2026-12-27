// NEXUS (US-1316): reCAPTCHA invisibile sulla pagina di accesso e su «Password dimenticata».
// Il segno si chiede a Google al momento dell'invio, perché vale due minuti, e va nel campo g-recaptcha-response.
// Se lo script di Google non arriva, il modulo parte senza segno e Keycloak lo rifiuta con il messaggio (PO, 26/12).
(function () {
  'use strict';

  var script = document.currentScript;
  var siteKey = script && script.dataset.siteKey;
  var action = script && script.dataset.action;
  var WAIT_MS = 10000;

  function start() {
    var form = document.getElementById('kc-form-login') || document.getElementById('kc-reset-password-form');
    if (!form || !siteKey || !action) {
      return;
    }
    var sending = false;

    function send(token) {
      var field = form.querySelector('input[name="g-recaptcha-response"]');
      if (!field) {
        field = document.createElement('input');
        field.type = 'hidden';
        field.name = 'g-recaptcha-response';
        form.appendChild(field);
      }
      field.value = token || '';
      // submit() non rilancia l'evento «submit»: nessun giro doppio
      form.submit();
    }

    // aspetta lo script di Google, che si carica in parallelo, al massimo WAIT_MS
    function whenGoogleReady(callback, waited) {
      if (window.grecaptcha && typeof window.grecaptcha.ready === 'function') {
        window.grecaptcha.ready(callback);
      } else if (waited >= WAIT_MS) {
        send('');
      } else {
        window.setTimeout(function () {
          whenGoogleReady(callback, waited + 100);
        }, 100);
      }
    }

    form.addEventListener('submit', function (event) {
      if (sending) {
        event.preventDefault();
        return;
      }
      event.preventDefault();
      sending = true;
      var done = false;
      function once(token) {
        if (!done) {
          done = true;
          send(token);
        }
      }
      window.setTimeout(function () {
        once('');
      }, WAIT_MS);
      whenGoogleReady(function () {
        window.grecaptcha.execute(siteKey, { action: action }).then(once, function () {
          once('');
        });
      }, 0);
    });
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', start);
  } else {
    start();
  }
})();
