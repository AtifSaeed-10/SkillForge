from tests.conftest import auth_header


def test_list_careers_hides_inactive(client):
    r = client.get("/careers")
    assert r.status_code == 200
    assert [c["slug"] for c in r.json()] == ["software-engineer", "ai-engineer"]
    assert client.get("/careers/1").json()["title"] == "Software Engineer"
    assert client.get("/careers/3").status_code == 404      # inactive
    assert client.get("/careers/999").status_code == 404


def test_career_roadmaps_and_level_filter(client):
    r = client.get("/careers/1/roadmaps")
    assert [x["roadmap_id"] for x in r.json()] == [1, 2]    # roadmap 4 is unpublished
    r = client.get("/careers/1/roadmaps", params={"level_id": 2})
    assert [x["roadmap_id"] for x in r.json()] == [2]


def test_roadmap_listing_filters_and_unpublished_hidden(client):
    ids = lambda params: [x["roadmap_id"] for x in client.get("/roadmaps", params=params).json()]
    assert ids({}) == [1, 2, 3]
    assert ids({"career_id": 2}) == [3]
    assert ids({"level_id": 1}) == [1, 3]
    assert ids({"career_id": 1, "level_id": 1}) == [1]
    first = client.get("/roadmaps").json()[0]
    assert first["career_title"] == "Software Engineer" and first["level_name"] == "Beginner" and first["node_count"] == 4


def test_roadmap_detail_and_unpublished_404(client):
    r = client.get("/roadmaps/1")
    assert r.status_code == 200 and r.json()["career"]["career_id"] == 1 and r.json()["level"]["name"] == "Beginner"
    assert client.get("/roadmaps/4").status_code == 404
    assert client.get("/roadmaps/4/tree").status_code == 404


def test_roadmap_tree_is_hierarchical_with_prereqs_and_resources(client):
    tree = client.get("/roadmaps/1/tree").json()["nodes"]
    assert [n["node_code"] for n in tree] == ["M1", "P1"]            # roots, sorted
    module = tree[0]
    assert [c["node_code"] for c in module["children"]] == ["S1", "S2"]
    s1, s2 = module["children"]
    assert [p["node_code"] for p in s2["prerequisites"]] == ["S1"]
    assert [r["title"] for r in s1["resources"]] == ["Python Docs", "Intro Video"]   # by node_resources.sort_order
    assert s1["estimated_hours"] == 5 and s1["user_status"] is None


def test_tree_includes_user_status_when_authenticated(client, alice):
    client.post("/roadmaps/1/enroll", headers=alice["headers"])
    client.put("/users/me/nodes/2/progress", json={"status": "started"}, headers=alice["headers"])
    tree = client.get("/roadmaps/1/tree", headers=alice["headers"]).json()["nodes"]
    s1, s2 = tree[0]["children"]
    assert (s1["user_status"], s2["user_status"]) == ("started", "not_started")
    assert client.get("/roadmaps/1/tree", headers=auth_header("bad")).status_code == 401


def test_node_detail_resources_prerequisites(client):
    d = client.get("/nodes/3").json()
    assert d["parent"]["node_code"] == "M1" and [p["node_id"] for p in d["prerequisites"]] == [2]
    assert d["roadmap_title"] == "SWE Beginner" and d["estimated_hours"] == 7
    d1 = client.get("/nodes/1").json()
    assert [c["node_id"] for c in d1["children"]] == [2, 3] and d1["parent"] is None
    assert [r["resource_id"] for r in client.get("/nodes/2/resources").json()] == [1, 2]
    assert [p["node_code"] for p in client.get("/nodes/3/prerequisites").json()] == ["S1"]
    assert client.get("/nodes/6").status_code == 404      # node of unpublished roadmap
    assert client.get("/nodes/999/resources").status_code == 404


def test_enrollment_rules(client, alice, bob):
    h = alice["headers"]
    assert client.post("/roadmaps/1/enroll").status_code == 401
    r = client.post("/roadmaps/1/enroll", headers=h)
    assert r.status_code == 201 and r.json()["status"] == "active"
    assert client.post("/roadmaps/1/enroll", headers=h).status_code == 409     # duplicate
    assert client.post("/roadmaps/4/enroll", headers=h).status_code == 404     # unpublished
    assert client.post("/roadmaps/1/enroll", headers=bob["headers"]).status_code == 201  # other user is fine
    mine = client.get("/users/me/roadmaps", headers=h).json()
    assert [m["roadmap"]["roadmap_id"] for m in mine] == [1]
    assert mine[0]["progress"]["completion_percentage"] == 0 and mine[0]["progress"]["total_nodes"] == 4
