"""Test setup.

SAFETY: tests run only against a database whose name ends with "_test" and which
you point to via TEST_DATABASE_URL. The suite re-creates the schema inside that
database, so it must NEVER be skillforge_db.
"""
import os
from pathlib import Path

import pytest
from sqlalchemy import create_engine, make_url, text

TEST_URL = os.environ.get("TEST_DATABASE_URL")
if not TEST_URL:
    pytest.exit("Set TEST_DATABASE_URL (e.g. postgresql+psycopg2://user:pw@localhost:5432/skillforge_test)", returncode=2)
if not (make_url(TEST_URL).database or "").endswith("_test"):
    pytest.exit("Refusing to run: TEST_DATABASE_URL must point to a database whose name ends with '_test'", returncode=2)

# Must be set BEFORE the app is imported so the app binds to the test database.
os.environ["DATABASE_URL"] = TEST_URL
os.environ.setdefault("JWT_SECRET_KEY", "test-secret-key-test-secret-key-0123456789")
os.environ["APP_ENV"] = "development"
os.environ["SMTP_HOST"] = ""

from fastapi.testclient import TestClient  # noqa: E402

from app.main import app  # noqa: E402


@pytest.fixture(scope="session", autouse=True)
def _schema():
    engine = create_engine(TEST_URL)
    sql = (Path(__file__).parent / "test_schema.sql").read_text()
    with engine.begin() as conn:
        conn.exec_driver_sql(sql)
    yield engine
    engine.dispose()


@pytest.fixture(autouse=True)
def _clean_user_data(_schema):
    """Each test starts with no users/enrollments/progress/goals (seed catalogue is kept)."""
    with _schema.begin() as conn:
        conn.execute(text("TRUNCATE users RESTART IDENTITY CASCADE"))
    yield


@pytest.fixture
def client():
    with TestClient(app) as c:
        yield c


@pytest.fixture
def db_engine(_schema):
    return _schema


def register(client, username="alice", email="alice@example.com", password="Password1", full_name="Alice Smith"):
    r = client.post("/auth/register", json={"full_name": full_name, "username": username, "email": email, "password": password})
    assert r.status_code == 201, r.text
    return r.json()


def auth_header(token):
    return {"Authorization": f"Bearer {token}"}


@pytest.fixture
def alice(client):
    data = register(client)
    return {"data": data, "headers": auth_header(data["access_token"])}


@pytest.fixture
def bob(client):
    data = register(client, "bob", "bob@example.com", "Password2", "Bob Jones")
    return {"data": data, "headers": auth_header(data["access_token"])}
