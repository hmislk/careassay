"""Checks login and user pages on a running server. Use an EMPTY test database only: it makes users.

    python tools/smoke_test.py http://127.0.0.1:9080/careassay
"""
import html
import http.cookiejar
import re
import secrets
import sys
import urllib.parse
import urllib.request

BASE = sys.argv[1].rstrip('/')
passed = 0


def check(ok, text):
    global passed
    if not ok:
        sys.exit('FAILED: ' + text)
    passed += 1
    print('ok  ' + text)


class Browser:
    def __init__(self):
        self.jar = http.cookiejar.CookieJar()
        self.open = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.jar)).open
        self.page = self.url = ''

    def get(self, path, data=None, headers=None):
        rq = urllib.request.Request(BASE + path, headers=headers or {},
                                    data=urllib.parse.urlencode(data, doseq=True).encode() if data else None)
        with self.open(rq, timeout=30) as rs:
            self.page, self.url = rs.read().decode(), rs.url
        return self.page

    def send(self, path, form, button, **values):
        """Sends a form of the current page, as the button does without JavaScript."""
        state = html.unescape(re.search(r'name="javax\.faces\.ViewState"[^>]*?value="([^"]*)"', self.page)[1])
        data = {form: form, 'javax.faces.ViewState': state, f'{form}:{button}': ''}
        data.update({f'{form}:{k}': v for k, v in values.items()})
        return self.get(path, data)

    def session(self):
        return next((c.value for c in self.jar if c.name == 'JSESSIONID'), None)

    def login(self, name, password):
        self.get('/login.xhtml')
        self.send('/login.xhtml', 'login', 'enter', username=name, password=password)
        return '/app/' in self.url


admin_pw, temp_pw, ann_pw = (secrets.token_urlsafe(12) for _ in range(3))

guest = Browser()
for page in ('index', 'users', 'password'):
    guest.get(f'/app/{page}.xhtml')
    check(guest.url.split(';')[0].endswith('/login.xhtml'), f'a guest cannot open {page}')
check('/redirect' in guest.get('/app/users.xhtml', headers={'Faces-Request': 'partial/ajax'}) or 'redirect url' in guest.page,
      'a background request without login goes to the login page')

admin = Browser()
admin.get('/setup.xhtml')
check('setup:save' in admin.page, 'the first administrator page opens on an empty database')
admin.send('/setup.xhtml', 'setup', 'save', username='boss', fullName='Boss', newPassword=admin_pw, repeated='different-one')
check('not the same' in admin.page, 'different passwords are refused')
admin.send('/setup.xhtml', 'setup', 'save', username='boss', fullName='Boss <b>x</b>', newPassword=admin_pw, repeated=admin_pw)
check('setup:save' not in guest.get('/setup.xhtml'), 'the first administrator page is closed after use')

check(not admin.login('boss', 'wrong-password'), 'a wrong password is refused')
before = admin.session()
check(admin.login('boss', admin_pw), 'the administrator logs in')
check(before != admin.session(), 'the session number changes at login')
check('Boss &lt;b&gt;' in admin.page, 'text from users is shown as text, not as HTML')

admin.get('/app/users.xhtml')
check('users:save' in admin.page, 'the administrator opens the users page')
admin.send('/app/users.xhtml', 'users', 'save', username='ann', fullName='Ann', password=temp_pw, roles=['ANALYST'])
check('Saved' in admin.page and '>ann<' in admin.page, 'the administrator makes an analyst')

ann = Browser()
check(ann.login('ann', temp_pw) and '/app/password.xhtml' in ann.url, 'a temporary password must be changed first')
ann.get('/app/users.xhtml')
check('/app/password.xhtml' in ann.url, 'other pages stay closed before the change')
ann.send('/app/password.xhtml', 'change', 'save', password=temp_pw, newPassword=ann_pw, repeated=ann_pw)
check('/app/index.xhtml' in ann.url, 'the analyst changes the password')
ann.get('/app/users.xhtml')
check('users:save' not in ann.page and '>boss<' not in ann.page, 'an analyst does not see the users')

for _ in range(5):
    Browser().login('ann', 'wrong-password')
check(not Browser().login('ann', ann_pw), 'five wrong passwords lock the account')
print(f'{passed} checks passed')
