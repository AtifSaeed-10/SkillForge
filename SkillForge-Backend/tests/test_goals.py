from datetime import timedelta

from app.services.progress_service import current_week_start
from tests.test_progress import enroll, put


def monday():
    return current_week_start()


def test_goals_require_auth(client):
    assert client.get("/users/me/goals").status_code == 401
    assert client.post("/users/me/goals", json={"target_hours": 5}).status_code == 401
    assert client.get("/users/me/goals/current").status_code == 401


def test_create_and_read_current_goal(client, alice):
    h = alice["headers"]
    assert client.get("/users/me/goals/current", headers=h).status_code == 404
    r = client.post("/users/me/goals", json={"target_hours": 6.5}, headers=h)
    assert r.status_code == 201
    g = r.json()
    assert g["week_start"] == monday().isoformat() and g["target_hours"] == 6.5
    assert g["completed_hours"] == 0 and g["remaining_hours"] == 6.5 and g["progress_percentage"] == 0
    assert client.get("/users/me/goals/current", headers=h).json()["goal_id"] == g["goal_id"]
    assert [x["goal_id"] for x in client.get("/users/me/goals", headers=h).json()] == [g["goal_id"]]


def test_duplicate_week_rejected_other_weeks_allowed(client, alice):
    h = alice["headers"]
    assert client.post("/users/me/goals", json={"target_hours": 5}, headers=h).status_code == 201
    assert client.post("/users/me/goals", json={"target_hours": 8}, headers=h).status_code == 409
    nxt = (monday() + timedelta(days=7)).isoformat()
    assert client.post("/users/me/goals", json={"target_hours": 8, "week_start": nxt}, headers=h).status_code == 201


def test_target_hours_and_week_validation(client, alice):
    h = alice["headers"]
    for bad in (0, -3, 1000, "abc"):
        assert client.post("/users/me/goals", json={"target_hours": bad}, headers=h).status_code == 422
    not_monday = (monday() + timedelta(days=2)).isoformat()
    assert client.post("/users/me/goals", json={"target_hours": 5, "week_start": not_monday}, headers=h).status_code == 422


def test_update_target_only_and_cannot_set_completed_hours(client, alice):
    h = alice["headers"]
    gid = client.post("/users/me/goals", json={"target_hours": 5}, headers=h).json()["goal_id"]
    r = client.put(f"/users/me/goals/{gid}", json={"target_hours": 10, "completed_hours": 99}, headers=h)
    assert r.status_code == 200 and r.json()["target_hours"] == 10 and r.json()["completed_hours"] == 0
    assert client.put(f"/users/me/goals/{gid}", json={"target_hours": 0}, headers=h).status_code == 422


def test_cannot_access_another_users_goal(client, alice, bob):
    gid = client.post("/users/me/goals", json={"target_hours": 5}, headers=alice["headers"]).json()["goal_id"]
    assert client.put(f"/users/me/goals/{gid}", json={"target_hours": 1}, headers=bob["headers"]).status_code == 404
    assert client.get("/users/me/goals", headers=bob["headers"]).json() == []
    assert client.get("/users/me/goals/current", headers=bob["headers"]).status_code == 404


def test_completed_hours_come_from_real_completions(client, alice):
    h = alice["headers"]
    enroll(client, alice)
    client.post("/users/me/goals", json={"target_hours": 20}, headers=h)
    put(client, alice, 2, "completed")                                  # S1 = 5h
    g = client.get("/users/me/goals/current", headers=h).json()
    assert g["completed_hours"] == 5 and g["remaining_hours"] == 15 and g["progress_percentage"] == 25
    put(client, alice, 3, "completed")                                  # S2 = 7h
    assert client.get("/users/me/goals/current", headers=h).json()["completed_hours"] == 12
    put(client, alice, 3, "started")                                    # undo -> hours drop again
    assert client.get("/users/me/goals/current", headers=h).json()["completed_hours"] == 5


def test_goal_created_after_completions_counts_them(client, alice):
    enroll(client, alice)
    put(client, alice, 2, "completed")
    g = client.post("/users/me/goals", json={"target_hours": 10}, headers=alice["headers"]).json()
    assert g["completed_hours"] == 5
