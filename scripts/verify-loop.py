#!/usr/bin/env python3
"""Walk one LumenGear borrow-return loop against a running backend."""

import json
import subprocess
import sys
import urllib.error
import urllib.request
from datetime import datetime, timedelta

BASE = "http://127.0.0.1:8080/api"
PAYLOAD = "LUMENGEAR:GEAR:lg-seed-a7m4"


def request(method, path, body=None, token=None, raw=False):
    data = None if body is None else json.dumps(body).encode()
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    req = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req) as response:
            content = response.read()
            if raw:
                return response.status, content
            return response.status, json.loads(content.decode() or "null")
    except urllib.error.HTTPError as error:
        content = error.read().decode()
        try:
            parsed = json.loads(content)
        except json.JSONDecodeError:
            parsed = {"message": content}
        return error.code, parsed


def must(status, payload, expected=200):
    if status != expected:
        raise SystemExit(f"expected {expected}, got {status}: {payload}")
    return payload


def login(username, password):
    status, payload = request("POST", "/auth/login", {"username": username, "password": password})
    body = must(status, payload)
    print(f"login {username} -> {body['user']['role']} {body['user']['displayName']}")
    return body["token"], body["user"]


def main():
    borrower, borrower_user = login("borrower", "borrower123")
    staff, staff_user = login("staff", "staff123")
    admin, admin_user = login("admin", "admin123")
    assert {borrower_user["role"], staff_user["role"], admin_user["role"]} == {"BORROWER", "STAFF", "ADMIN"}

    status, payload = request("GET", "/users", token=borrower)
    if status != 403:
        raise SystemExit(f"borrower should not list users, got {status}")
    status, payload = request("POST", "/borrow-requests/1/approve", token=borrower)
    if status != 403:
        raise SystemExit(f"borrower should not approve, got {status}")

    status, gear_list = request("GET", "/gear", token=borrower)
    gear_list = must(status, gear_list)
    gear = next(item for item in gear_list if item["assetCode"] == "LG-CAM-001")
    if gear["status"] != "AVAILABLE":
        raise SystemExit(f"LG-CAM-001 is {gear['status']}, expected AVAILABLE. Free it or use a fresh database.")
    accessory_ids = {item["accessoryType"]: item for item in gear["accessories"]}
    for required in ("LENS", "BATTERY", "MEMORY_CARD"):
        if required not in accessory_ids:
            raise SystemExit(f"missing accessory {required}")

    checkout_at = (datetime.now() + timedelta(hours=1)).replace(microsecond=0).isoformat()
    return_at = (datetime.now() + timedelta(days=3)).replace(microsecond=0).isoformat()
    status, created = request(
        "POST",
        "/borrow-requests",
        {
            "gearItemId": gear["id"],
            "purpose": "毕业设计走查：外拍借用",
            "expectedCheckoutAt": checkout_at,
            "expectedReturnAt": return_at,
        },
        borrower,
    )
    created = must(status, created)
    request_id = created["id"]
    request_no = created["requestNo"]
    print(f"applied {request_no}")

    status, approved = request("POST", f"/borrow-requests/{request_id}/approve", token=staff)
    approved = must(status, approved)
    if approved["status"] != "APPROVED":
        raise SystemExit(approved)
    status, gear_after = request("GET", f"/gear/{gear['id']}", token=staff)
    gear_after = must(status, gear_after)
    if gear_after["status"] != "RESERVED":
        raise SystemExit(f"gear status after approve: {gear_after['status']}")
    print("approved, gear RESERVED")

    status, preview = request("POST", "/checkout/preview", {"payload": PAYLOAD}, staff)
    preview = must(status, preview)
    if preview["requestId"] != request_id:
        raise SystemExit(f"preview request mismatch: {preview}")
    checkout_body = {
        "payload": PAYLOAD,
        "requestId": request_id,
        "note": "走查领用",
        "accessories": [
            {"accessoryId": item["id"], "actualQuantity": item["expectedQuantity"]}
            for item in preview["gear"]["accessories"]
        ],
    }
    status, checked = request("POST", "/checkout", checkout_body, staff)
    checked = must(status, checked)
    if not checked["checkout"]["accessoryComplete"]:
        raise SystemExit("checkout accessory check should match")
    if checked["status"] != "CHECKED_OUT":
        raise SystemExit(checked["status"])
    print("checked out, accessories matched")

    update = subprocess.run(
        [
            "mysql",
            "-ulumengear",
            "-plumengear",
            "-h",
            "127.0.0.1",
            "lumengear",
            "-e",
            f"UPDATE checkout_records SET due_at = '2000-01-01 00:00:00' WHERE request_id = {request_id}",
        ],
        capture_output=True,
        text=True,
    )
    if update.returncode != 0:
        raise SystemExit(update.stderr)

    status, scan = request("POST", "/overdue-reminders/scan", token=staff)
    scan = must(status, scan)
    if scan["created"] < 1:
        raise SystemExit(f"overdue scan created nothing: {scan}")
    status, reminders = request("GET", "/overdue-reminders", token=borrower)
    reminders = must(status, reminders)
    mine = [item for item in reminders if item["requestId"] == request_id]
    if not mine or mine[0]["status"] != "OPEN":
        raise SystemExit(f"borrower reminder missing: {reminders}")
    status, acked = request("POST", f"/overdue-reminders/{mine[0]['id']}/acknowledge", token=borrower)
    acked = must(status, acked)
    if acked["status"] != "ACKNOWLEDGED":
        raise SystemExit(acked)
    print(f"overdue reminder created and acknowledged: {acked['message']}")

    status, return_preview = request("POST", "/returns/preview", {"payload": PAYLOAD}, staff)
    return_preview = must(status, return_preview)
    accessories = []
    for item in return_preview["gear"]["accessories"]:
        actual = 0 if item["accessoryType"] == "MEMORY_CARD" else item["expectedQuantity"]
        accessories.append({"accessoryId": item["id"], "actualQuantity": actual})
    status, returned = request(
        "POST",
        "/returns",
        {
            "payload": PAYLOAD,
            "requestId": request_id,
            "itemCondition": "DAMAGED",
            "damageSeverity": "MINOR",
            "damageDescription": "存储卡少交 2 张，机身有轻微划痕",
            "note": "走查归还",
            "accessories": accessories,
        },
        staff,
    )
    returned = must(status, returned)
    if returned["status"] != "RETURNED":
        raise SystemExit(returned["status"])
    if returned["returnRecord"]["accessoryComplete"]:
        raise SystemExit("return accessory check should record the missing card")
    if not returned["damages"]:
        raise SystemExit("damage record missing")
    status, gear_final = request("GET", f"/gear/{gear['id']}", token=admin)
    gear_final = must(status, gear_final)
    if gear_final["status"] != "DAMAGED":
        raise SystemExit(f"gear status after damaged return: {gear_final['status']}")
    print("returned with accessory mismatch and damage record, gear DAMAGED")

    status, stats = request("GET", "/stats/overview", token=admin)
    stats = must(status, stats)
    if stats["damageTotal"] < 1:
        raise SystemExit(stats)
    status, png = request("GET", f"/gear/{gear['id']}/qr.png", token=admin, raw=True)
    if status != 200 or not png.startswith(b"\x89PNG"):
        raise SystemExit("qr png missing")
    status, users = request("GET", "/users", token=admin)
    users = must(status, users)
    if {item["username"] for item in users} < {"admin", "staff", "borrower"}:
        raise SystemExit(users)
    print(f"admin stats damageTotal={stats['damageTotal']} gearTotal={stats['gearTotal']} qr ok users={len(users)}")
    print("PASS", request_no)


if __name__ == "__main__":
    main()
