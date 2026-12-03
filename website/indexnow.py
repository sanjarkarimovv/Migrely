"""Tells Bing and the other IndexNow search engines which pages changed (BRD D199).

Run it once after a deploy, never before: the engines fetch the key file and the pages from the live site.

    python3 website/indexnow.py            # prints what it would send
    python3 website/indexnow.py --send     # posts the sitemap's URLs to https://api.indexnow.org/indexnow

It sends only the site's own public URLs and the key, which is published at https://migrely.health/<key>.txt. The key
file is the only .txt named by 32 hex digits in website/public. Posting is the owner's step (HANDBOOK section 5).
"""
import json
import re
import sys
import urllib.request
from pathlib import Path

PUBLIC = Path(__file__).resolve().parent / 'public'
HOST = 'migrely.health'
ENDPOINT = 'https://api.indexnow.org/indexnow'


def payload():
    keys = [path for path in PUBLIC.glob('*.txt') if re.fullmatch(r'[0-9a-f]{32}', path.stem)]
    if len(keys) != 1:
        raise SystemExit(f'Expected one 32-hex key file in {PUBLIC}, found {len(keys)}.')
    key = keys[0].stem
    if keys[0].read_text().strip() != key:
        raise SystemExit(f'{keys[0].name} must contain exactly its own name, the key.')
    urls = re.findall(r'<loc>([^<]+)</loc>', (PUBLIC / 'sitemap.xml').read_text())
    if not urls or any(not url.startswith(f'https://{HOST}/') for url in urls):
        raise SystemExit('The sitemap is empty or lists a URL outside the site.')
    return {'host': HOST, 'key': key, 'keyLocation': f'https://{HOST}/{key}.txt', 'urlList': urls}


def main():
    data = payload()
    print(f'{len(data["urlList"])} URLs, key {data["key"]}')
    if '--send' not in sys.argv:
        print('Dry run. Add --send after the deploy to post them.')
        return
    request = urllib.request.Request(ENDPOINT, json.dumps(data).encode(),
                                     {'Content-Type': 'application/json; charset=utf-8'})
    with urllib.request.urlopen(request, timeout=30) as response:
        print('IndexNow answered', response.status)  # 200 or 202 means accepted


if __name__ == '__main__':
    main()
