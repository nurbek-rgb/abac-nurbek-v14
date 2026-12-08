"""Capture browser-rendered REAL execution logs. No application UI is simulated.

Optional documentation tool: pip install playwright; python -m playwright install chromium.
Usage: python scripts/capture-screenshots.py
Input logs must first be refreshed from actual Java/Maven runs.
"""
from pathlib import Path
import html
import os
from playwright.sync_api import sync_playwright

ROOT = Path(__file__).resolve().parents[1]
LOGS = ROOT / 'docs/verification/current'
OUT = ROOT / 'docs/screenshots'
OUT.mkdir(parents=True, exist_ok=True)
CASES = [
    ('main-demo', '01 / POLICY ENGINE', 'java -jar target/abac-policy-engine-1.1.0-all.jar'),
    ('hospital-demo', '02 / HOSPITAL AUDIT', 'sh run.sh --hospital'),
    ('maven-verify', '03 / JUNIT VERIFICATION', 'mvn -B -ntp clean verify'),
]
with sync_playwright() as p:
    browser = p.chromium.launch(executable_path=os.environ.get('ABAC_CHROMIUM'), args=['--no-sandbox'])
    page = browser.new_page(viewport={'width': 1500, 'height': 1100}, device_scale_factor=1)
    for stem, title, command in CASES:
        log = (LOGS / (stem + '.txt')).read_text(encoding='utf-8')
        if stem == 'maven-verify':
            # Only actual summary lines; full unedited log is next to the screenshot source.
            log = '\n'.join(line for line in log.splitlines() if any(
                marker in line for marker in ['Tests run:', 'BUILD SUCCESS', 'Total time:', 'Finished at:']))
        document = '''<!doctype html><meta charset="utf-8"><style>
        *{box-sizing:border-box}body{margin:0;padding:42px;background:#e8edf3;color:#102238;font:18px Arial,sans-serif}
        .label{font-size:14px;letter-spacing:3px;color:#49637b;font-weight:bold}
        h1{font-size:32px;margin:10px 0 25px}section{border-radius:14px;overflow:hidden;background:#101c2c;box-shadow:0 15px 40px #10223818}
        header{padding:20px 28px;background:#1c2c40;color:#91dcc5;font:17px monospace}
        pre{margin:0;padding:28px;color:#e5edf6;font:17px/1.6 'DejaVu Sans Mono',monospace;white-space:pre-wrap;overflow-wrap:anywhere}
        footer{margin-top:20px;font-size:15px;color:#49637b}
        </style><div class="label">ABAC · JAVA 17 · VARIANT 14</div><h1>''' + html.escape(title) + '''</h1>
        <section><header>$ ''' + html.escape(command) + '</header><pre>' + html.escape(log.rstrip()) + '''</pre></section>
        <footer>Нақты орындалу журналының көрінісі · толық мәтін: docs/verification/current/''' + stem + '.txt</footer>'
        page.set_content(document)
        page.screenshot(path=str(OUT / (stem + '.png')), full_page=True)
    browser.close()
print('Captured three screenshots from execution logs')
