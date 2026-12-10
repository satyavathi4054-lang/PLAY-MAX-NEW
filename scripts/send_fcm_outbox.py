import json
import os
import sys
import requests
from google.oauth2 import service_account
from google.auth.transport.requests import Request

PROJECT_ID = "play-max-admin"
SCOPES = ["https://www.googleapis.com/auth/cloud-platform"]

def main():
    raw = os.environ.get("FIREBASE_SERVICE_ACCOUNT_JSON", "")
    if not raw:
        raise RuntimeError("Missing GitHub secret FIREBASE_SERVICE_ACCOUNT_JSON")
    info = json.loads(raw)
    if info.get("project_id") != PROJECT_ID:
        raise RuntimeError(
            f"Service account project_id {info.get('project_id')!r} does not match {PROJECT_ID!r}"
        )

    credentials = service_account.Credentials.from_service_account_info(info, scopes=SCOPES)
    credentials.refresh(Request())
    headers = {
        "Authorization": f"Bearer {credentials.token}",
        "Content-Type": "application/json"
    }
    base = f"https://firestore.googleapis.com/v1/projects/{PROJECT_ID}/databases/(default)/documents"
    query = {
        "structuredQuery": {
            "from": [{"collectionId": "notification_outbox"}],
            "where": {"fieldFilter": {
                "field": {"fieldPath": "status"},
                "op": "EQUAL",
                "value": {"stringValue": "PENDING"}
            }},
            "limit": 100
        }
    }
    response = requests.post(base + ":runQuery", headers=headers, json=query, timeout=30)
    response.raise_for_status()
    rows = response.json()
    sent = failed = 0

    for row in rows:
        doc = row.get("document")
        if not doc:
            continue
        name = doc["name"]
        fields = doc.get("fields", {})

        def value(key):
            return fields.get(key, {}).get("stringValue") or ""

        title, body = value("title"), value("body")
        deep_link = value("deepLink") or "playmax://new-hot"
        if not title or not body:
            print(f"Skipping notification with missing title/body: {name}", file=sys.stderr)
            continue

        doc_url = "https://firestore.googleapis.com/v1/" + name
        # Claim before sending so overlapping scheduled runs do not process the same event.
        patch = requests.patch(
            doc_url + "?updateMask.fieldPaths=status",
            headers=headers,
            json={"fields": {"status": {"stringValue": "PROCESSING"}}},
            timeout=30
        )
        patch.raise_for_status()

        message = {
            "message": {
                "topic": "playmax_all",
                "data": {"title": title, "body": body, "deepLink": deep_link}
            }
        }
        try:
            send = requests.post(
                f"https://fcm.googleapis.com/v1/projects/{PROJECT_ID}/messages:send",
                headers=headers,
                json=message,
                timeout=30
            )
            send.raise_for_status()
            status = "SENT"
            sent += 1
        except Exception as exc:
            status = "FAILED"
            failed += 1
            print(f"FCM send failed for {name}: {exc}", file=sys.stderr)

        finish = requests.patch(
            doc_url + "?updateMask.fieldPaths=status",
            headers=headers,
            json={"fields": {"status": {"stringValue": status}}},
            timeout=30
        )
        finish.raise_for_status()

    print(f"Notification events processed: sent={sent}, failed={failed}")

if __name__ == "__main__":
    main()
