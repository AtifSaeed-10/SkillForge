from sqlalchemy import text


def put(client, user, node_id, status):
    return client.put(f"/users/me/nodes/{node_id}/progress", json={"status": status}, headers=user["headers"])


def enroll(client, user, roadmap_id=1):
    assert client.post(f"/roadmaps/{roadmap_id}/enroll", headers=user["headers"]).status_code == 201


def test_progress_requires_auth_and_enrollment(client, alice):
    assert client.put("/users/me/nodes/2/progress", json={"status": "started"}).status_code == 401
    assert put(client, alice, 2, "started").status_code == 403          # not enrolled
    assert client.get("/users/me/nodes/2/progress", headers=alice["headers"]).status_code == 403
    assert client.get("/users/me/roadmaps/1/progress", headers=alice["headers"]).status_code == 404


def test_cannot_touch_nodes_of_unrelated_roadmap(client, alice):
    enroll(client, alice, 1)
    assert put(client, alice, 5, "started").status_code == 403          # node 5 is in roadmap 2
    assert put(client, alice, 6, "started").status_code == 404          # unpublished roadmap
    assert put(client, alice, 999, "started").status_code == 404


def test_invalid_status_rejected(client, alice):
    enroll(client, alice)
    assert put(client, alice, 2, "finished").status_code == 422


def test_start_and_complete_with_timestamps(client, alice):
    enroll(client, alice)
    r = put(client, alice, 2, "started").json()["node"]
    assert r["status"] == "started" and r["started_at"] and r["completed_at"] is None
    started_at = r["started_at"]
    r = put(client, alice, 2, "completed").json()["node"]
    assert r["status"] == "completed" and r["completed_at"] and r["started_at"] == started_at
    done_at = r["completed_at"]
    assert put(client, alice, 2, "completed").json()["node"]["completed_at"] == done_at   # idempotent
    r = put(client, alice, 2, "started").json()["node"]                                    # step back
    assert r["completed_at"] is None and r["started_at"] == started_at
    r = put(client, alice, 2, "not_started").json()["node"]
    assert r["started_at"] is None and r["completed_at"] is None
    assert client.get("/users/me/nodes/2/progress", headers=alice["headers"]).json()["status"] == "not_started"


def test_prerequisites_are_enforced(client, alice):
    enroll(client, alice)
    r = put(client, alice, 3, "started")                                # node 3 needs node 2
    assert r.status_code == 409 and "S1" in r.json()["detail"]
    put(client, alice, 2, "started")
    assert put(client, alice, 3, "started").status_code == 409          # started is not enough
    put(client, alice, 2, "completed")
    assert put(client, alice, 3, "started").status_code == 200


def test_progress_summary_is_recalculated_from_db(client, alice):
    enroll(client, alice)
    put(client, alice, 1, "completed")
    put(client, alice, 2, "completed")
    s = put(client, alice, 3, "started").json()["roadmap_progress"]
    # 4 nodes: M1 done, S1 done, S2 started, P1 untouched (optional)
    assert (s["total_nodes"], s["completed_nodes"], s["started_nodes"], s["not_started_nodes"], s["remaining_nodes"]) == (4, 2, 1, 1, 2)
    assert (s["required_nodes"], s["required_completed"], s["completion_percentage"]) == (3, 2, 66.7)
    assert s["estimated_hours_total"] == 32 and s["estimated_hours_completed"] == 5
    detail = client.get("/users/me/roadmaps/1/progress", headers=alice["headers"]).json()
    assert detail["summary"] == s and {n["node_id"]: n["status"] for n in detail["nodes"]} == \
        {1: "completed", 2: "completed", 3: "started", 4: "not_started"}


def test_enrollment_auto_completes_and_reverts(client, alice):
    enroll(client, alice)
    for n in (1, 2, 3):                                                 # all required nodes; optional P1 left alone
        put(client, alice, n, "completed")
    mine = client.get("/users/me/roadmaps", headers=alice["headers"]).json()[0]
    assert mine["status"] == "completed" and mine["completed_at"] and mine["progress"]["completion_percentage"] == 100
    overall = client.get("/users/me/progress", headers=alice["headers"]).json()
    assert overall["completed_roadmaps"] == 1 and overall["enrolled_roadmaps"] == 1
    put(client, alice, 3, "started")                                    # undo one
    mine = client.get("/users/me/roadmaps", headers=alice["headers"]).json()[0]
    assert mine["status"] == "active" and mine["completed_at"] is None


def test_users_progress_is_isolated(client, alice, bob):
    enroll(client, alice); enroll(client, bob)
    put(client, alice, 2, "completed")
    assert client.get("/users/me/nodes/2/progress", headers=bob["headers"]).json()["status"] == "not_started"
    assert client.get("/users/me/roadmaps/1/progress", headers=bob["headers"]).json()["summary"]["completed_nodes"] == 0
    assert put(client, bob, 3, "started").status_code == 409            # bob's prerequisite is NOT satisfied by alice's work


def test_paused_enrollment_is_read_only_and_resumable(client, alice, db_engine):
    enroll(client, alice)
    with db_engine.begin() as c:
        c.execute(text("UPDATE user_roadmap_enrollments SET status='paused'"))
    assert put(client, alice, 2, "started").status_code == 409
    r = client.post("/roadmaps/1/enroll", headers=alice["headers"])
    assert r.status_code == 200 and r.json()["status"] == "active"
    assert put(client, alice, 2, "started").status_code == 200
